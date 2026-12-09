package com.xisland.app.alerts

import org.junit.Assert.*
import org.junit.Test

class GroupPopupTest {
    private val pkg = "chat.example"
    private val mail = "mail.example"
    private val prefs = AlertPreferences(enabled = true, scope = AppAlertScope.SELECTED, packages = setOf(pkg, mail))
    private val group = PopupGroup(pkg, "messages")
    private val notice = PetAlert("summary", pkg, "Chat", "Sensitive title", "Sensitive text", 0L)

    @Test fun groupFallbackIsAvailableToEverySelectedAppButNotUnselectedApps() {
        for (selected in listOf(pkg, mail)) {
            assertEquals(PopupRoute.GROUP_FALLBACK, popupRoute(prefs, IncomingAlert(selected, systemSummary = true), true, true))
            assertEquals(PopupRoute.IMMEDIATE, popupRoute(prefs, IncomingAlert(selected), true, true))
        }
        assertEquals(PopupRoute.NONE, popupRoute(prefs, IncomingAlert("unselected", systemSummary = true), true, true))
    }
    @Test fun summaryFallbackDoesNotBypassPrivacyOrAndroidFiltering() {
        val summary = IncomingAlert(pkg, systemSummary = true)
        assertEquals(PopupRoute.PRIVATE, popupRoute(prefs, summary.copy(secret = true), true, true))
        assertEquals(PopupRoute.PROFILE, popupRoute(prefs, summary.copy(anotherProfile = true), true, true))
        assertEquals(PopupRoute.ANDROID_BLOCKED, popupRoute(prefs, summary.copy(interceptedByDnd = true), true, true))
        assertEquals(PopupRoute.DEFERRED, popupRoute(prefs, summary.copy(ongoing = true), true, true))
        assertEquals(PopupRoute.NONE, popupRoute(prefs, summary, true, false))
    }
    @Test fun summaryOnlyEmitsOnceAfterTheWaitAndNeverIncludesContent() {
        val b = GroupPopupBuffer()
        assertTrue(b.offerSummary(group, notice, 1_000))
        assertTrue(b.drain(1_000 + GROUP_WAIT_MS - 1).isEmpty())
        val popup = b.drain(1_000 + GROUP_WAIT_MS).single()
        assertEquals("Chat", popup.appLabel)
        assertNull(popup.title)
        assertNull(popup.content)
        assertTrue(b.drain(2_000).isEmpty())
    }
    @Test fun childWinsWhetherDeliveredBeforeOrAfterTheSummary() {
        val b = GroupPopupBuffer()
        assertTrue(b.offerSummary(group, notice, 1_000))
        b.noteChild(group, 1_200)
        assertTrue(b.drain(2_000).isEmpty())
        assertFalse(b.offerSummary(group, notice, 2_050))
        assertTrue(b.offerSummary(group, notice, 1_200 + RECENT_CHILD_MS))
    }
    @Test fun repeatedSummaryDoesNotExtendDeadlineAndRemovedAlertDoesNotFlush() {
        val b = GroupPopupBuffer()
        b.offerSummary(group, notice, 1_000)
        b.offerSummary(group, notice.copy(postedAt = 1_150), 1_150)
        assertEquals(1_000 + GROUP_WAIT_MS, b.nextDue())
        b.remove(notice.key)
        assertNull(b.nextDue())
        assertTrue(b.drain(2_000).isEmpty())
    }
    @Test fun groupsDoNotInterfereAcrossAppsAndStorageStaysBounded() {
        val b = GroupPopupBuffer()
        b.noteChild(group, 100)
        assertTrue(b.offerSummary(PopupGroup(mail, group.groupKey), notice.copy(packageName = mail), 150))
        repeat(MAX_PENDING_GROUPS * 2) { i ->
            b.offerSummary(PopupGroup(mail, "mail-$i"), notice.copy(key = "mail-$i", packageName = mail), 200 + i.toLong())
        }
        assertEquals(MAX_PENDING_GROUPS, b.drain(2_000).size)
    }
}
