package com.xisland.app.alerts

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.xisland.app.core.IslandStore

class PetNotificationListener : NotificationListenerService() {
    private var connected = false
    private val keyguard by lazy { getSystemService(KeyguardManager::class.java) }
    private val power by lazy { getSystemService(PowerManager::class.java) }
    private val deferred = setOf(Notification.CATEGORY_PROGRESS, Notification.CATEGORY_TRANSPORT,
        Notification.CATEGORY_SERVICE, Notification.CATEGORY_CALL, Notification.CATEGORY_ALARM)

    override fun onListenerConnected() {
        connected = true
        AlertDiagnostics.listenerConnected(true)
        PetAlertSettings.load(applicationContext)
    }

    override fun onListenerDisconnected() {
        connected = false
        AlertDiagnostics.listenerConnected(false)
        PetAlertFeed.clear()
        PetAlertFeed.resetDismissal()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification, rankingMap: RankingMap) {
        if (!connected || !IslandStore.overlay.value || !power.isInteractive || keyguard.isKeyguardLocked) return
        val prefs = PetAlertSettings.preferences.value
        val pkg = sbn.packageName
        if (!prefs.enabled) return
        if (pkg == packageName) {
            if (AlertDiagnostics.receiveTest(sbn.tag, sbn.id, ownPackage = true)) {
                PetAlertFeed.post(PetAlert(sbn.key, pkg, "X-ISLAND Pet", "Test popup",
                    postedAt = SystemClock.uptimeMillis(), testTag = sbn.tag))
            }
            return
        }
        if (pkg !in prefs.packages) return
        val n = sbn.notification
        val ranking = Ranking()
        val interrupted = rankingMap.getRanking(sbn.key, ranking) &&
            (!ranking.matchesInterruptionFilter() || ranking.importance == NotificationManager.IMPORTANCE_NONE)
        val candidate = IncomingAlert(
            packageName = pkg, ownPackage = pkg == packageName, anotherProfile = sbn.user != Process.myUserHandle(),
            systemSummary = n.flags and Notification.FLAG_GROUP_SUMMARY != 0,
            ongoing = sbn.isOngoing || n.flags and Notification.FLAG_FOREGROUND_SERVICE != 0,
            secret = n.visibility == Notification.VISIBILITY_SECRET,
            deferredCategory = n.category in deferred, interceptedByDnd = interrupted
        )
        if (!canMirror(prefs, candidate, overlayRunning = true, unlocked = true)) return
        val appName = runCatching {
            val info = packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
            packageManager.getApplicationLabel(info)
        }.getOrDefault(pkg)
        val (title, body) = if (prefs.showContent) runCatching {
            previewText(n.extras?.getCharSequence(Notification.EXTRA_TITLE), 65) to
                previewText(n.extras?.getCharSequence(Notification.EXTRA_TEXT), 140)
        }.getOrDefault(null to null) else null to null
        PetAlertFeed.post(PetAlert(sbn.key, pkg, previewText(appName, 44) ?: "App notification",
            title, body?.takeUnless { it == title }, SystemClock.uptimeMillis()))
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (connected) PetAlertFeed.removed(sbn.key)
    }
}

internal fun hasNotificationAccess(context: Context): Boolean =
    context.getSystemService(NotificationManager::class.java).isNotificationListenerAccessGranted(
        ComponentName(context, PetNotificationListener::class.java)
    )
