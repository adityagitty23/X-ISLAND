package com.xisland.app.alerts

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-memory only. All callers operate on the main thread. */
internal object PetAlertFeed {
    private val handler = Handler(Looper.getMainLooper())
    private val state = MutableStateFlow<PetAlert?>(null)
    val current = state.asStateFlow()
    private val expires = Runnable { clear() }
    private var dismissedKey: String? = null
    private var dismissedUntil = 0L
    private val forgetDismissal = Runnable { resetDismissal() }

    fun post(alert: PetAlert): Boolean {
        if (alert.key == dismissedKey && alert.postedAt < dismissedUntil) return false
        if (isDuplicate(state.value, alert)) return false
        handler.removeCallbacks(expires)
        state.value = alert
        handler.postAtTime(expires, alert.expiresAt)
        return true
    }

    fun dismiss(key: String) {
        if (state.value?.key != key) return
        dismissedKey = key
        dismissedUntil = SystemClock.uptimeMillis() + DUPLICATE_INTERVAL_MS
        handler.removeCallbacks(forgetDismissal)
        handler.postAtTime(forgetDismissal, dismissedUntil)
        clear()
    }

    fun removed(key: String) {
        if (state.value?.key == key) clear()
        if (dismissedKey == key) resetDismissal()
    }

    fun clear() {
        handler.removeCallbacks(expires)
        state.value = null
    }

    fun resetDismissal() {
        handler.removeCallbacks(forgetDismissal)
        dismissedKey = null
        dismissedUntil = 0L
    }
}
