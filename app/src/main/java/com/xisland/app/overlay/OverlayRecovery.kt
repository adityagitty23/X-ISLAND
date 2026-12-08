package com.xisland.app.overlay

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import com.xisland.app.pet.PetSettings

internal const val START_PET = "com.xisland.pet.action.START"
internal const val RESTORE_PET = "com.xisland.pet.action.RESTORE"
// Keep the old action so an existing stop notification still works during an update.
internal const val STOP_PET = "com.xisland.app.STOP"
internal const val WAKE_RETRY_WINDOW_MS = 15_000L

internal object PetRunPreference {
    private fun prefs(context: Context) = context.getSharedPreferences("pet_runtime", Context.MODE_PRIVATE)
    fun wasStarted(context: Context) = prefs(context).getBoolean("user_enabled", false)
    fun setStarted(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean("user_enabled", value).apply()
    }
}

internal enum class OverlayVisibility { SHOW, HIDE, STOP }
internal fun overlayVisibility(enabled: Boolean, permission: Boolean, interactive: Boolean,
    displayOn: Boolean, keyguardLocked: Boolean): OverlayVisibility = when {
    !enabled || !permission -> OverlayVisibility.STOP
    !interactive || !displayOn || keyguardLocked -> OverlayVisibility.HIDE
    else -> OverlayVisibility.SHOW
}

internal fun canRestoreAfterBoot(enabled: Boolean, optedIn: Boolean, permission: Boolean) =
    enabled && optedIn && permission

internal fun retryWake(now: Long, retryUntil: Long, visibility: OverlayVisibility) =
    now < retryUntil && visibility == OverlayVisibility.HIDE

class PetBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        PetSettings.load(context.applicationContext)
        if (!canRestoreAfterBoot(
                PetRunPreference.wasStarted(context), PetSettings.appearance.value.restoreAfterRestart,
                Settings.canDrawOverlays(context)
            )) return
        try {
            ContextCompat.startForegroundService(context, Intent(context, IslandService::class.java).setAction(RESTORE_PET))
        } catch (e: RuntimeException) {
            // No alarms, hidden retries or permission escalation if Android/OEM disallows this start.
            Log.w("XIslandPet", "Android did not allow restore after boot", e)
        }
    }
}
