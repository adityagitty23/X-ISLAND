package com.xisland.app.alerts

internal const val PREVIEW_LIFETIME_MS = 7_000L
internal const val DUPLICATE_INTERVAL_MS = 1_500L

internal data class AlertPreferences(
    val enabled: Boolean = false,
    val showContent: Boolean = false,
    val packages: Set<String> = emptySet()
)
internal data class IncomingAlert(
    val packageName: String,
    val ownPackage: Boolean = false,
    val anotherProfile: Boolean = false,
    val systemSummary: Boolean = false,
    val ongoing: Boolean = false,
    val secret: Boolean = false,
    val deferredCategory: Boolean = false,
    val interceptedByDnd: Boolean = false
)
internal enum class PopupRoute { NONE, PROFILE, PRIVATE, DEFERRED, ANDROID_BLOCKED, IMMEDIATE, GROUP_FALLBACK }

internal fun popupRoute(
    preferences: AlertPreferences, incoming: IncomingAlert, overlayRunning: Boolean, unlocked: Boolean
): PopupRoute = when {
    !preferences.enabled || !overlayRunning || !unlocked || incoming.ownPackage ||
        incoming.packageName !in preferences.packages -> PopupRoute.NONE
    incoming.anotherProfile -> PopupRoute.PROFILE
    incoming.secret -> PopupRoute.PRIVATE
    incoming.ongoing || incoming.deferredCategory -> PopupRoute.DEFERRED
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
    val testTag: String? = null
) {
    val expiresAt: Long get() = postedAt + PREVIEW_LIFETIME_MS
    fun samePresentation(other: PetAlert): Boolean =
        key == other.key && title == other.title && content == other.content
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
    gap: Int, expandedPanel: ScreenBox? = null): PopupPlacement? {
    val width = minOf(desiredWidth, screen.right - screen.left)
    if (width <= 0 || height <= 0) return null
    val center = ((pet.left + pet.right - width) / 2).coerceIn(screen.left, screen.right - width)
    val candidates = mutableListOf(center to pet.bottom + gap, center to pet.top - gap - height)
    if (expandedPanel != null) {
        candidates.add(center to maxOf(pet.bottom, expandedPanel.bottom) + gap)
        candidates.add(center to minOf(pet.top, expandedPanel.top) - gap - height)
        candidates.add(expandedPanel.right + gap to pet.top.coerceIn(screen.top, maxOf(screen.top, screen.bottom - height)))
        candidates.add(expandedPanel.left - gap - width to pet.top.coerceIn(screen.top, maxOf(screen.top, screen.bottom - height)))
    }
    return candidates.firstOrNull { (x, y) ->
        x >= screen.left && x + width <= screen.right && y >= screen.top && y + height <= screen.bottom &&
            !pet.touchesWithGap(x, y, width, height, gap) &&
            expandedPanel?.touchesWithGap(x, y, width, height, gap) != true
    }?.let { (x, y) -> PopupPlacement(x, y, width, height) }
}
