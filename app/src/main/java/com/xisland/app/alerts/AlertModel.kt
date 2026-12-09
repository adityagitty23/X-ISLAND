package com.xisland.app.alerts

internal const val PREVIEW_LIFETIME_MS = 7_000L
internal const val CALL_OVERLAY_LIMIT_MS = 35_000L
internal const val DUPLICATE_INTERVAL_MS = 1_500L

internal enum class AppAlertScope { ALL, SELECTED }

internal fun alertScopeFromStorage(value: String?, hasLegacyChoices: Boolean): AppAlertScope =
    AppAlertScope.entries.firstOrNull { it.name == value }
        ?: if (hasLegacyChoices || value != null) AppAlertScope.SELECTED else AppAlertScope.ALL

internal data class AlertPreferences(
    val enabled: Boolean = true,
    val showContent: Boolean = false,
    val packages: Set<String> = emptySet(),
    val whatsAppReplies: Boolean = false,
    val scope: AppAlertScope = AppAlertScope.ALL,
    val excludedPackages: Set<String> = emptySet(),
    val animateIncomingCalls: Boolean = true
) {
    val hasApps: Boolean get() = scope == AppAlertScope.ALL || packages.isNotEmpty()

    fun includes(pkg: String): Boolean = pkg.isNotBlank() && when (scope) {
        AppAlertScope.ALL -> pkg !in excludedPackages
        AppAlertScope.SELECTED -> pkg in packages
    }

    fun withApp(pkg: String, allow: Boolean): AlertPreferences = when (scope) {
        AppAlertScope.ALL -> copy(excludedPackages = if (allow) excludedPackages - pkg else excludedPackages + pkg)
        AppAlertScope.SELECTED -> copy(packages = if (allow) packages + pkg else packages - pkg)
    }

    fun selectAll() = copy(scope = AppAlertScope.ALL, excludedPackages = emptySet())
    fun deselectAll() = copy(scope = AppAlertScope.SELECTED, packages = emptySet())
}
internal data class IncomingAlert(
    val packageName: String,
    val ownPackage: Boolean = false,
    val anotherProfile: Boolean = false,
    val systemSummary: Boolean = false,
    val ongoing: Boolean = false,
    val secret: Boolean = false,
    val deferredCategory: Boolean = false,
    val interceptedByDnd: Boolean = false,
    val isIncomingCall: Boolean = false
)
internal enum class PopupRoute { NONE, PROFILE, PRIVATE, DEFERRED, ANDROID_BLOCKED, IMMEDIATE, GROUP_FALLBACK }

internal fun popupRoute(
    preferences: AlertPreferences, incoming: IncomingAlert, overlayRunning: Boolean, unlocked: Boolean
): PopupRoute = when {
    !preferences.enabled || !overlayRunning || !unlocked || incoming.ownPackage ||
        !preferences.includes(incoming.packageName) -> PopupRoute.NONE
    incoming.anotherProfile -> PopupRoute.PROFILE
    incoming.secret -> PopupRoute.PRIVATE
    (incoming.ongoing || incoming.deferredCategory) && !incoming.isIncomingCall -> PopupRoute.DEFERRED
    incoming.interceptedByDnd -> PopupRoute.ANDROID_BLOCKED
    incoming.systemSummary -> PopupRoute.GROUP_FALLBACK
    else -> PopupRoute.IMMEDIATE
}

internal fun canMirror(
    preferences: AlertPreferences, incoming: IncomingAlert, overlayRunning: Boolean, unlocked: Boolean
) = popupRoute(preferences, incoming, overlayRunning, unlocked) == PopupRoute.IMMEDIATE

internal data class PetAlert(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String? = null,
    val content: String? = null,
    val postedAt: Long,
    val testTag: String? = null,
    val replyPostTime: Long? = null,
    val isIncomingCall: Boolean = false
) {
    val expiresAt: Long get() = postedAt + if (isIncomingCall) CALL_OVERLAY_LIMIT_MS else PREVIEW_LIFETIME_MS
    fun samePresentation(other: PetAlert): Boolean =
        key == other.key && title == other.title && content == other.content &&
            replyPostTime == other.replyPostTime && isIncomingCall == other.isIncomingCall
}

