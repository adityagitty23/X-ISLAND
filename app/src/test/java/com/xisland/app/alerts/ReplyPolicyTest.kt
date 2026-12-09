package com.xisland.app.alerts

import org.junit.Assert.*
import org.junit.Test

class ReplyPolicyTest {
    private val prefs = AlertPreferences(true, true, setOf(WHATSAPP_PACKAGE, "other.app"), true, AppAlertScope.SELECTED)
    private val action = ReplyActionPolicy(true, false, true, true, true, true, "reply")

    @Test fun requiresWhatsAppSelectionMessagePreviewAndSeparateOptIn() {
        assertTrue(quickRepliesEnabled(prefs, WHATSAPP_PACKAGE))
        assertFalse(quickRepliesEnabled(prefs, "other.app"))
        assertFalse(quickRepliesEnabled(prefs.copy(packages = emptySet()), WHATSAPP_PACKAGE))
        assertFalse(quickRepliesEnabled(prefs.copy(showContent = false), WHATSAPP_PACKAGE))
        assertFalse(quickRepliesEnabled(prefs.copy(enabled = false), WHATSAPP_PACKAGE))
        assertFalse(quickRepliesEnabled(prefs.copy(whatsAppReplies = false), WHATSAPP_PACKAGE))
    }

    @Test fun acceptsOnlyMutableAndUnambiguousPublisherOwnedFreeFormReply() {
        assertTrue(canUseReplyAction(action))
        for (unsafe in listOf(action.copy(replySemantic = false), action.copy(authenticatedAction = true),
            action.copy(mutable = false), action.copy(creatorMatches = false), action.copy(backgroundAction = false),
            action.copy(freeFormInput = false), action.copy(resultKey = "\u0000"), action.copy(resultKey = " "))) {
            assertFalse(canUseReplyAction(unsafe))
        }
    }

    @Test fun boundsTextAndNeverInventsAReply() {
        assertEquals("Hey 👋\nSee you", replyText(" Hey 👋\nSee you "))
        assertNull(replyText("  "))
        assertNull(replyText("\u200B"))
        assertNull(replyText("Too\u0001long"))
        assertNull(replyText("a".repeat(MAX_REPLY_LENGTH + 1)))
        assertEquals(MAX_REPLY_LENGTH, replyText("a".repeat(MAX_REPLY_LENGTH))?.length)
    }

    @Test fun neverRetargetsAnUpdatedOrDifferentSource() {
        assertTrue(sameReplySource("one", 123L, "one", 123L))
        assertFalse(sameReplySource("one", null, "one", 123L))
        assertFalse(sameReplySource("one", 123L, "two", 123L))
        assertFalse(sameReplySource("one", 123L, "one", 124L))
    }

    @Test fun sessionCannotBeUsedAfterExpiry() {
        assertTrue(isReplyFresh(12_000L, 12_001L))
        assertFalse(isReplyFresh(12_000L, 11_999L))
        assertFalse(isReplyFresh(12_000L, 12_000L + REPLY_TIMEOUT_MS))
    }
}
