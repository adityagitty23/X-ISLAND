package com.xisland.app.overlay

import org.junit.Assert.*
import org.junit.Test

class OverlayRecoveryTest {
    @Test fun lockAndUnlockRestoresAlreadyEnabledPet() {
        assertEquals(OverlayVisibility.SHOW, overlayVisibility(true, true, true, true, false))
        assertEquals(OverlayVisibility.HIDE, overlayVisibility(true, true, false, false, true))
        assertEquals(OverlayVisibility.HIDE, overlayVisibility(true, true, true, true, true))
        assertEquals(OverlayVisibility.SHOW, overlayVisibility(true, true, true, true, false))
    }
    @Test fun displayAndPowerSignalsMustBothBeReady() {
        assertEquals(OverlayVisibility.HIDE, overlayVisibility(true, true, true, false, false))
        assertEquals(OverlayVisibility.HIDE, overlayVisibility(true, true, false, true, false))
    }
    @Test fun stopAndPermissionRevocationAlwaysWin() {
        assertEquals(OverlayVisibility.STOP, overlayVisibility(false, true, true, true, false))
        assertEquals(OverlayVisibility.STOP, overlayVisibility(true, false, true, true, false))
    }
    @Test fun wakeRetryEndsOnUnlockOrAtTheDeadline() {
        val deadline = 2_000L + WAKE_RETRY_WINDOW_MS
        assertTrue(retryWake(2_000L, deadline, OverlayVisibility.HIDE))
        assertFalse(retryWake(2_000L, deadline, OverlayVisibility.SHOW))
        assertFalse(retryWake(2_000L, deadline, OverlayVisibility.STOP))
        assertFalse(retryWake(deadline, deadline, OverlayVisibility.HIDE))
    }
    @Test fun rebootRestoreRequiresOptInEnabledPetAndPermission() {
        assertTrue(canRestoreAfterBoot(true, true, true))
        assertFalse(canRestoreAfterBoot(false, true, true))
        assertFalse(canRestoreAfterBoot(true, false, true))
        assertFalse(canRestoreAfterBoot(true, true, false))
    }
}