internal fun isDuplicate(previous: PetAlert?, next: PetAlert) =
    previous?.samePresentation(next) == true &&
        next.postedAt - previous.postedAt in 0 until DUPLICATE_INTERVAL_MS

internal fun previewText(value: CharSequence?, maxCodePoints: Int): String? {
    if (value.isNullOrEmpty() || maxCodePoints < 1) return null
    val out = StringBuilder()
    var i = 0
    var count = 0
    // Sample at most 2 Ki UTF-16 units; never retain a notification-sized object.
    val limit = minOf(value.length, 2048)
    while (i < limit && count < maxCodePoints) {
        val cp = Character.codePointAt(value, i)
        i += Character.charCount(cp)
        val invisibleDirection = cp in 0x202A..0x202E || cp in 0x2066..0x2069 ||
            cp == 0x200E || cp == 0x200F || cp == 0x061C
        if (invisibleDirection) continue
        if (Character.isWhitespace(cp) || Character.isISOControl(cp)) {
            if (out.isNotEmpty() && out.last() != ' ') { out.append(' '); count++ }
        } else if (cp !in 0xD800..0xDFFF) {
            out.appendCodePoint(cp)
            count++
        }
    }
    return out.toString().trim().takeIf { it.isNotEmpty() }
}

internal data class ScreenBox(val left: Int, val top: Int, val right: Int, val bottom: Int)
internal data class PopupPlacement(val x: Int, val y: Int, val width: Int, val height: Int)

private fun ScreenBox.touchesWithGap(x: Int, y: Int, width: Int, height: Int, gap: Int) =
    x < right + gap && x + width > left - gap && y < bottom + gap && y + height > top - gap

internal fun positionPopup(screen: ScreenBox, pet: ScreenBox, desiredWidth: Int, height: Int,
    gap: Int, expandedPanel: ScreenBox? = null, minimumSideWidth: Int = desiredWidth): PopupPlacement? {
    val width = minOf(desiredWidth, screen.right - screen.left)
    if (width <= 0 || height <= 0) return null
    val center = ((pet.left + pet.right - width) / 2).coerceIn(screen.left, screen.right - width)
    fun fits(x: Int, y: Int, w: Int): Boolean =
        x >= screen.left && x + w <= screen.right && y >= screen.top && y + height <= screen.bottom &&
            !pet.touchesWithGap(x, y, w, height, gap) &&
            expandedPanel?.touchesWithGap(x, y, w, height, gap) != true

    val vertical = mutableListOf(pet.bottom + gap, pet.top - gap - height)
    if (expandedPanel != null) {
        vertical.add(maxOf(pet.bottom, expandedPanel.bottom) + gap)
        vertical.add(minOf(pet.top, expandedPanel.top) - gap - height)
    }
    vertical.firstOrNull { y -> fits(center, y, width) }?.let { return PopupPlacement(center, it, width, height) }

    if (screen.bottom - screen.top < height) return null
    // Try the pet edges first; panel edges are additional candidates, not blockers on both sides.
    val obstacles = listOfNotNull(pet, expandedPanel)
    val y = pet.top.coerceIn(screen.top, screen.bottom - height)
    val sideCandidates = obstacles.flatMap { edge ->
        val rightStart = edge.right + gap
        val leftEnd = edge.left - gap
        val rightWidth = minOf(width, screen.right - rightStart)
        val leftWidth = minOf(width, leftEnd - screen.left)
        listOf(PopupPlacement(rightStart, y, rightWidth, height),
            PopupPlacement(leftEnd - leftWidth, y, leftWidth, height))
    }
    return sideCandidates.filter { it.width >= minimumSideWidth.coerceAtLeast(1) && fits(it.x, it.y, it.width) }
        .maxByOrNull { it.width }
}
