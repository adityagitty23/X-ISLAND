package com.xisland.app.pet

import android.content.Context
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.xisland.app.alerts.AlertDiagnostics
import com.xisland.app.alerts.NotificationStudio
import com.xisland.app.core.ClockKind
import com.xisland.app.core.DevicePower
import com.xisland.app.core.IslandClock
import com.xisland.app.core.IslandStore
import com.xisland.app.core.PowerPhase
import com.xisland.app.core.clockLabel
import kotlinx.coroutines.delay

internal enum class PetDestination(val label: String, val subtitle: String) {
    HOME("Home", "Your floating companion"),
    CUSTOMIZE("Customize", "Shape, expression and materials"),
    ACTIVITIES("Activities", "Live clocks and battery"),
    LIBRARY("Library", "Pet themes and favourites"),
    SETTINGS("Settings", "Permissions, alerts and behavior")
}

private val MochiUi = lightColorScheme(
    primary = Color(0xFF79423A), onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD1), onPrimaryContainer = Color(0xFF3A1812),
    secondary = Color(0xFF70534B), onSecondary = Color.White,
    secondaryContainer = Color(0xFFF8E2DA), onSecondaryContainer = Color(0xFF2B1914),
    background = Color(0xFFFFF7F2), onBackground = Color(0xFF251914),
    surface = Color(0xFFFFFCFA), onSurface = Color(0xFF251914),
    surfaceVariant = Color(0xFFF3E2DB), onSurfaceVariant = Color(0xFF54413B),
    outline = Color(0xFF806A61), outlineVariant = Color(0xFFDAC2B8),
)

