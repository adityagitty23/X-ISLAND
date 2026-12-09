package com.xisland.app.pet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xisland.app.core.IslandStore
import com.xisland.app.alerts.NotificationStudio
import java.util.Locale
import kotlin.math.roundToInt

internal fun parseOutline(value: String): Int? {
    val hex = value.trim().removePrefix("#")
    if (!hex.matches(Regex("[0-9A-Fa-f]{6}"))) return null
    return (0xFF000000L or (hex.toLongOrNull(16) ?: return null)).toInt()
}

@Composable
internal fun PetDashboard(overlayAllowed: Boolean, notificationAccess: Boolean,
    openNotificationAccess: () -> Unit, testPetPopup: () -> Unit, setOverlay: (Boolean) -> Unit, update: (PetAppearance) -> Unit) {
    val a by PetSettings.appearance.collectAsStateWithLifecycle()
    val running by IslandStore.overlay.collectAsStateWithLifecycle()
    val sizeRange = 50f..92f
    var hex by remember(a.outline) {
        mutableStateOf(a.outline?.let { String.format(Locale.ROOT, "#%06X", it and 0xFFFFFF) } ?: "#493B37")
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFF5D8BF), background = Color(0xFF171316))) {
        Scaffold { insets ->
            Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.widthIn(max = 580.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("X-ISLAND Pet", style = MaterialTheme.typography.headlineMedium)
                    Text("Pet Studio", color = MaterialTheme.colorScheme.primary)
                    AndroidView(
                        factory = { PetCanvas(it) },
                        modifier = Modifier.size(112.dp).align(Alignment.CenterHorizontally),
                        update = { it.appearance = a }
                    )
                    Button(onClick = { setOverlay(!running) }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (running) "Stop floating pet" else if (overlayAllowed) "Start floating pet" else "Allow display over other apps")
                    }
                    Toggle("Restore after phone restart", a.restoreAfterRestart) { update(a.copy(restoreAfterRestart = it)) }
                    Text("The pet only returns after unlock, and only if you left it running.")
                    Text("Hold to open controls. Triple tap to move; tap outside to save.")
                    NotificationStudio(notificationAccess, openNotificationAccess, testPetPopup)
                    Text("Charging & battery", style = MaterialTheme.typography.titleLarge)
                    Toggle("Charging energy ring", a.chargingEnergyRing) { update(a.copy(chargingEnergyRing = it)) }
                    Text("The ring fills with the reported battery percentage while charging. Hold the plugged-in pet for details.")
                    Text("Character", style = MaterialTheme.typography.titleLarge)
                    Selector("Body shape", a.shape.label, PetShape.entries.map { it.label }) { update(a.copy(shape = PetShape.entries[it])) }
                    OutlinedButton(onClick = { update(a.withMochiLook()) }) { Text("Apply Peach Mochi look") }
                    Selector("Eye style", a.eyeStyle.label, PetEyeStyle.entries.map { it.label }) {
                        update(a.copy(eyeStyle = PetEyeStyle.entries[it]))
                    }
                    PercentSetting("Eye size", a.eyeSizePercent, EyeSizeRange) { update(a.copy(eyeSizePercent = it)) }
                    PercentSetting("Eye spacing", a.eyeSpacingPercent, EyeSpacingRange) { update(a.copy(eyeSpacingPercent = it)) }
                    Toggle("Cheek blush", a.cheekBlush) { update(a.copy(cheekBlush = it)) }
                    if (a.cheekBlush) {
                        PercentSetting("Blush intensity", a.blushIntensity, BlushIntensityRange) { update(a.copy(blushIntensity = it)) }
                        PercentSetting("Cheek size", a.cheekSizePercent, CheekSizeRange) { update(a.copy(cheekSizePercent = it)) }
                    }
                    Selector("Eye expression", if (a.autoExpressions) "Auto" else a.expression.label,
                        listOf("Auto") + PetEye.entries.map { it.label }) { choice ->
                        if (choice == 0) update(a.copy(autoExpressions = true))
                        else update(a.copy(autoExpressions = false, expression = PetEye.entries[choice - 1]))
                    }
                    Text("Auto changes the pet’s idle look; activity reactions still take priority over idle.")
                    Selector("Body movement", a.motion.label, PetMotion.entries.map { it.label }) { update(a.copy(motion = PetMotion.entries[it])) }
                    Text("Floating pet size: ${a.sizeDp} dp")
                    Slider(a.sizeDp.toFloat(), { update(a.copy(sizeDp = it.roundToInt())) }, valueRange = sizeRange)
                    Text("Themes", style = MaterialTheme.typography.titleLarge)
                    val names = PetTheme.entries.map { it.displayName }
                    Selector("Whole theme", a.coordinatedTheme?.displayName ?: "Custom mix", names) {
                        update(a.withCoordinatedTheme(PetTheme.entries[it]))
                    }
                    Text("Whole theme changes all materials together. You can mix them again below.")
                    Selector("Body", a.body.displayName, names) { update(a.copy(body = PetTheme.entries[it])) }
                    Selector("Eyes", a.eyes?.displayName ?: "Match body", listOf("Match body") + names) {
                        update(a.copy(eyes = PetTheme.entries.getOrNull(it - 1)))
                    }
                    Selector("Panel", a.panel.displayName, names) { update(a.copy(panel = PetTheme.entries[it])) }
                    Selector("Tiles", a.tiles?.displayName ?: "Match panel", listOf("Match panel") + names) {
                        update(a.copy(tiles = PetTheme.entries.getOrNull(it - 1)))
                    }
                    Selector("Notification bubble", a.bubble?.displayName ?: "Match panel", listOf("Match panel") + names) {
                        update(a.copy(bubble = PetTheme.entries.getOrNull(it - 1)))
                    }
                    Toggle("Quick Panel labels", a.quickTileLabels) { update(a.copy(quickTileLabels = it)) }
                    Text("Finishing touches", style = MaterialTheme.typography.titleLarge)
                    Selector("Pet outline", if (a.outline != null) "Custom colour" else if (a.themeOutline) "Follow theme" else "Off",
                        listOf("Off", "Follow theme", "Custom colour")) { choice ->
                        update(a.copy(themeOutline = choice == 1,
                            outline = if (choice == 2) parseOutline(hex) ?: 0xFF493B37.toInt() else null))
                    }
                    if (a.outline != null) {
                        OutlinedTextField(hex, { hex = it.take(9) }, singleLine = true, label = { Text("Outline colour (#RRGGBB)") })
                        OutlinedButton(enabled = parseOutline(hex) != null, onClick = { update(a.copy(outline = parseOutline(hex))) }) {
                            Text("Apply colour")
                        }
                    }
                    Toggle("Soft back shadow", a.backShadow) { update(a.copy(backShadow = it)) }
                    Toggle("Blur behind expanded panel", a.blurBehind) { update(a.copy(blurBehind = it)) }
                    Text("Android may disable cross-app blur. X-ISLAND dims the background instead; status icons are unaffected.")
                    Toggle("Reduce motion", a.reduceMotion) { update(a.copy(reduceMotion = it)) }
                    Selector("Double-tap shortcut", a.shortcut.label, PetShortcut.entries.map { it.label }) {
                        update(a.copy(shortcut = PetShortcut.entries[it]))
                    }
                    Text("Test build · WhatsApp replies depend on the notification. Other third-party live activities are not in this build.")
                }
            }
        }
    }
}

@Composable
private fun PercentSetting(label: String, value: Int, range: IntRange, set: (Int) -> Unit) {
    Text("$label: $value%")
    Slider(value.toFloat(), { next -> set(next.roundToInt()) },
        modifier = Modifier.semantics { contentDescription = label }, valueRange = range.first.toFloat()..range.last.toFloat())
}

@Composable
private fun Selector(title: String, current: String, options: List<String>, onSelect: (Int) -> Unit) {
    var show by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { show = true }, modifier = Modifier.fillMaxWidth()) { Text("$title: $current") }
        DropdownMenu(expanded = show, onDismissRequest = { show = false }) {
            options.forEachIndexed { i, label ->
                DropdownMenuItem(text = { Text(label) }, onClick = { show = false; onSelect(i) })
            }
        }
    }
}

@Composable
private fun Toggle(title: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = change)
    }
}
