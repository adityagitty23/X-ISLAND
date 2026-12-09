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
        mutable.value = PetAppearance(
            body = get<PetTheme>(p.getString("body", null)) ?: PetTheme.PAPER,
            eyes = get<PetTheme>(p.getString("eyes", null)),
            panel = get<PetTheme>(p.getString("panel", null)) ?: PetTheme.PAPER,
            tiles = get<PetTheme>(p.getString("tiles", null)),
            shape = get<PetShape>(p.getString("shape", null)) ?: PetShape.JELLY_BLOB,
            expression = get<PetEye>(p.getString("expression", null)) ?: PetEye.BLINK,
            motion = get<PetMotion>(p.getString("motion", null)) ?: PetMotion.BREATHE,
            sizeDp = p.getInt("size", 74).coerceIn(50, 92),
            outline = if (p.contains("outline")) p.getInt("outline", 0) else null,
            backShadow = p.getBoolean("backShadow", false),
            blurBehind = p.getBoolean("blur", true),
            reduceMotion = p.getBoolean("reduce", false),
            shortcut = get<PetShortcut>(p.getString("shortcut", null)) ?: PetShortcut.SETTINGS,
            restoreAfterRestart = p.getBoolean("restoreAfterRestart", false),
            autoExpressions = p.getBoolean("autoExpressions", autoEyesMigration(p.getString("expression", null))),
            quickTileLabels = p.getBoolean("quickTileLabels", true),
            bubble = get<PetTheme>(p.getString("bubble", null)),
            themeOutline = p.getBoolean("themeOutline", !p.contains("body"))
        )
        initialized = true
    }

    fun save(context: Context, value: PetAppearance) {
        mutable.value = value
        val editor = prefs(context).edit()
            .putString("body", value.body.name).putString("eyes", value.eyes?.name)
            .putString("panel", value.panel.name).putString("tiles", value.tiles?.name)
            .putString("shape", value.shape.name).putString("expression", value.expression.name)
            .putString("motion", value.motion.name).putString("shortcut", value.shortcut.name)
            .putInt("size", value.sizeDp).putBoolean("backShadow", value.backShadow)
            .putBoolean("blur", value.blurBehind).putBoolean("reduce", value.reduceMotion)
            .putBoolean("restoreAfterRestart", value.restoreAfterRestart)
            .putBoolean("autoExpressions", value.autoExpressions)
            .putBoolean("quickTileLabels", value.quickTileLabels)
            .putString("bubble", value.bubble?.name).putBoolean("themeOutline", value.themeOutline)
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
