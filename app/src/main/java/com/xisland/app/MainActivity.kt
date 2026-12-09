package com.xisland.app

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.xisland.app.core.DevicePower
import com.xisland.app.core.IslandStore
import com.xisland.app.alerts.AlertDiagnostics
import com.xisland.app.alerts.PetAlertFeed
import com.xisland.app.alerts.PetAlertSettings
import com.xisland.app.alerts.hasNotificationAccess
import com.xisland.app.overlay.IslandService
import com.xisland.app.overlay.PetRunPreference
import com.xisland.app.overlay.START_PET
import com.xisland.app.pet.PetDashboard
import com.xisland.app.pet.PetSettings

class MainActivity : ComponentActivity() {
    private var overlayAllowed by mutableStateOf(false)
    private var notificationAccess by mutableStateOf(false)
    private var devicePower by mutableStateOf<DevicePower?>(null)
    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_BATTERY_CHANGED) devicePower = DevicePower.fromBatteryBroadcast(intent)
        }
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(this, batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED)?.let { devicePower = DevicePower.fromBatteryBroadcast(it) }
    }

    override fun onStop() {
        unregisterReceiver(batteryReceiver)
        super.onStop()
    }

    private val notificationRequest = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        startOverlay()
    }

    private val popupTestRequest = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        AlertDiagnostics.sendTest(this)
    }

    private val torchRequest = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) Toast.makeText(this, "Flashlight access granted. Tap the pet control again.", Toast.LENGTH_LONG).show()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleTorchIntent(intent)
    }

    private fun handleTorchIntent(intent: Intent?) {
        if (intent?.getBooleanExtra("requestTorch", false) == true &&
            checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            intent.removeExtra("requestTorch")
            torchRequest.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transparent = android.graphics.Color.TRANSPARENT
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(transparent, transparent),
            navigationBarStyle = SystemBarStyle.light(transparent, transparent)
        )
        IslandStore.load(applicationContext)
        PetSettings.load(applicationContext)
        PetAlertSettings.load(applicationContext)
        handleTorchIntent(intent)
        setContent {
            PetDashboard(
                overlayAllowed = overlayAllowed,
                notificationAccess = notificationAccess,
                devicePower = devicePower,
                openOverlayAccess = ::openOverlaySettings,
                openNotificationAccess = ::openNotificationAccess,
                testPetPopup = ::testPetPopup,
                setOverlay = { enabled ->
                    when {
                        !enabled -> {
                            PetRunPreference.setStarted(this, false)
                            stopService(Intent(this, IslandService::class.java))
                        }
                        !overlayAllowed -> openOverlaySettings()
                        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
                            !getPreferences(MODE_PRIVATE).getBoolean("askedNotifications", false) -> {
                            getPreferences(MODE_PRIVATE).edit().putBoolean("askedNotifications", true).apply()
                            notificationRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        else -> startOverlay()
                    }
                },
                update = { PetSettings.save(applicationContext, it) }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        overlayAllowed = Settings.canDrawOverlays(this)
        notificationAccess = hasNotificationAccess(this)
        if (!notificationAccess) PetAlertFeed.clear()
        else AlertDiagnostics.reconnect(this)
    }

    private fun testPetPopup() {
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            AlertDiagnostics.sendTest(this)
        } else {
            popupTestRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun openNotificationAccess() {
        try {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        } catch (_: RuntimeException) {
            Toast.makeText(this, "Open Settings and look for Notification access.", Toast.LENGTH_LONG).show()
        }
    }

    private fun openOverlaySettings() {
        try {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        } catch (_: RuntimeException) {
            Toast.makeText(this, "Open Settings and look for Display over other apps.", Toast.LENGTH_LONG).show()
        }
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) return openOverlaySettings()
        try {
            ContextCompat.startForegroundService(this, Intent(this, IslandService::class.java).setAction(START_PET))
        } catch (_: RuntimeException) {
            Toast.makeText(this, "Android did not let X-ISLAND start.", Toast.LENGTH_LONG).show()
        }
    }
}
