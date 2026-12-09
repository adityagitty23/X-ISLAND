package com.xisland.app.alerts

import org.junit.Assert.*
import org.junit.Test

class PopupCategoryTest {
    private val pkg = "com.whatsapp"
    private val preview = AppAlertStatus(pkg, "WhatsApp", 1_000L, ReportStage.OPENED, "actual-channel")
    private val prefs = AlertPreferences(enabled = true, scope = AppAlertScope.SELECTED, packages = setOf(pkg))

    @Test fun onlyEligibleIndividualAlertsCanExposeActualCategory() {
        assertEquals("custom_id", channelShortcutId("custom_id", PopupRoute.IMMEDIATE))
        for (stage in PopupRoute.entries - PopupRoute.IMMEDIATE) assertNull(channelShortcutId("id", stage))
        for (id in listOf(null, "", " ", "bad\nID", "x".repeat(257))) assertNull(channelShortcutId(id, PopupRoute.IMMEDIATE))
    }

    @Test fun categoryRequiresCurrentAllowlistOptInAndRecentEvent() {
        assertEquals("actual-channel", preview.categoryToOpen(prefs, 1_000L))
        assertNull(preview.categoryToOpen(prefs.copy(enabled = false), 1_001L))
        assertNull(preview.categoryToOpen(prefs.copy(packages = emptySet()), 1_001L))
        assertNull(preview.categoryToOpen(prefs, 1_000L + CATEGORY_SHORTCUT_MS))
        assertNull(preview.categoryToOpen(prefs, 999L))
    }

    @Test fun foldedSummaryKeepsIndividualOutcomeAndItsCategory() {
        assertNull(groupReportStage(false, preview, pkg, 1_100L))
        assertEquals(ReportStage.GROUP_WAIT, groupReportStage(true, preview, pkg, 1_100L))
        assertEquals(ReportStage.GROUP_CHILD_AVAILABLE, groupReportStage(false, preview, "another.app", 1_100L))
    }

    @Test fun tightVerticalSpaceCanUseAReadableSidePopupEvenWithoutPanel() {
        val screen = ScreenBox(0, 0, 480, 120)
        val pet = ScreenBox(190, 30, 265, 95)
        assertEquals(PopupPlacement(273, 30, 207, 64), positionPopup(screen, pet, 275, 64, 8, minimumSideWidth = 160))
        assertNull(positionPopup(screen, pet, 275, 64, 8, minimumSideWidth = 208))
    }

    @Test fun lateralFallbackNeverOverlapsExpandedPanel() {
        val screen = ScreenBox(0, 0, 480, 120)
        val pet = ScreenBox(190, 30, 265, 95)
        val panel = ScreenBox(273, 10, 480, 110)
        assertEquals(PopupPlacement(0, 30, 182, 64), positionPopup(screen, pet, 275, 64, 8, panel, 160))
    }
}
