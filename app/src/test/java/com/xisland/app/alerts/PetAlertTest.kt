package com.xisland.app.alerts

import org.junit.Assert.*
import org.junit.Test

class PetAlertTest {
    private val enabled = AlertPreferences(enabled = true, scope = AppAlertScope.SELECTED, packages = setOf("com.whatsapp"))
    private val message = IncomingAlert("com.whatsapp")
    @Test fun requiresOptInUnambiguousAppSelectionAndVisiblePet() {
        assertTrue(canMirror(enabled, message, true, true))
        assertFalse(canMirror(enabled.copy(enabled = false), message, true, true))
        assertFalse(canMirror(enabled.copy(packages = emptySet()), message, true, true))
        assertFalse(canMirror(enabled, message.copy(packageName = "other.app"), true, true))
        assertFalse(canMirror(enabled, message, false, true))
        assertFalse(canMirror(enabled, message, true, false))
    }

    @Test fun ignoresSummariesSecretOngoingAndManagedContent() {
        for (event in listOf(message.copy(secret = true), message.copy(ownPackage = true),
            message.copy(systemSummary = true), message.copy(anotherProfile = true), message.copy(ongoing = true),
            message.copy(interceptedByDnd = true), message.copy(deferredCategory = true))) {
            assertFalse(canMirror(enabled, event, true, true))
        }
    }

    @Test fun safePreviewTrimsBoundsAndKeepsEmoji() {
        assertEquals("Hi 👋", previewText("  Hi\n\t\u202e👋\u2069", 10))
        assertEquals("Hi 👋", previewText("Hi 👋 there", 4))
        assertNull(previewText("\u202e\n ", 20))
        assertEquals(65, previewText("a".repeat(10_000), 65)?.length)
    }

    @Test fun duplicateUpdatesAreNotReplayedButNewTextIs() {
        val first = PetAlert("same", "com.whatsapp", "WhatsApp", "Title", "Old", postedAt = 1000)
        assertEquals(8000L, first.expiresAt)
        assertTrue(isDuplicate(first, first.copy(postedAt = 1200)))
        assertFalse(isDuplicate(first, first.copy(postedAt = 1200, content = "New")))
        assertFalse(isDuplicate(first, first.copy(postedAt = 2600)))
        assertFalse(isDuplicate(first, first.copy(postedAt = 700)))
    }

    @Test fun popupStaysInSafeBoundsWithoutCoveringPet() {
        val screen = ScreenBox(20, 40, 440, 840)
        assertEquals(PopupPlacement(20, 148, 275, 64),
            positionPopup(screen, ScreenBox(23, 50, 107, 140), 275, 64, 8))
        assertEquals(PopupPlacement(165, 678, 275, 64),
            positionPopup(screen, ScreenBox(330, 750, 420, 832), 275, 64, 8))
        assertNull(positionPopup(ScreenBox(0, 10, 85, 94), ScreenBox(0, 25, 80, 90), 275, 64, 8))
    }
}
