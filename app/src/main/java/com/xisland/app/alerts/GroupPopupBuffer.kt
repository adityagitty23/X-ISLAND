package com.xisland.app.alerts

internal const val GROUP_WAIT_MS = 475L
internal const val RECENT_CHILD_MS = 1_200L
internal const val MAX_PENDING_GROUPS = 8
internal data class PopupGroup(val pkg: String, val groupKey: String)

/** Main-thread only, in-memory. Keeps a summary only long enough to prefer a nearby ordinary child. */
internal class GroupPopupBuffer {
    private data class Pending(val alert: PetAlert, val due: Long)
    private val pending = LinkedHashMap<PopupGroup, Pending>()
    private val lastChild = LinkedHashMap<PopupGroup, Long>()

    fun offerSummary(group: PopupGroup, alert: PetAlert, now: Long): Boolean {
        // Replace an updated system key in all cases, including if Android regrouped it.
        val oldDeadline = pending.entries.firstOrNull { it.key == group }?.value?.due
        remove(alert.key)
        if (lastChild[group]?.let { now - it in 0 until RECENT_CHILD_MS } == true) return false
        if (group !in pending && pending.size >= MAX_PENDING_GROUPS) pending.remove(pending.keys.first())
        // A brief finite wait: repeated updates do not push its original deadline back.
        pending[group] = Pending(alert.copy(title = null, content = null), oldDeadline ?: now + GROUP_WAIT_MS)
        return true
    }

    fun noteChild(group: PopupGroup, now: Long) {
        pending.remove(group)
        lastChild.entries.removeAll { now - it.value >= RECENT_CHILD_MS }
        lastChild.remove(group)
        if (lastChild.size >= MAX_PENDING_GROUPS * 2) lastChild.remove(lastChild.keys.first())
        lastChild[group] = now
    }

    fun remove(sourceKey: String) { pending.entries.removeAll { it.value.alert.key == sourceKey } }

    fun nextDue(): Long? = pending.values.minOfOrNull { it.due }

    fun drain(now: Long): List<PetAlert> {
        val due = pending.values.filter { it.due <= now }.sortedBy { it.due }.map { it.alert }
        pending.entries.removeAll { it.value.due <= now }
        return due
    }

    fun clear() {
        pending.clear()
        lastChild.clear()
    }
}
