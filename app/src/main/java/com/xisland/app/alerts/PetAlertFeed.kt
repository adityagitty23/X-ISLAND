package com.xisland.app.alerts

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class AlertPostResult { SHOWN, DUPLICATE, DEFERRED_BY_CALL }

/** In-memory only. Holds one visible alert and at most one still-fresh alert behind a call. */
internal object PetAlertFeed {
    private val handler = Handler(Looper.getMainLooper())
    private val state = MutableStateFlow<PetAlert?>(null)
    val current = state.asStateFlow()
    private var resume: PetAlert? = null
    private val expireResume = Runnable { resume = null }
    private val expires = Runnable { finishCurrent() }
    private var dismissedKey: String? = null
    private var dismissedUntil = 0L
    private val forgetDismissal = Runnable { resetDismissal() }

    fun post(alert: PetAlert): AlertPostResult {
        if (alert.key == dismissedKey && alert.postedAt < dismissedUntil) return AlertPostResult.DUPLICATE
        val before = state.value
        if (before?.isIncomingCall == true && !alert.isIncomingCall) {
            if (alert.testTag == null) setResume(alert)
            return AlertPostResult.DEFERRED_BY_CALL
        }
        if (isDuplicate(before, alert) ||
            (alert.isIncomingCall && before?.isIncomingCall == true && before.key == alert.key)) {
            return AlertPostResult.DUPLICATE
        }
        if (alert.isIncomingCall && before?.isIncomingCall != true) setResume(before?.takeIf { it.testTag == null })
        display(alert)
        return AlertPostResult.SHOWN
    }

    private fun setResume(alert: PetAlert?) {
        handler.removeCallbacks(expireResume)
        resume = alert?.takeIf { it.expiresAt > SystemClock.uptimeMillis() }
        resume?.let { handler.postAtTime(expireResume, it.expiresAt) }
    }

    private fun display(alert: PetAlert?) {
        handler.removeCallbacks(expires)
        state.value = alert
        if (alert != null) handler.postAtTime(expires, alert.expiresAt)
    }

    private fun finishCurrent() {
        val next = resume?.takeIf { it.expiresAt > SystemClock.uptimeMillis() }
        setResume(null)
        display(next)
    }

    fun endCall(key: String) {
        if (state.value?.let { it.key == key && it.isIncomingCall } == true) finishCurrent()
    }

    fun dismiss(key: String) {
        val alert = state.value?.takeIf { it.key == key } ?: return
        dismissedKey = key
        val now = SystemClock.uptimeMillis()
        dismissedUntil = if (alert.isIncomingCall) maxOf(alert.expiresAt, now + DUPLICATE_INTERVAL_MS) else now + DUPLICATE_INTERVAL_MS
        handler.removeCallbacks(forgetDismissal)
        handler.postAtTime(forgetDismissal, dismissedUntil)
        finishCurrent()
    }

    fun removed(key: String) {
        if (resume?.key == key) setResume(null)
        if (state.value?.key == key) finishCurrent()
        if (dismissedKey == key) resetDismissal()
    }

    fun clear() {
        setResume(null)
        display(null)
    }

    fun resetDismissal() {
        handler.removeCallbacks(forgetDismissal)
        dismissedKey = null
        dismissedUntil = 0L
    }
}
