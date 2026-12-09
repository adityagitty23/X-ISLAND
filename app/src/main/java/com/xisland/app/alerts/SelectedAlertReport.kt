package com.xisland.app.alerts

import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class ReportStage { GROUP_WAIT, GROUP_CHILD_AVAILABLE, QUEUED, OPENED, UNAVAILABLE, PROFILE, PRIVATE, DEFERRED, ANDROID_BLOCKED, DUPLICATE, CALL_PRIORITY }

internal const val CATEGORY_SHORTCUT_MS = 120_000L
internal data class AppAlertStatus(
    val pkg: String, val appName: String, val postedAt: Long, val stage: ReportStage, val channelId: String? = null
)

internal fun channelShortcutId(id: String?, route: PopupRoute): String? =
    id?.takeIf { route == PopupRoute.IMMEDIATE && it.isNotBlank() && it.length <= 256 && it.none(Char::isISOControl) }

internal fun AppAlertStatus.categoryToOpen(preferences: AlertPreferences, now: Long): String? =
    channelId?.takeIf { preferences.enabled && preferences.includes(pkg) && now - postedAt in 0 until CATEGORY_SHORTCUT_MS }

internal fun groupReportStage(accepted: Boolean, previous: AppAlertStatus?, pkg: String, now: Long): ReportStage? = when {
    accepted -> ReportStage.GROUP_WAIT
    previous != null && previous.pkg == pkg && now - previous.postedAt in 0 until RECENT_CHILD_MS -> null
    else -> ReportStage.GROUP_CHILD_AVAILABLE
}

/** One ephemeral status for the selected apps; never holds notification text or source keys. */
internal object SelectedAlertReport {
    private val state = MutableStateFlow<AppAlertStatus?>(null)
    val latest = state.asStateFlow()
    private val handler = Handler(Looper.getMainLooper())
    private val expireChannel = Runnable { clearCategory() }

    fun clearCategory() {
        handler.removeCallbacks(expireChannel)
        state.value?.let { if (it.channelId != null) state.value = it.copy(channelId = null) }
    }

    fun set(pkg: String, app: String, now: Long, stage: ReportStage, channel: String? = null) {
        handler.removeCallbacks(expireChannel)
        state.value = AppAlertStatus(pkg, app, now, stage, channel)
        if (channel != null) handler.postAtTime(expireChannel, now + CATEGORY_SHORTCUT_MS)
    }

    fun popupResult(alert: PetAlert, opened: Boolean) {
        val report = state.value ?: return
        if (report.pkg != alert.packageName || report.postedAt != alert.postedAt ||
            report.stage !in listOf(ReportStage.QUEUED, ReportStage.UNAVAILABLE)) return
        state.value = report.copy(stage = if (opened) ReportStage.OPENED else ReportStage.UNAVAILABLE)
    }

    fun clear() { handler.removeCallbacks(expireChannel); state.value = null }
}
