package com.xisland.app.alerts

import org.junit.Assert.*
import org.junit.Test

class AlertDiagnosticsTest {
    @Test fun distinguishesAccessFromAConnectedListener() {
        assertEquals(PopupSetup.GRANT_ACCESS, popupSetup(false, true, true, true, true))
        assertEquals(PopupSetup.CONNECT, popupSetup(true, false, true, true, true))
        assertEquals(PopupSetup.START_PET, popupSetup(true, true, false, true, true))
        assertEquals(PopupSetup.ENABLE_POPUPS, popupSetup(true, true, true, false, true))
    }
    @Test fun canTestAConnectedEnabledPetWithoutSelectingAThirdPartyApp() {
        assertTrue(canTestPopup(popupSetup(true, true, true, true, false)))
        assertTrue(canTestPopup(PopupSetup.READY))
        assertFalse(canTestPopup(PopupSetup.CONNECT))
    }
    @Test fun testTagsAreAcceptedOnlyFromOwnExplicitPendingTest() {
        assertTrue(acceptsTestTag("request", "request", true, true))
        assertFalse(acceptsTestTag("request", "request", false, true))
        assertFalse(acceptsTestTag("request", "other", true, true))
        assertFalse(acceptsTestTag("request", "request", true, false))
        assertFalse(acceptsTestTag(null, null, true, true))
    }
    @Test fun popupCanMoveBelowAnExpandedPanelInsteadOfOverlappingIt() {
        val screen = ScreenBox(20, 40, 440, 840)
        val pet = ScreenBox(176, 50, 263, 134)
        val panel = ScreenBox(60, 139, 403, 380)
        val result = positionPopup(screen, pet, 275, 64, 5, panel)
        assertEquals(385, result?.y ?: -1)
        assertNotNull(result)
    }
    @Test fun popupDoesNotCoverPanelOrPetWhenNoFreeRegionExists() {
        val screen = ScreenBox(20, 40, 440, 270)
        val pet = ScreenBox(173, 45, 261, 104)
        val panel = ScreenBox(25, 109, 435, 262)
        assertNull(positionPopup(screen, pet, 275, 64, 5, panel))
    }
}
