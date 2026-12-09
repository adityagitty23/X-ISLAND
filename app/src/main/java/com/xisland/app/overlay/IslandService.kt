package com.xisland.app.overlay

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.os.*
import android.provider.Settings
import android.view.Display
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.xisland.app.MainActivity
import com.xisland.app.R
import com.xisland.app.core.*
import com.xisland.app.alerts.PetAlertFeed
import com.xisland.app.alerts.PetAlertSettings
import com.xisland.app.alerts.PetReplyCoordinator
import com.xisland.app.alerts.SelectedAlertReport
import com.xisland.app.pet.PetSettings
import com.xisland.app.pet.PetWindow
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest

class IslandService : Service() {
    private lateinit var overlay: PetWindow
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private var receiverRegistered = false
    private var displayRegistered = false
    private val displayManager by lazy { getSystemService(DisplayManager::class.java) }
    private val powerManager by lazy { getSystemService(PowerManager::class.java) }
    private val keyguard by lazy { getSystemService(KeyguardManager::class.java) }
    private var displayState: Int? = null
    private var wakeRetryUntil = 0L
    private val wakeRetry = Runnable { reconcileWake() }
    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = Unit
        override fun onDisplayRemoved(displayId: Int) = Unit
        override fun onDisplayChanged(displayId: Int) {
            if (displayId != Display.DEFAULT_DISPLAY) return
            val newState = displayManager.getDisplay(displayId)?.state
            if (displayState == newState) return
            displayState = newState
            if (newState == Display.STATE_ON) checkAfterWake() else screenSleeping()
        }
    }
    private var charging = false
    private var battery = -1
    private var completed: IslandClock? = null
    private var torchId: String? = null
    private var torchOn = false
    private var torchWatching = false
    private val cameraManager by lazy { getSystemService(CameraManager::class.java) }
    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchId) torchOn = enabled
        }
        override fun onTorchModeUnavailable(cameraId: String) {
            if (cameraId == torchId) torchOn = false
        }
    }
    private var job: Job? = null
    private val eventReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_BATTERY_CHANGED -> {
                    charging = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                    battery = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else -1
                    repaint()
                }
                Intent.ACTION_SCREEN_OFF -> screenSleeping()
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> checkAfterWake()
            }
        }
    }

    override fun onBind(intent: Intent?) = null

    override fun onCreate() {
        super.onCreate()
        IslandStore.load(applicationContext)
        PetSettings.load(applicationContext)
        PetAlertSettings.load(applicationContext)
        overlay = PetWindow(this, ::runControl, ::overlayFailed)
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("island_active", "Pet status", NotificationManager.IMPORTANCE_LOW))
        nm.createNotificationChannel(NotificationChannel("island_timer", "Timer finished", NotificationManager.IMPORTANCE_HIGH))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        val userStart = action == START_PET
        val hasPermission = Settings.canDrawOverlays(this)
        if (action == STOP_PET || !hasPermission) {
            PetRunPreference.setStarted(this, false)
            stopSelf()
            return START_NOT_STICKY
        }
        if (!userStart && !PetRunPreference.wasStarted(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (action == RESTORE_PET && !PetSettings.appearance.value.restoreAfterRestart) {
            stopSelf()
            return START_NOT_STICKY
        }
        val status = NotificationCompat.Builder(this, "island_active")
            .setSmallIcon(R.drawable.ic_status).setContentTitle("X-ISLAND is on")
            .setContentText("Tap to open settings or stop the overlay.")
            .setContentIntent(openIntent()).setOngoing(true).setOnlyAlertOnce(true)
            .addAction(0, "Stop pet", PendingIntent.getService(this, 1,
                Intent(this, IslandService::class.java).setAction(STOP_PET),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)).build()
        try {
            val serviceType = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                else ServiceInfo.FOREGROUND_SERVICE_TYPE_NONE
            ServiceCompat.startForeground(this, 100, status, serviceType)
        } catch (_: RuntimeException) {
            show("Android prevented X-ISLAND from starting.")
            stopSelf()
            return START_NOT_STICKY
        }
        if (userStart) PetRunPreference.setStarted(this, true)
        if (job != null) {
            checkAfterWake()
            return START_STICKY
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(this, eventReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)?.let {
            if (it.action == Intent.ACTION_BATTERY_CHANGED) eventReceiver.onReceive(this, it)
        }
        receiverRegistered = true
        displayState = displayManager.getDisplay(Display.DEFAULT_DISPLAY)?.state
        displayManager.registerDisplayListener(displayListener, handler)
        displayRegistered = true
        IslandStore.setOverlay(true)
        job = scope.launch {
            launch { PetAlertFeed.current.collect { overlay.preview(it) } }
            launch { PetSettings.appearance.collect { overlay.appearance = it; applyVisibility(); repaint() } }
            launch {
                IslandStore.clock.collectLatest { clock ->
                    if (clock != completed && clock?.done(SystemClock.elapsedRealtime()) != true) completed = null
                    repaint()
                    if (clock == null) return@collectLatest
                    while (isActive) {
                        val now = SystemClock.elapsedRealtime()
                        if (clock.done(now)) {
                            if (completed != clock) {
                                completed = clock
                                notifyTimer()
                            }
                            repaint(now)
                            break
                        }
                        if (!clock.running) break
                        repaint(now)
                        delay(120)
                    }
                }
            }
        }
        if (powerManager.isInteractive) checkAfterWake() else screenSleeping()
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyVisibility()
    }

    private fun screenSleeping() {
        wakeRetryUntil = 0L
        handler.removeCallbacks(wakeRetry)
        PetAlertFeed.clear()
        SelectedAlertReport.clearCategory()
        PetReplyCoordinator.clear()
        overlay.suspendForLock()
    }

    private fun checkAfterWake() {
        handler.removeCallbacks(wakeRetry)
        wakeRetryUntil = SystemClock.uptimeMillis() + WAKE_RETRY_WINDOW_MS
        reconcileWake()
    }

    private fun reconcileWake() {
        val state = applyVisibility()
        if (retryWake(SystemClock.uptimeMillis(), wakeRetryUntil, state)) {
            // Display wake can arrive before keyguard has finished dismissing. Stop polling
            // when visible, after the short deadline, or as soon as the screen sleeps again.
            handler.postDelayed(wakeRetry, 300L)
        }
    }

    private fun applyVisibility(): OverlayVisibility {
        val display = displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        val permission = Settings.canDrawOverlays(this)
        val state = overlayVisibility(PetRunPreference.wasStarted(this), permission,
            powerManager.isInteractive, display == null || display.state == Display.STATE_ON,
            keyguard.isKeyguardLocked)
        when (state) {
            OverlayVisibility.SHOW -> overlay.show()
            OverlayVisibility.HIDE -> overlay.suspendForLock()
            OverlayVisibility.STOP -> {
                if (!permission) PetRunPreference.setStarted(this, false)
                overlay.suspendForLock()
                stopSelf()
            }
        }
        return state
    }

    private fun repaint(now: Long = SystemClock.elapsedRealtime()) {
        overlay.render(IslandSnapshot(IslandStore.clock.value, now, charging, battery))
    }

    private fun openIntent(): PendingIntent = PendingIntent.getActivity(this, 0,
        Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    private fun notifyTimer() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val notification = NotificationCompat.Builder(this, "island_timer")
            .setSmallIcon(R.drawable.ic_status).setContentTitle("X-ISLAND timer finished")
            .setContentText("Your countdown reached zero.").setAutoCancel(true)
            .setCategory(Notification.CATEGORY_ALARM).setContentIntent(openIntent()).build()
        getSystemService(NotificationManager::class.java).notify(101, notification)
    }

    private fun openApp(requestTorch: Boolean = false) {
        launch(Intent(this, MainActivity::class.java).apply {
            putExtra("requestTorch", requestTorch)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        })
    }

    private fun launch(intent: Intent) {
        try { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (_: RuntimeException) { show("This control isn’t available on this phone.") }
    }

    private fun runControl(action: TileAction) {
        when (action) {
            TileAction.INTERNET -> launch(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY))
            TileAction.BLUETOOTH -> launch(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            TileAction.DISPLAY -> launch(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            TileAction.VOLUME -> launch(Intent(Settings.Panel.ACTION_VOLUME))
            TileAction.FLASHLIGHT -> toggleTorch()
            TileAction.TIMER -> IslandStore.startTimer(60)
            TileAction.STOPWATCH -> IslandStore.startStopwatch()
            TileAction.SETTINGS -> openApp()
        }
    }

    private fun toggleTorch() {
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            openApp(requestTorch = true)
            return
        }
        try {
            val id = torchId ?: cameraManager.cameraIdList.firstOrNull {
                cameraManager.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }?.also { torchId = it }
            if (id == null) {
                show("No flashlight detected.")
                return
            }
            if (!torchWatching) {
                cameraManager.registerTorchCallback(torchCallback, handler)
                torchWatching = true
            }
            val target = !torchOn
            cameraManager.setTorchMode(id, target)
            torchOn = target
            show(if (target) "Flashlight requested on." else "Flashlight requested off.")
        } catch (_: Exception) {
            show("The flashlight is unavailable right now.")
        }
    }

    private fun show(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    private fun overlayFailed() {
        show("Android didn’t allow the pet window.")
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        PetAlertFeed.clear()
        SelectedAlertReport.clearCategory()
        PetReplyCoordinator.clear()
        PetAlertFeed.resetDismissal()
        handler.removeCallbacks(wakeRetry)
        if (displayRegistered) displayManager.unregisterDisplayListener(displayListener)
        if (receiverRegistered) unregisterReceiver(eventReceiver)
        if (torchWatching) cameraManager.unregisterTorchCallback(torchCallback)
        if (torchOn) torchId?.let { runCatching { cameraManager.setTorchMode(it, false) } }
        if (::overlay.isInitialized) overlay.hide()
        IslandStore.setOverlay(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }
}
