package com.xisland.app.ui

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xisland.app.core.*
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val canvas = Color(0xFF0C0E13)
private val panel = Color(0xFF161921)
private val grid = Color(0xFF2C313E)
private val fog = Color(0xFFB0B5C4)

@Composable
fun IslandDashboard(overlayAllowed: Boolean, setOverlay: (Boolean) -> Unit, update: (IslandConfig) -> Unit) {
    val config by IslandStore.config.collectAsStateWithLifecycle()
    val activated by IslandStore.overlay.collectAsStateWithLifecycle()
    val position by IslandStore.location.collectAsStateWithLifecycle()
    val clock by IslandStore.clock.collectAsStateWithLifecycle()
    val accent = Color(config.accent)
    val uiAccent = if (config.accentTheme == IslandTheme.PAPER || (config.accentTheme == null && config.theme == IslandTheme.PAPER))
        Color(0xFFFFAB96) else accent
    var timerMinutes by remember { mutableFloatStateOf(5f) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(clock) {
        while (true) {
            now = SystemClock.elapsedRealtime()
            val c = clock
            if (c == null || !c.running || c.done(now)) break
            delay(150)
        }
    }
    MaterialTheme(colorScheme = darkColorScheme(background = canvas, surface = panel, primary = uiAccent, onBackground = Color.White,
        onSurface = Color.White, onSurfaceVariant = fog, onPrimary = Color(0xFF101216))) {
        Surface(Modifier.fillMaxSize(), color = canvas) {
            Column(
                Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("FIELD BUILD  /  02", color = uiAccent, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    Text("0.1.0 ALPHA", color = fog, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                }
                Text("X-ISLAND", fontSize = 42.sp, fontWeight = FontWeight.Black, letterSpacing = (-1.4).sp)
                Text("An island for your Nothing Phone (2).", color = fog, fontSize = 15.sp)
                IslandPreview(config)
                CardPanel("Live overlay", "SYSTEM ACCESS") {
                    Text(
                        when {
                            activated -> "Live · $position. Tap to open; long-press for controls."
                            overlayAllowed -> "Permission granted. Start the island to check alignment."
                            else -> "Allow “Display over other apps” for X-ISLAND, then return here."
                        }, color = fog, fontSize = 14.sp
                    )
                    Button(onClick = { setOverlay(!activated) }) {
                        Text(when { activated -> "Stop island"; overlayAllowed -> "Start island"; else -> "Open overlay settings" })
                    }
                }
                CardPanel("Theme & shape", "APPEARANCE") {
                    Text("Surface", color = fog, fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IslandTheme.entries.forEach { item ->
                            FilterChip(config.theme == item, onClick = { update(config.copy(theme = item)) }, label = { Text(item.label) })
                        }
                    }
                    Text("Hybrid accent", color = fog, fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(config.accentTheme == null, onClick = { update(config.copy(accentTheme = null)) }, label = { Text("Match surface") })
                        IslandTheme.entries.forEach { item ->
                            FilterChip(config.accentTheme == item, onClick = { update(config.copy(accentTheme = item)) }, label = { Text(item.label) })
                        }
                    }
                    Text("Shape", color = fog, fontSize = 13.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IslandShape.entries.forEach { item ->
                            FilterChip(config.shape == item, onClick = { update(config.copy(shape = item)) }, label = { Text(item.label) })
                        }
                    }
                }
                CardPanel("Camera fit", "CALIBRATION") {
                    SettingSlider("Width", config.widthDp, 80f..182f) { update(config.copy(widthDp = it)) }
                    SettingSlider("Pill height", config.heightDp, 24f..48f) { update(config.copy(heightDp = it)) }
                    Text("Pill height changes the compact island. Expanded panels keep space for their controls.", color = fog, fontSize = 12.sp)
                    SettingSlider("Horizontal offset", config.xDp, -80f..80f) { update(config.copy(xDp = it)) }
                    SettingSlider("Vertical offset", config.yDp, -20f..80f) { update(config.copy(yDp = it)) }
                    TextButton(onClick = { update(config.copy(widthDp = 118, heightDp = 32, xDp = 0, yDp = 0)) }) { Text("Reset camera fit") }
                }
                CardPanel("Timer & stopwatch", "QUICK TOOLS") {
                    clock?.let { c ->
                        Text(clockLabel(c.kind, c.milliseconds(now)), fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold, fontSize = 35.sp, color = uiAccent)
                        Text(if (c.done(now)) "Time’s up" else if (c.running) "Running" else "Paused", color = fog)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!c.done(now)) OutlinedButton(onClick = IslandStore::toggleClock) { Text(if (c.running) "Pause" else "Resume") }
                            OutlinedButton(onClick = IslandStore::clearClock) { Text("Clear") }
                        }
                    }
                    Text("Countdown duration: ${timerMinutes.roundToInt()} min", color = fog)
                    Slider(value = timerMinutes, onValueChange = { timerMinutes = it }, valueRange = 1f..60f)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { IslandStore.startTimer(timerMinutes.roundToInt() * 60) }) { Text("Start timer") }
                        OutlinedButton(onClick = IslandStore::startStopwatch) { Text("Stopwatch") }
                    }
                    Text("For background countdown alerts, keep the overlay on and allow notifications.", color = fog, fontSize = 12.sp)
                }
                Text("NO ROOT   /   NO ADS   /   ON DEVICE", color = fog.copy(alpha = .8f), fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp, modifier = Modifier.padding(bottom = 10.dp))
            }
        }
    }
}

