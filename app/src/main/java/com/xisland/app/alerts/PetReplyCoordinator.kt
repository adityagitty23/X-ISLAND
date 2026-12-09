package com.xisland.app.alerts

import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

internal data class NativeReplyTarget(val input: RemoteInput, val pending: PendingIntent, val label: String)

internal data class ReplySession(
    val token: String, val alert: PetAlert, val target: NativeReplyTarget, val openedAt: Long
)
internal enum class ReplyResult { HANDED_OFF, EXPIRED, FAILED, EMPTY }

/** All operations are on the main thread. Nothing is written to disk. */
internal object PetReplyCoordinator {
    const val EXTRA_TOKEN = "com.xisland.app.private_reply_token"
    private val main = Handler(Looper.getMainLooper())
    private var listener: PetNotificationListener? = null
    private val state = MutableStateFlow<ReplySession?>(null)
    val session = state.asStateFlow()
    private val expire = Runnable { clear() }

    fun bind(source: PetNotificationListener) {
        if (listener !== source) clear()
        listener = source
    }

    fun unbind(source: PetNotificationListener) {
        if (listener !== source) return
        listener = null
        clear()
    }

    fun clearWhenSourceChanges(key: String) {
        if (state.value?.alert?.key == key) clear()
    }

    fun open(context: Context, alert: PetAlert): Boolean {
        val now = SystemClock.uptimeMillis()
        if (state.value != null || alert.expiresAt <= now || PetAlertFeed.current.value != alert) return false
        val target = listener?.resolveReplyTarget(alert) ?: return false
        val token = UUID.randomUUID().toString()
        state.value = ReplySession(token, alert, target, now)
        main.postAtTime(expire, now + REPLY_TIMEOUT_MS)
        val opened = runCatching {
            context.startActivity(Intent(context, PetReplyActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
                .putExtra(EXTRA_TOKEN, token))
        }.isSuccess
        if (!opened) clear(token)
        return opened
    }

    fun send(context: Context, token: String, typed: CharSequence): ReplyResult {
        val content = replyText(typed) ?: return ReplyResult.EMPTY
        val session = state.value?.takeIf { it.token == token } ?: return ReplyResult.EXPIRED
        val current = if (isReplyFresh(session.openedAt, SystemClock.uptimeMillis())) {
            listener?.resolveReplyTarget(session.alert)
        } else null
        // A notification can be edited/replaced while the user is typing. Never redirect the draft.
        if (current == null || current.pending != session.target.pending ||
            current.input.resultKey != session.target.input.resultKey || current.label != session.target.label) {
            clear(token)
            return ReplyResult.EXPIRED
        }
        clear(token) // Consume before handing off. No retry can duplicate the reply.
        return try {
            val fill = Intent()
            RemoteInput.addResultsToIntent(arrayOf(current.input), fill, Bundle().apply {
                putCharSequence(current.input.resultKey, content)
            })
            RemoteInput.setResultsSource(fill, RemoteInput.SOURCE_FREE_FORM_INPUT)
            current.pending.send(context, 0, fill)
            ReplyResult.HANDED_OFF
        } catch (_: PendingIntent.CanceledException) {
            ReplyResult.EXPIRED
        } catch (_: RuntimeException) {
            ReplyResult.FAILED
        }
    }

    fun clear(token: String? = null) {
        if (token != null && state.value?.token != token) return
        main.removeCallbacks(expire)
        state.value = null
    }
}
