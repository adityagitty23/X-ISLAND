package com.xisland.app.alerts

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal object PetAlertSettings {
    private val state = MutableStateFlow(AlertPreferences())
    val preferences = state.asStateFlow()
    private var loaded = false
    private fun prefs(context: Context) = context.getSharedPreferences("notification_preferences", Context.MODE_PRIVATE)

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val p = prefs(context)
        state.value = AlertPreferences(p.getBoolean("enabled", false), p.getBoolean("show_content", false),
            p.getStringSet("packages", emptySet()).orEmpty().toSet(), p.getBoolean("whatsapp_replies", false))
    }

    fun save(context: Context, next: AlertPreferences) {
        // Drop the current preview immediately when privacy settings or the allowlist change.
        PetReplyCoordinator.clear()
        PetAlertFeed.clear()
        SelectedAlertReport.clear()
        state.value = next
        prefs(context).edit().putBoolean("enabled", next.enabled).putBoolean("show_content", next.showContent)
            .putStringSet("packages", next.packages.toSet()).putBoolean("whatsapp_replies", next.whatsAppReplies).apply()
    }
}
