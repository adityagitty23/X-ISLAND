package com.xisland.app.alerts

import org.junit.Assert.*
import org.junit.Test

class AlertScopeTest {
    @Test fun freshDefaultAcceptsEligibleAppsIncludingUnseenPackagesWithoutContent() {
        val prefs = AlertPreferences()
        assertEquals(AppAlertScope.ALL, prefs.scope)
        assertTrue(prefs.enabled)
        assertFalse(prefs.showContent)
        assertFalse(prefs.whatsAppReplies)
        assertTrue(prefs.hasApps)
        assertTrue(prefs.includes("new.app"))
        assertEquals(PopupRoute.IMMEDIATE, popupRoute(prefs, IncomingAlert("new.app"), true, true))
        assertEquals(PopupRoute.GROUP_FALLBACK, popupRoute(prefs, IncomingAlert("new.app", systemSummary = true), true, true))
    }

    @Test fun freshDefaultDoesNotBypassExistingPrivacyOrDeviceRules() {
        val prefs = AlertPreferences()
        val base = IncomingAlert("chat.app")
        assertEquals(PopupRoute.NONE, popupRoute(prefs, base, false, true))
        assertEquals(PopupRoute.NONE, popupRoute(prefs, base, true, false))
        assertEquals(PopupRoute.NONE, popupRoute(prefs, base.copy(ownPackage = true), true, true))
        assertEquals(PopupRoute.PROFILE, popupRoute(prefs, base.copy(anotherProfile = true), true, true))
        assertEquals(PopupRoute.PRIVATE, popupRoute(prefs, base.copy(secret = true), true, true))
        assertEquals(PopupRoute.ANDROID_BLOCKED, popupRoute(prefs, base.copy(interceptedByDnd = true), true, true))
    }

    @Test fun disablingOneAppDoesNotTurnOffOtherOrNewApps() {
        val prefs = AlertPreferences().withApp("blocked.app", false)
        assertFalse(prefs.includes("blocked.app"))
        assertTrue(prefs.includes("other.app"))
        assertTrue(prefs.includes("new.app"))
        assertEquals(PopupRoute.NONE, popupRoute(prefs, IncomingAlert("blocked.app", systemSummary = true), true, true))
        assertTrue(prefs.withApp("blocked.app", true).includes("blocked.app"))
    }

    @Test fun deselectAllRequiresExplicitChoicesAndSelectAllResetsExclusions() {
        val empty = AlertPreferences().withApp("blocked.app", false).deselectAll()
        assertFalse(empty.hasApps)
        assertFalse(empty.includes("new.app"))
        val one = empty.withApp("app.chosen", true)
        assertTrue(one.includes("app.chosen"))
        assertFalse(one.includes("new.app"))
        assertEquals(setOf("app.chosen"), one.packages)
        assertTrue(one.selectAll().includes("blocked.app"))
        assertTrue(one.selectAll().includes("new.app"))
    }

    @Test fun oldSelectionsMigrateWithoutBroadeningAndUnknownModeFailsClosed() {
        assertEquals(AppAlertScope.SELECTED, alertScopeFromStorage(null, hasLegacyChoices = true))
        assertEquals(AppAlertScope.ALL, alertScopeFromStorage(null, hasLegacyChoices = false))
        assertEquals(AppAlertScope.ALL, alertScopeFromStorage("ALL", hasLegacyChoices = true))
        assertEquals(AppAlertScope.SELECTED, alertScopeFromStorage("invalid", hasLegacyChoices = false))
    }

    @Test fun allAppsModeCannotBypassReplyOptInOrPerAppExclusion() {
        val allowed = AlertPreferences(showContent = true, whatsAppReplies = true)
        assertTrue(quickRepliesEnabled(allowed, WHATSAPP_PACKAGE))
        assertFalse(quickRepliesEnabled(allowed.withApp(WHATSAPP_PACKAGE, false), WHATSAPP_PACKAGE))
        assertFalse(quickRepliesEnabled(AlertPreferences(), WHATSAPP_PACKAGE))
    }
}
