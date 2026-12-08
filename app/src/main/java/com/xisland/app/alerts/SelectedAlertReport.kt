package com.xisland.app.alerts

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class ReportStage { GROUP_WAIT, GROUP_CHILD_AVAILABLE, QUEUED, OPENED, UNAVAILABLE, PROFILE, PRIVATE, DEFERRED, ANDROID_BLOCKED, DUPLICATE }

internal data class AppAlertStatus(val pkg: String, val appName: String, val postedAt: Long, val stage: ReportStage)

/** One ephemeral status for the selected apps; never holds notification text or source keys. */
internal object SelectedAlertReport {
    private val state = MutableStateFlow<AppAlertStatus?>(null)
    val latest = state.asStateFlow()

    fun set(pkg: String, app: String, now: Long, stage: ReportStage) {
        state.value = AppAlertStatus(pkg, app, now, stage)
    }

    fun popupResult(alert: PetAlert, opened: Boolean) {
        val report = state.value ?: return
        if (report.pkg != alert.packageName || report.postedAt != alert.postedAt ||
            report.stage !in listOf(ReportStage.QUEUED, ReportStage.UNAVAILABLE)) return
        state.value = report.copy(stage = if (opened) ReportStage.OPENED else ReportStage.UNAVAILABLE)
    }

    fun clear() { state.value = null }
}
