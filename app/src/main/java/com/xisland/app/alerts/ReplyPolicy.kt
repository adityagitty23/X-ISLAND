package com.xisland.app.alerts

internal const val WHATSAPP_PACKAGE = "com.whatsapp"
internal const val REPLY_TIMEOUT_MS = 120_000L
internal const val MAX_REPLY_LENGTH = 500

internal fun quickRepliesEnabled(prefs: AlertPreferences, pkg: String): Boolean =
    pkg == WHATSAPP_PACKAGE && prefs.enabled && prefs.showContent && prefs.whatsAppReplies && pkg in prefs.packages

internal data class ReplyActionPolicy(
    val replySemantic: Boolean,
    val authenticatedAction: Boolean,
    val mutable: Boolean,
    val creatorMatches: Boolean,
    val backgroundAction: Boolean,
    val freeFormInput: Boolean,
    val resultKey: String
)

internal fun canUseReplyAction(action: ReplyActionPolicy): Boolean =
    action.replySemantic && !action.authenticatedAction && action.mutable && action.creatorMatches &&
        action.backgroundAction && action.freeFormInput && action.resultKey.isNotBlank() &&
        action.resultKey.length <= 256 && action.resultKey.none(Char::isISOControl)

internal fun replyText(raw: CharSequence): String? {
    if (raw.length > MAX_REPLY_LENGTH) return null
    val clean = raw.toString().trim()
    return clean.takeIf {
        it.any { c -> !c.isWhitespace() && !c.isISOControl() && Character.getType(c) != Character.FORMAT.toInt() } &&
            it.none { c -> c.isISOControl() && c != '\n' && c != '\t' }
    }
}

internal fun isReplyFresh(tappedAt: Long, now: Long): Boolean = now - tappedAt in 0 until REPLY_TIMEOUT_MS

internal fun sameReplySource(key: String, publishedAt: Long?, currentKey: String, currentPostTime: Long): Boolean =
    key == currentKey && publishedAt != null && publishedAt == currentPostTime
