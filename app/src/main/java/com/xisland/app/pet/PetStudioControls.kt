package com.xisland.app.pet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import java.util.Locale
import kotlin.math.roundToInt

internal fun parseOutline(value: String): Int? {
    val hex = value.trim().removePrefix("#")
    if (!hex.matches(Regex("[0-9A-Fa-f]{6}"))) return null
    return (0xFF000000L or (hex.toLongOrNull(16) ?: return null)).toInt()
}

@Composable
internal fun CharacterControls(a: PetAppearance, update: (PetAppearance) -> Unit) {
    val sizeRange = 50f..92f
    var hex by remember(a.outline) {
        mutableStateOf(a.outline?.let { String.format(Locale.ROOT, "#%06X", it and 0xFFFFFF) } ?: "#493B37")
    }
    Text("Character", style = MaterialTheme.typography.titleLarge)
    Selector("Character preset", a.mochiMaterial.label, MochiMaterial.entries.map { it.label }) {
        update(a.withMochiMaterial(MochiMaterial.entries[it]))
    }
    if (a.mochiMaterial != MochiMaterial.THEME) {
        Text("Only the character changes. This preset draws its own finish; your existing lighting choices are saved.")
    }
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
    Selector("Body", if (a.mochiMaterial == MochiMaterial.THEME) a.body.displayName else a.mochiMaterial.label, names) {
        update(a.copy(body = PetTheme.entries[it], mochiMaterial = MochiMaterial.THEME))
    }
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
}

@Composable
internal fun PetBehaviorControls(a: PetAppearance, update: (PetAppearance) -> Unit) {
    StudioCard("Startup and gestures") {
        Toggle("Restore after phone restart", a.restoreAfterRestart) { update(a.copy(restoreAfterRestart = it)) }
        Text("The pet only returns after unlock, and only if you left it running.")
        Selector("Double-tap shortcut", a.shortcut.label, PetShortcut.entries.map { it.label }) {
            update(a.copy(shortcut = PetShortcut.entries[it]))
        }
        Text("Hold to open controls. Triple tap to move, then tap outside to save.")
    }
    StudioCard("Panels and motion") {
        Toggle("Quick Panel labels", a.quickTileLabels) { update(a.copy(quickTileLabels = it)) }
        Toggle("Clear Liquid Glass mini panel", a.quickClearGlass) { update(a.copy(quickClearGlass = it)) }
        Text("Clear glass uses grouped icons without blur or dimming. Turn it off to reuse your Panel and Tiles themes.")
        Toggle("Blur behind expanded panel", a.blurBehind) { update(a.copy(blurBehind = it)) }
        Text("Other expanded panels dim if Android disables cross-app blur. Status icons are unaffected.")
        Toggle("Reduce motion", a.reduceMotion) { update(a.copy(reduceMotion = it)) }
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
internal fun Toggle(title: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = change, modifier = Modifier.semantics { contentDescription = title })
    }
}


@Composable
internal fun LightingControls(light: PetLight, update: (PetLight) -> Unit) {
    var coloursOpen by rememberSaveable { mutableStateOf(false) }
    var effectsOpen by rememberSaveable { mutableStateOf(false) }
    Selector("Lighting style", light.style.label, LightingStyle.entries.map { it.label }) {
        update(light.copy(style = LightingStyle.entries[it]))
    }
    PercentSetting("Light intensity", light.intensity, 0..100) { update(light.copy(intensity = it)) }
    Text("Light direction: ${light.direction}°")
    Slider(light.direction.toFloat(), { update(light.copy(direction = it.roundToInt())) },
        modifier = Modifier.semantics { contentDescription = "Light direction in degrees" }, valueRange = 0f..359f)
    PercentSetting("Light softness", light.softness, 0..100) { update(light.copy(softness = it)) }
    PercentSetting("Rear glow", light.rearGlow, 0..100) { update(light.copy(rearGlow = it)) }
    Text("Set rear glow to 0% to turn it off. Fill colour is used by styles with a second light.")
    OutlinedButton(onClick = { coloursOpen = !coloursOpen }, modifier = Modifier.fillMaxWidth()) {
        Text(if (coloursOpen) "Hide light colours" else "Edit light colours")
    }
    if (coloursOpen) {
        LightColourField("Key light", light.keyColour) { update(light.copy(keyColour = it)) }
        LightColourField("Fill light", light.fillColour) { update(light.copy(fillColour = it)) }
        LightColourField("Rear glow", light.glowColour) { update(light.copy(glowColour = it)) }
    }
    OutlinedButton(onClick = { effectsOpen = !effectsOpen }, modifier = Modifier.fillMaxWidth()) {
        Text(if (effectsOpen) "Hide animated effects" else "Animated effects · ${light.effects.size} on")
    }
    if (effectsOpen) {
        for (effect in LightingEffect.entries) {
            Toggle(effect.label, effect in light.effects) { enabled ->
                val effects = if (enabled) light.effects + effect else light.effects - effect
                update(light.copy(effects = effects))
            }
        }
        Text("Glow effects use the rear-glow strength. The charging rim appears only during real charging.")
        Text("Reduced motion and Battery Saver pause the effects; the charging rim stays still.")
    }
    TextButton(onClick = { update(PetLight()) }) { Text("Reset lighting") }
}

@Composable
private fun LightColourField(name: String, colour: Int, apply: (Int) -> Unit) {
    var draft by rememberSaveable(colour) {
        mutableStateOf(String.format(Locale.ROOT, "#%06X", colour and 0xFFFFFF))
    }
    val parsed = parseOutline(draft)
    OutlinedTextField(draft, { draft = it.take(7) }, modifier = Modifier.fillMaxWidth(),
        label = { Text("$name (#RRGGBB)") }, singleLine = true, isError = parsed == null)
    TextButton(enabled = parsed != null && parsed != colour, onClick = { parsed?.let(apply) }) {
        Text("Apply ${name.lowercase(Locale.ROOT)} colour")
    }
}
