package com.xisland.app.alerts

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import androidx.core.app.NotificationCompat
import com.xisland.app.R
import com.xisland.app.core.IslandStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class PopupSetup { GRANT_ACCESS, CONNECT, START_PET, ENABLE_POPUPS, CHOOSE_APP, READY }

internal fun popupSetup(access: Boolean, connected: Boolean, pet: Boolean, enabled: Boolean, hasApps: Boolean) = when {
    !access -> PopupSetup.GRANT_ACCESS
    !connected -> PopupSetup.CONNECT
    !pet -> PopupSetup.START_PET
    !enabled -> PopupSetup.ENABLE_POPUPS
    !hasApps -> PopupSetup.CHOOSE_APP
    else -> PopupSetup.READY
}
internal fun canTestPopup(setup: PopupSetup) = setup == PopupSetup.READY || setup == PopupSetup.CHOOSE_APP
internal fun acceptsTestTag(expected: String?, incoming: String?, ownPackage: Boolean, waitForEvent: Boolean) =
    ownPackage && waitForEvent && expected != null && expected == incoming

internal enum class PopupTestStep { IDLE, POSTING, LISTENER_RECEIVED, POPUP_ADDED, NO_EVENT, NO_WINDOW, POST_BLOCKED }

internal object AlertDiagnostics {
    private const val TEST_CHANNEL = "pet_quiet_test"
    private const val TEST_ID = 127
    private val handler = Handler(Looper.getMainLooper())
    private val connection = MutableStateFlow(false)
    val connected = connection.asStateFlow()
    private val testState = MutableStateFlow(PopupTestStep.IDLE)
    val test = testState.asStateFlow()
    private var testTag: String? = null
    private var lastRebind: Long? = null
    private val expiry = Runnable {
        testState.value = when (testState.value) {
            PopupTestStep.POSTING -> PopupTestStep.NO_EVENT
            PopupTestStep.LISTENER_RECEIVED -> PopupTestStep.NO_WINDOW
            else -> testState.value
        }
        testTag = null
    }

    fun listenerConnected(value: Boolean) { connection.value = value }

    fun reconnect(context: Context) {
        if (connected.value || !hasNotificationAccess(context)) return
        val now = SystemClock.uptimeMillis()
        if (lastRebind?.let { now - it < 5_000L } == true) return
        lastRebind = now
        runCatching { NotificationListenerService.requestRebind(ComponentName(context, PetNotificationListener::class.java)) }
    }

    fun sendTest(context: Context) {
        val prefs = PetAlertSettings.preferences.value
        val setup = popupSetup(hasNotificationAccess(context), connected.value, IslandStore.overlay.value, prefs.enabled, prefs.packages.isNotEmpty())
        if (!canTestPopup(setup)) return
        if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            testState.value = PopupTestStep.POST_BLOCKED
            return
        }
        val nm = context.getSystemService(NotificationManager::class.java)
        val tag = "pet-quiet-test-${SystemClock.uptimeMillis()}"
        handler.removeCallbacks(expiry)
        testTag = tag
        testState.value = PopupTestStep.POSTING
        try {
            nm.createNotificationChannel(NotificationChannel(TEST_CHANNEL, "Pet popup test", NotificationManager.IMPORTANCE_LOW))
            if (!nm.areNotificationsEnabled() || nm.getNotificationChannel(TEST_CHANNEL)?.importance == NotificationManager.IMPORTANCE_NONE) {
                testTag = null
                testState.value = PopupTestStep.POST_BLOCKED
                return
            }
            val payload = NotificationCompat.Builder(context, TEST_CHANNEL).setSmallIcon(R.drawable.ic_status)
                .setContentTitle("X-ISLAND Pet popup test")
                .setContentText("A quiet notification sent at your request.")
                .setOnlyAlertOnce(true).setShowWhen(false).setSilent(true).build()
            nm.notify(tag, TEST_ID, payload)
            handler.postDelayed(expiry, 8_000L)
        } catch (_: RuntimeException) {
            testTag = null
            testState.value = PopupTestStep.POST_BLOCKED
        }
    }

    fun receiveTest(tag: String?, id: Int, ownPackage: Boolean): Boolean {
        if (id != TEST_ID || !acceptsTestTag(testTag, tag, ownPackage, testState.value == PopupTestStep.POSTING)) return false
        testState.value = PopupTestStep.LISTENER_RECEIVED
        return true
    }

    fun popupAdded(tag: String?) {
        if (tag == null || testTag != tag || testState.value != PopupTestStep.LISTENER_RECEIVED) return
        handler.removeCallbacks(expiry)
        testTag = null
        testState.value = PopupTestStep.POPUP_ADDED
    }
}
