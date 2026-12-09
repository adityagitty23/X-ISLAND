package com.xisland.app.pet

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal object PetSettings {
    private val mutable = MutableStateFlow(PetAppearance())
    val appearance = mutable.asStateFlow()
    private var initialized = false
    private fun prefs(context: Context) = context.getSharedPreferences("pet_settings", Context.MODE_PRIVATE)
    private inline fun <reified T : Enum<T>> get(name: String?) = enumValues<T>().find { it.name == name }

    fun load(context: Context) {
        if (initialized) return
        val p = prefs(context)
        val legacy = p.contains("body") || p.contains("shape")
        val starter = initialPetAppearance(legacy)
        val body = get<PetTheme>(p.getString("body", null)) ?: starter.body
        val eyes = get<PetTheme>(p.getString("eyes", null))
        val previousBlush = !legacy || themeUsedBlush(eyes ?: body)
        mutable.value = PetAppearance(
            body = body,
            eyes = eyes,
            panel = get<PetTheme>(p.getString("panel", null)) ?: starter.panel,
            tiles = get<PetTheme>(p.getString("tiles", null)),
            shape = get<PetShape>(p.getString("shape", null)) ?: starter.shape,
            expression = get<PetEye>(p.getString("expression", null)) ?: PetEye.BLINK,
            motion = get<PetMotion>(p.getString("motion", null)) ?: PetMotion.BREATHE,
            mochiMaterial = get<MochiMaterial>(p.getString("mochiMaterial", null)) ?: MochiMaterial.THEME,
            sizeDp = p.getInt("size", 74).coerceIn(50, 92),
            outline = if (p.contains("outline")) p.getInt("outline", 0) else null,
            backShadow = p.getBoolean("backShadow", false),
            blurBehind = p.getBoolean("blur", true),
            reduceMotion = p.getBoolean("reduce", false),
            shortcut = get<PetShortcut>(p.getString("shortcut", null)) ?: PetShortcut.SETTINGS,
            restoreAfterRestart = p.getBoolean("restoreAfterRestart", false),
            autoExpressions = p.getBoolean("autoExpressions", autoEyesMigration(p.getString("expression", null))),
            quickTileLabels = p.getBoolean("quickTileLabels", true),
            quickClearGlass = p.getBoolean("quickClearGlass", true),
            bubble = get<PetTheme>(p.getString("bubble", null)),
            themeOutline = p.getBoolean("themeOutline", !p.contains("body")),
            eyeStyle = get<PetEyeStyle>(p.getString("eyeStyle", null)) ?: starter.eyeStyle,
            eyeSizePercent = p.getInt("eyeSize", starter.eyeSizePercent).coerceIn(EyeSizeRange),
            eyeSpacingPercent = p.getInt("eyeSpacing", starter.eyeSpacingPercent).coerceIn(EyeSpacingRange),
            cheekBlush = p.getBoolean("cheekBlush", previousBlush),
            cheekSizePercent = p.getInt("cheekSize", starter.cheekSizePercent).coerceIn(CheekSizeRange),
            blushIntensity = p.getInt("blushIntensity", starter.blushIntensity).coerceIn(BlushIntensityRange),
            chargingEnergyRing = p.getBoolean("chargingEnergyRing", starter.chargingEnergyRing),
            lighting = PetLight().let { light ->
                light.copy(
                    style = get<LightingStyle>(p.getString("lightStyle", null)) ?: light.style,
                    intensity = p.getInt("lightIntensity", light.intensity).coerceIn(0, 100),
                    direction = p.getInt("lightDirection", light.direction).coerceIn(0, 359),
                    softness = p.getInt("lightSoftness", light.softness).coerceIn(0, 100),
                    rearGlow = p.getInt("lightRearGlow", light.rearGlow).coerceIn(0, 100),
                    keyColour = p.getInt("lightKeyColour", light.keyColour),
                    fillColour = p.getInt("lightFillColour", light.fillColour),
                    glowColour = p.getInt("lightGlowColour", light.glowColour),
                    effects = p.getStringSet("lightEffects", emptySet()).orEmpty().mapNotNull { name ->
                        get<LightingEffect>(name)
                    }.toSet()
                )
            }
        )
        initialized = true
    }

    fun save(context: Context, value: PetAppearance) {
        mutable.value = value
        val editor = prefs(context).edit()
            .putString("body", value.body.name).putString("eyes", value.eyes?.name)
            .putString("panel", value.panel.name).putString("tiles", value.tiles?.name)
            .putString("mochiMaterial", value.mochiMaterial.name)
            .putString("shape", value.shape.name).putString("expression", value.expression.name)
            .putString("motion", value.motion.name).putString("shortcut", value.shortcut.name)
            .putInt("size", value.sizeDp).putBoolean("backShadow", value.backShadow)
            .putBoolean("blur", value.blurBehind).putBoolean("reduce", value.reduceMotion)
            .putBoolean("restoreAfterRestart", value.restoreAfterRestart)
            .putBoolean("autoExpressions", value.autoExpressions)
            .putBoolean("quickTileLabels", value.quickTileLabels)
            .putBoolean("quickClearGlass", value.quickClearGlass)
            .putString("bubble", value.bubble?.name).putBoolean("themeOutline", value.themeOutline)
            .putString("eyeStyle", value.eyeStyle.name).putInt("eyeSize", value.eyeSizePercent)
            .putInt("eyeSpacing", value.eyeSpacingPercent).putBoolean("cheekBlush", value.cheekBlush)
            .putInt("cheekSize", value.cheekSizePercent).putInt("blushIntensity", value.blushIntensity)
            .putBoolean("chargingEnergyRing", value.chargingEnergyRing)
            .putString("lightStyle", value.lighting.style.name)
            .putInt("lightIntensity", value.lighting.intensity).putInt("lightDirection", value.lighting.direction)
            .putInt("lightSoftness", value.lighting.softness).putInt("lightRearGlow", value.lighting.rearGlow)
            .putInt("lightKeyColour", value.lighting.keyColour).putInt("lightFillColour", value.lighting.fillColour)
            .putInt("lightGlowColour", value.lighting.glowColour)
            .putStringSet("lightEffects", value.lighting.effects.map { it.name }.toSet())
        if (value.outline == null) editor.remove("outline") else editor.putInt("outline", value.outline)
        editor.apply()
    }

    fun anchor(context: Context, wide: Boolean): PetAnchor {
        val p = prefs(context)
        return PetAnchor(p.getFloat("x_$wide", .5f), p.getFloat("y_$wide", 0f))
    }
    fun saveAnchor(context: Context, wide: Boolean, value: PetAnchor) {
        prefs(context).edit().putFloat("x_$wide", value.x).putFloat("y_$wide", value.y).apply()
    }
}
