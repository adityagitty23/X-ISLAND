package com.xisland.app.alerts

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal object PetAlertSettings {
    private val state = MutableStateFlow(AlertPreferences())
    val preferences = state.asStateFlow()
    private var loaded = false
    var revision = 0L
        private set
    private fun prefs(context: Context) = context.getSharedPreferences("notification_preferences", Context.MODE_PRIVATE)

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val p = prefs(context)
        state.value = AlertPreferences(
            enabled = p.getBoolean("enabled", true),
            showContent = p.getBoolean("show_content", false),
            packages = p.getStringSet("packages", emptySet()).orEmpty().toSet(),
            whatsAppReplies = p.getBoolean("whatsapp_replies", false),
            scope = alertScopeFromStorage(p.getString("app_scope", null), p.contains("packages")),
            excludedPackages = p.getStringSet("excluded_packages", emptySet()).orEmpty().toSet(),
            animateIncomingCalls = p.getBoolean("animate_incoming_calls", true)
        )
    }

    fun save(context: Context, next: AlertPreferences) {
        // Drop current and queued previews after permission, privacy, or scope preferences change.
        if (next == state.value) return
        revision++
        PetReplyCoordinator.clear()
        PetAlertFeed.clear()
        SelectedAlertReport.clear()
        state.value = next
        prefs(context).edit().putBoolean("enabled", next.enabled).putBoolean("show_content", next.showContent)
            .putStringSet("packages", next.packages.toSet()).putBoolean("whatsapp_replies", next.whatsAppReplies)
            .putString("app_scope", next.scope.name).putStringSet("excluded_packages", next.excludedPackages.toSet())
            .putBoolean("animate_incoming_calls", next.animateIncomingCalls).apply()
    }
}
