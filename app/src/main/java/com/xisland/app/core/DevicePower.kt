package com.xisland.app.core

import android.content.Intent
import android.os.BatteryManager

internal enum class PowerSource(val label: String) {
    NONE(""), AC("AC power"), USB("USB power"), WIRELESS("Wireless power"),
    DOCK("Dock power"), OTHER("Power source unknown")
}

internal enum class PowerPhase(val label: String, val badgeLabel: String = label) {
    ON_BATTERY("On battery"),
    CHARGING("Charging"),
    FULL("Charge complete", "Full"),
    NOT_CHARGING("Connected, not charging", "On power"),
    CONNECTED("Power connected", "On power")
}

internal data class DevicePower(
    val percent: Int? = null,
    val source: PowerSource = PowerSource.NONE,
    val phase: PowerPhase = PowerPhase.ON_BATTERY,
) {
    val connected: Boolean get() = source != PowerSource.NONE

    companion object {
        fun fromBatteryBroadcast(intent: Intent): DevicePower {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val present = intent.getBooleanExtra(BatteryManager.EXTRA_PRESENT, true)
            val percent = if (present && scale > 0 && level in 0..scale) {
                (level.toLong() * 100 / scale).toInt()
            } else null
            val source = when (intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)) {
                0 -> PowerSource.NONE
                BatteryManager.BATTERY_PLUGGED_AC -> PowerSource.AC
                BatteryManager.BATTERY_PLUGGED_USB -> PowerSource.USB
                BatteryManager.BATTERY_PLUGGED_WIRELESS -> PowerSource.WIRELESS
                BatteryManager.BATTERY_PLUGGED_DOCK -> PowerSource.DOCK
                else -> PowerSource.OTHER
            }
            val phase = if (source == PowerSource.NONE) PowerPhase.ON_BATTERY else when (
                intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            ) {
                BatteryManager.BATTERY_STATUS_CHARGING -> PowerPhase.CHARGING
                BatteryManager.BATTERY_STATUS_FULL -> PowerPhase.FULL
                BatteryManager.BATTERY_STATUS_NOT_CHARGING,
                BatteryManager.BATTERY_STATUS_DISCHARGING -> PowerPhase.NOT_CHARGING
                else -> PowerPhase.CONNECTED
            }
            return DevicePower(percent, source, phase)
        }
    }
}
