package com.xisland.app.alerts

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.xisland.app.core.IslandStore

class PetNotificationListener : NotificationListenerService() {
    private var connected = false
    private val main = Handler(Looper.getMainLooper())
    private val groups = GroupPopupBuffer()
    private var groupRevision = -1L
    private val deliverGrouped = Runnable { flushGrouped() }
    private val keyguard by lazy { getSystemService(KeyguardManager::class.java) }
    private val power by lazy { getSystemService(PowerManager::class.java) }
    private val deferred = setOf(Notification.CATEGORY_PROGRESS, Notification.CATEGORY_TRANSPORT,
        Notification.CATEGORY_SERVICE, Notification.CATEGORY_CALL, Notification.CATEGORY_ALARM)

    override fun onListenerConnected() {
        connected = true
        AlertDiagnostics.listenerConnected(true)
        PetAlertSettings.load(applicationContext)
        PetReplyCoordinator.bind(this)
    }

    override fun onListenerDisconnected() { resetDelivery() }

    override fun onDestroy() {
        resetDelivery()
        super.onDestroy()
    }

    private fun resetDelivery() {
        connected = false
        PetReplyCoordinator.unbind(this)
        AlertDiagnostics.listenerConnected(false)
        main.removeCallbacks(deliverGrouped)
        groups.clear()
        SelectedAlertReport.clear()
        PetAlertFeed.clear()
        PetAlertFeed.resetDismissal()
    }

    private fun canShowNow() = connected && IslandStore.overlay.value && power.isInteractive && !keyguard.isKeyguardLocked

    private fun scheduleGrouped() {
        main.removeCallbacks(deliverGrouped)
        groups.nextDue()?.let { main.postAtTime(deliverGrouped, it) }
    }

    private fun syncGroupPolicy() {
        val revision = PetAlertSettings.revision
        if (groupRevision == revision) return
        groupRevision = revision
        groups.clear()
    }

    private fun flushGrouped() {
        syncGroupPolicy()
        val now = SystemClock.uptimeMillis()
        val due = groups.drain(now)
        if (canShowNow()) {
            val prefs = PetAlertSettings.preferences.value
            for (alert in due) {
                if (prefs.enabled && prefs.includes(alert.packageName)) emit(alert.copy(postedAt = now))
            }
        } else groups.clear()
        scheduleGrouped()
    }