@Composable
private fun CardPanel(title: String, kicker: String, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(Modifier.fillMaxWidth().background(panel, shape).border(1.dp, grid, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(kicker, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary, letterSpacing = 1.sp)
        Text(title, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun SettingSlider(label: String, value: Int, range: ClosedFloatingPointRange<Float>, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = fog)
        Text("$value dp", fontSize = 12.sp, fontFamily = FontFamily.Monospace)
    }
    Slider(value.toFloat(), { onChange(it.roundToInt()) }, valueRange = range)
}

@Composable
private fun IslandPreview(config: IslandConfig) {
    val accent = Color(config.accent)
    Box(Modifier.fillMaxWidth().height(128.dp)
        .background(Brush.linearGradient(listOf(Color(0xFF171E29), Color(0xFF262137))), RoundedCornerShape(22.dp))
        .border(1.dp, grid, RoundedCornerShape(22.dp))) {
        Canvas(Modifier.fillMaxSize()) {
            val gx = 21.dp.toPx()
            for (i in 1..(size.width / gx).toInt()) for (j in 1..(size.height / gx).toInt()) {
                drawCircle(Color.White.copy(alpha = .11f), 1.dp.toPx(), Offset(i * gx, j * gx))
            }
            val width = config.widthDp.dp.toPx() * if (config.shape == IslandShape.RING) .44f else 1f
            val height = config.heightDp.dp.toPx()
            val left = size.width / 2 - width / 2 + config.xDp.dp.toPx() * .45f
            val top = (32.dp.toPx() + config.yDp.dp.toPx() * .24f)
            val radius = if (config.shape == IslandShape.SOFT) 8.dp.toPx() else height / 2
            val corner = CornerRadius(radius)
            val body = Color(config.theme.surface)
            if (config.shape == IslandShape.DOUBLE) {
                val side = height.coerceAtMost(width * .35f)
                drawRoundRect(body, Offset(left, top), Size(width - side - 4.dp.toPx(), height), corner)
                drawRoundRect(body, Offset(left + width - side, top), Size(side, height), corner)
            } else {
                drawRoundRect(body, Offset(left, top), Size(width, height), corner)
                drawRoundRect(Color(config.theme.outline), Offset(left, top), Size(width, height), corner, style = Stroke(1.dp.toPx()))
            }
            drawCircle(Color(0xFF000000), height * .23f, Offset(left + width / 2, top + height / 2))
            if (config.shape != IslandShape.RING) {
                drawCircle(accent, 2.5.dp.toPx(), Offset(left + width - height * .46f, top + height / 2))
            }
        }
        Text("DESIGN PREVIEW", Modifier.align(Alignment.BottomStart).padding(13.dp), color = fog,
            fontFamily = FontFamily.Monospace, fontSize = 10.sp)
    }
}