@Composable
internal fun PetDashboard(
    overlayAllowed: Boolean, notificationAccess: Boolean, devicePower: DevicePower?,
    openOverlayAccess: () -> Unit, openNotificationAccess: () -> Unit, testPetPopup: () -> Unit,
    setOverlay: (Boolean) -> Unit, update: (PetAppearance) -> Unit,
) {
    val a by PetSettings.appearance.collectAsStateWithLifecycle()
    val running by IslandStore.overlay.collectAsStateWithLifecycle()
    val clock by IslandStore.clock.collectAsStateWithLifecycle()
    val connected by AlertDiagnostics.connected.collectAsStateWithLifecycle()
    var route by rememberSaveable { mutableStateOf(PetDestination.HOME.name) }
    val destination = PetDestination.entries.firstOrNull { it.name == route } ?: PetDestination.HOME
    fun navigate(to: PetDestination) { route = to.name }
    BackHandler(enabled = destination != PetDestination.HOME) { navigate(PetDestination.HOME) }
    val savedPages = rememberSaveableStateHolder()
    val context = LocalContext.current
    val library = remember(context) { context.getSharedPreferences("pet_theme_library", Context.MODE_PRIVATE) }
    var favourites by remember(library) {
        mutableStateOf(library.getStringSet("favourites", emptySet()).orEmpty().toSet())
    }
    fun toggleFavourite(theme: PetTheme) {
        favourites = if (theme.name in favourites) favourites - theme.name else favourites + theme.name
        library.edit().putStringSet("favourites", favourites.toSet()).apply()
    }

    MaterialTheme(colorScheme = MochiUi) {
        Scaffold { insets ->
            BoxWithConstraints(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
                val sideDock = maxWidth >= 608.dp
                val screen: @Composable (Modifier) -> Unit = { modifier ->
                    AnimatedContent(
                        targetState = destination, modifier = modifier,
                        transitionSpec = {
                            if (a.reduceMotion) EnterTransition.None togetherWith ExitTransition.None
                            else fadeIn(tween(300)) togetherWith fadeOut(tween(130))
                        },
                        label = "Pet Studio destination"
                    ) { page ->
                        savedPages.SaveableStateProvider(page.name) {
                            StudioPage(page) {
                                when (page) {
                                    PetDestination.HOME -> HomeModules(a, running, overlayAllowed, notificationAccess,
                                        connected, clock, devicePower, favourites.size, setOverlay, ::navigate)
                                    PetDestination.CUSTOMIZE -> {
                                        var lightingOpen by rememberSaveable { mutableStateOf(false) }
                                        StudioCard("Live preview") {
                                            PreviewPet(a, Modifier.align(Alignment.CenterHorizontally),
                                                charging = devicePower?.phase == PowerPhase.CHARGING)
                                            OutlinedButton(onClick = { lightingOpen = !lightingOpen }, modifier = Modifier.fillMaxWidth()) {
                                                Text(if (lightingOpen) "Hide lighting controls" else "Lighting · ${a.lighting.style.label}")
                                            }
                                            if (lightingOpen) LightingControls(a.lighting) { update(a.copy(lighting = it)) }
                                        }
                                        StudioCard { CharacterControls(a, update) }
                                    }
                                    PetDestination.ACTIVITIES -> ActivityModules(a, clock, devicePower, running, update)
                                    PetDestination.LIBRARY -> ThemeLibrary(a, favourites, ::toggleFavourite, update)
                                    PetDestination.SETTINGS -> {
                                        StudioCard("Permissions") {
                                            Text(if (overlayAllowed) "Display over other apps: allowed" else "Display over other apps: not granted")
                                            OutlinedButton(onClick = openOverlayAccess) { Text("Manage overlay access") }
                                        }
                                        StudioCard { NotificationStudio(notificationAccess, openNotificationAccess, testPetPopup) }
                                        PetBehaviorControls(a, update)
                                    }
                                }
                            }
                        }
                    }
                }
                if (sideDock) {
                    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        FloatingDock(destination, ::navigate, vertical = true,
                            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp))
                        screen(Modifier.weight(1f).fillMaxSize())
                    }
                } else {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                        screen(Modifier.weight(1f).fillMaxWidth())
                        FloatingDock(destination, ::navigate, vertical = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioPage(page: PetDestination, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 660.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("X-ISLAND PET", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(page.label, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
            Text(page.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            content()
        }
    }
}

@Composable
internal fun StudioCard(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp), tonalElevation = 1.dp
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (title != null) Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            content()
        }
    }
}

@Composable
private fun PreviewPet(appearance: PetAppearance, modifier: Modifier = Modifier, charging: Boolean = false) {
    Box(
        modifier.size(126.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(28.dp)),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { PetCanvas(it).apply { importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO } },
            modifier = Modifier.size(106.dp).semantics { contentDescription = "Live pet preview: ${appearance.shape.label}" },
            update = { it.appearance = appearance; it.chargingLight = charging }
        )
    }
}

@Composable
private fun HomeModules(
    a: PetAppearance, running: Boolean, overlayAllowed: Boolean, notificationAccess: Boolean,
    connected: Boolean, clock: IslandClock?, power: DevicePower?, favouriteCount: Int,
    setOverlay: (Boolean) -> Unit, navigate: (PetDestination) -> Unit
) {
    StudioCard("Live pet preview") {
        PreviewPet(a, Modifier.align(Alignment.CenterHorizontally), charging = power?.phase == PowerPhase.CHARGING)
        Text("${a.shape.label} · ${a.coordinatedTheme?.preset ?: "Custom mix"}",
            style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.CenterHorizontally))
        Button(onClick = { setOverlay(!running) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(if (running) "Stop floating pet" else if (overlayAllowed) "Start floating pet" else "Allow display over other apps")
        }
    }
    StudioCard("Pet status") {
        Text(if (running) "Overlay service running" else "Overlay service stopped")
        Text(if (overlayAllowed) "Overlay permission granted" else "Overlay permission needed to float the pet")
        Text(when {
            !notificationAccess -> "Notification access not granted"
            !connected -> "Notification access granted · listener disconnected"
            else -> "Notification listener connected"
        })
        TextButton(onClick = { navigate(PetDestination.SETTINGS) }) { Text("Open permissions and diagnostics") }
    }
    StudioCard("Active activities") {
        ClockReadout(clock)
        Text(powerSummary(power))
        TextButton(onClick = { navigate(PetDestination.ACTIVITIES) }) { Text("Open activities") }
    }
    StudioCard("Make it yours") {
        Text("Current pet theme: ${a.coordinatedTheme?.displayName ?: "Custom mix"}")
        OutlinedButton(onClick = { navigate(PetDestination.CUSTOMIZE) }) { Text("Customize the pet") }
        TextButton(onClick = { navigate(PetDestination.LIBRARY) }) { Text("Theme library · $favouriteCount saved") }
    }
}

@Composable
private fun ActivityModules(
    a: PetAppearance, clock: IslandClock?, power: DevicePower?, running: Boolean, update: (PetAppearance) -> Unit,
) {
    StudioCard("Timer and stopwatch") {
        val done = ClockReadout(clock)
        if (clock == null) {
            Button(onClick = { IslandStore.startTimer(60) }, modifier = Modifier.fillMaxWidth()) { Text("Start 1-minute timer") }
            OutlinedButton(onClick = IslandStore::startStopwatch, modifier = Modifier.fillMaxWidth()) { Text("Start stopwatch") }
        } else {
            if (!done) {
                Button(onClick = IslandStore::toggleClock, modifier = Modifier.fillMaxWidth()) {
                    Text(if (clock.running) "Pause" else "Resume")
                }
            }
            OutlinedButton(onClick = IslandStore::clearClock, modifier = Modifier.fillMaxWidth()) { Text("Clear clock") }
        }
        Text(if (running) "A timer alert needs Android notification permission."
            else "Start the floating pet for timer alerts outside this screen.")
    }
    StudioCard("Charging & battery") {
        Text(powerSummary(power))
        Toggle("Charging energy ring", a.chargingEnergyRing) { update(a.copy(chargingEnergyRing = it)) }
        Text("While charging, the ring fills to the reported percentage. Hold the plugged-in pet for details.")
    }
}

@Composable
private fun ClockReadout(clock: IslandClock?): Boolean {
    if (clock == null) {
        Text("No timer or stopwatch active")
        return false
    }
    var now by remember(clock) { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(clock, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            now = SystemClock.elapsedRealtime()
            while (clock.running && !clock.done(now)) {
                delay(200)
                now = SystemClock.elapsedRealtime()
            }
        }
    }
    val done = clock.done(now)
    val title = if (clock.kind == ClockKind.TIMER) "Timer" else "Stopwatch"
    val state = if (done) "Finished" else if (clock.running) "Running" else "Paused"
    Text("$title · $state")
    Text(clockLabel(clock.kind, clock.milliseconds(now)), style = MaterialTheme.typography.headlineMedium)
    return done
}

private fun powerSummary(power: DevicePower?): String {
    if (power == null) return "Battery information unavailable"
    val level = power.percent?.let { "$it% battery" } ?: "Battery level unavailable"
    return if (power.connected) "$level · ${power.phase.label} · ${power.source.label}" else "$level · On battery"
}

@Composable
private fun ThemeLibrary(
    appearance: PetAppearance, favourites: Set<String>,
    toggleFavourite: (PetTheme) -> Unit, update: (PetAppearance) -> Unit
) {
    val themes = PetTheme.entries.sortedByDescending { it.name in favourites }
    StudioCard("Built-in pet themes") {
        Text("Apply a coordinated finish to the floating pet. The app stays in its Peach Mochi palette.")
    }
    for (theme in themes) {
        val saved = theme.name in favourites
        val applied = theme == appearance.coordinatedTheme
        StudioCard(theme.displayName) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                for (color in listOf(theme.body, theme.panel, theme.accent)) {
                    Box(Modifier.size(20.dp).background(Color(color), CircleShape))
                }
                if (applied) Text("Applied", style = MaterialTheme.typography.labelLarge)
            }
            Button(onClick = { update(appearance.withCoordinatedTheme(theme)) }, enabled = !applied) { Text("Apply to pet") }
            TextButton(onClick = { toggleFavourite(theme) }, modifier = Modifier.heightIn(min = 48.dp)
                .semantics { role = Role.Button }) {
                Text(if (saved) "Remove from favourites" else "Save to favourites")
            }
        }
    }
}