    private fun emit(alert: PetAlert, channelId: String? = null) {
        SelectedAlertReport.set(alert.packageName, alert.appLabel, alert.postedAt, ReportStage.QUEUED, channelId)
        val outcome = PetAlertFeed.post(alert)
        if (outcome != AlertPostResult.SHOWN) {
            SelectedAlertReport.set(alert.packageName, alert.appLabel, alert.postedAt,
                if (outcome == AlertPostResult.DEFERRED_BY_CALL) ReportStage.CALL_PRIORITY else ReportStage.DUPLICATE, channelId)
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification, rankingMap: RankingMap) {
        PetReplyCoordinator.clearWhenSourceChanges(sbn.key)
        if (!canShowNow()) return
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
        if (!prefs.includes(pkg)) return
        syncGroupPolicy()
        val n = sbn.notification
        val ranking = Ranking()
        val ranked = rankingMap.getRanking(sbn.key, ranking)
        val interrupted = ranked &&
            (!ranking.matchesInterruptionFilter() || ranking.importance == NotificationManager.IMPORTANCE_NONE)
        val summary = n.flags and Notification.FLAG_GROUP_SUMMARY != 0
        val anotherProfile = sbn.user != Process.myUserHandle()
        val secret = n.visibility == Notification.VISIBILITY_SECRET
        val call = prefs.animateIncomingCalls && ranked && !interrupted && !summary && !anotherProfile &&
            !secret && isPlatformIncomingCall(n)
        if (!call) PetAlertFeed.endCall(sbn.key)
        val candidate = IncomingAlert(
            packageName = pkg, ownPackage = pkg == packageName, anotherProfile = anotherProfile,
            systemSummary = summary,
            ongoing = sbn.isOngoing || n.flags and Notification.FLAG_FOREGROUND_SERVICE != 0,
            secret = secret, deferredCategory = n.category in deferred, interceptedByDnd = interrupted,
            isIncomingCall = call
        )
        val route = popupRoute(prefs, candidate, overlayRunning = true, unlocked = true)
        // No package metadata from work/other profiles or secret alerts is retained.
        if (route == PopupRoute.NONE || route == PopupRoute.PROFILE || route == PopupRoute.PRIVATE) return
        val label = previewText(runCatching {
            val info = packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
            packageManager.getApplicationLabel(info)
        }.getOrDefault(pkg), 44) ?: "App notification"
        val now = SystemClock.uptimeMillis()
        val group = if (sbn.isGroup || candidate.systemSummary) PopupGroup(pkg, sbn.groupKey.orEmpty()) else null
        when (route) {
            PopupRoute.GROUP_FALLBACK -> {
                val accepted = groups.offerSummary(checkNotNull(group), PetAlert(sbn.key, pkg, label, postedAt = now), now)
                groupReportStage(accepted, SelectedAlertReport.latest.value, pkg, now)?.let {
                    SelectedAlertReport.set(pkg, label, now, it)
                }
                scheduleGrouped()
            }
            PopupRoute.IMMEDIATE -> {
                if (group != null) { groups.noteChild(group, now); scheduleGrouped() }
                if (call) {
                    val caller = if (prefs.showContent) runCatching {
                        previewText(n.extras?.getCharSequence(Notification.EXTRA_TITLE), 65)
                    }.getOrNull() else null
                    emit(PetAlert(sbn.key, pkg, label, title = "Incoming call", content = caller,
                        postedAt = now, isIncomingCall = true))
                    return
                }
                val (title, body) = if (prefs.showContent) runCatching {
                    previewText(n.extras?.getCharSequence(Notification.EXTRA_TITLE), 65) to
                        previewText(n.extras?.getCharSequence(Notification.EXTRA_TEXT), 140)
                }.getOrDefault(null to null) else null to null
                val nativeReply = if (quickRepliesEnabled(prefs, pkg)) {
                    runCatching { replyFrom(sbn) }.getOrNull()
                } else null
                emit(PetAlert(sbn.key, pkg, label, title, body?.takeUnless { it == title }, now,
                    replyPostTime = sbn.postTime.takeIf { nativeReply != null }),
                    channelShortcutId((if (ranked) ranking.channel?.id else null) ?: n.channelId, route))
            }
            PopupRoute.DEFERRED -> SelectedAlertReport.set(pkg, label, now, ReportStage.DEFERRED)
            PopupRoute.ANDROID_BLOCKED -> SelectedAlertReport.set(pkg, label, now, ReportStage.ANDROID_BLOCKED)
            PopupRoute.NONE, PopupRoute.PROFILE, PopupRoute.PRIVATE -> Unit
        }
    }

    private fun isPlatformIncomingCall(n: Notification): Boolean {
        if (Build.VERSION.SDK_INT < 34 || n.category != Notification.CATEGORY_CALL) return false
        return runCatching {
            n.extras?.getString(Notification.EXTRA_TEMPLATE) == Notification.CallStyle::class.java.name &&
                n.extras?.getInt(Notification.EXTRA_CALL_TYPE) == Notification.CallStyle.CALL_TYPE_INCOMING
        }.getOrDefault(false)
    }

    override fun onNotificationRankingUpdate(rankingMap: RankingMap) {
        val call = PetAlertFeed.current.value?.takeIf { it.isIncomingCall } ?: return
        val rank = Ranking()
        if (!canShowNow()) {
            PetAlertFeed.clear()
            return
        }
        if (!rankingMap.getRanking(call.key, rank) || !rank.matchesInterruptionFilter() ||
            rank.importance == NotificationManager.IMPORTANCE_NONE) PetAlertFeed.endCall(call.key)
    }

    /** Re-read exactly this still-active Android notification, not the alert cached by the popup. */
    internal fun resolveReplyTarget(alert: PetAlert): NativeReplyTarget? = runCatching {
        if (!canShowNow() || !hasNotificationAccess(this) ||
            !quickRepliesEnabled(PetAlertSettings.preferences.value, alert.packageName)) return null
        val source = getActiveNotifications(arrayOf(alert.key))?.singleOrNull() ?: return null
        if (!sameReplySource(alert.key, alert.replyPostTime, source.key, source.postTime) ||
            source.packageName != alert.packageName) return null
        val rank = Ranking()
        val current = currentRanking ?: return null
        if (!current.getRanking(source.key, rank) || !rank.matchesInterruptionFilter() ||
            rank.importance == NotificationManager.IMPORTANCE_NONE) return null
        replyFrom(source)
    }.getOrNull()

    private fun replyFrom(source: StatusBarNotification): NativeReplyTarget? {
        if (source.packageName != WHATSAPP_PACKAGE || source.user != Process.myUserHandle() || source.isOngoing) return null
        val n = source.notification
        if (n.flags and (Notification.FLAG_GROUP_SUMMARY or Notification.FLAG_FOREGROUND_SERVICE) != 0 ||
            n.visibility == Notification.VISIBILITY_SECRET || n.category in deferred) return null
        val label = previewText(n.extras?.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE), 80)
            ?: previewText(n.extras?.getCharSequence(Notification.EXTRA_TITLE), 80) ?: return null
        return n.actions.orEmpty().mapNotNull { action ->
            val pending = action.actionIntent ?: return@mapNotNull null
            val input = action.remoteInputs?.singleOrNull() ?: return@mapNotNull null
            val policy = ReplyActionPolicy(
                replySemantic = action.semanticAction == Notification.Action.SEMANTIC_ACTION_REPLY,
                authenticatedAction = action.isAuthenticationRequired,
                mutable = !pending.isImmutable,
                creatorMatches = pending.creatorPackage == source.packageName && pending.creatorUserHandle == source.user,
                backgroundAction = pending.isBroadcast || pending.isService,
                freeFormInput = input.allowFreeFormInput,
                resultKey = input.resultKey
            )
            if (canUseReplyAction(policy)) NativeReplyTarget(input, pending, label) else null
        }.singleOrNull()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        PetReplyCoordinator.clearWhenSourceChanges(sbn.key)
        if (!connected) return
        groups.remove(sbn.key)
        scheduleGrouped()
        PetAlertFeed.removed(sbn.key)
    }
}

internal fun hasNotificationAccess(context: Context): Boolean =
    context.getSystemService(NotificationManager::class.java).isNotificationListenerAccessGranted(
        ComponentName(context, PetNotificationListener::class.java)
    )
