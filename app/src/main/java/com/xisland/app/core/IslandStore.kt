package com.xisland.app.core

import android.content.Context
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object IslandStore {
    private val _config = MutableStateFlow(IslandConfig())
    val config = _config.asStateFlow()
    private val _clock = MutableStateFlow<IslandClock?>(null)
    val clock = _clock.asStateFlow()
    private val _overlay = MutableStateFlow(false)
    val overlay = _overlay.asStateFlow()
    private val _location = MutableStateFlow("Not measured")
    val location = _location.asStateFlow()
    private var loaded = false

    fun load(context: Context) {
        if (loaded) return
        val p = context.getSharedPreferences("island_settings", Context.MODE_PRIVATE)
        val themes = IslandTheme.entries
        val shapes = IslandShape.entries
        _config.value = IslandConfig(
            themes.firstOrNull { it.name == p.getString("theme", null) } ?: IslandTheme.AMOLED,
            themes.firstOrNull { it.name == p.getString("accent", null) },
            shapes.firstOrNull { it.name == p.getString("shape", null) } ?: IslandShape.CAPSULE,
            p.getInt("width", 118).coerceIn(80, 182), p.getInt("height", 32).coerceIn(24, 48),
            p.getInt("x", 0).coerceIn(-80, 80), p.getInt("y", 0).coerceIn(-20, 80)
        )
        loaded = true
    }

    fun set(context: Context, config: IslandConfig) {
        _config.value = config
        context.getSharedPreferences("island_settings", Context.MODE_PRIVATE).edit()
            .putString("theme", config.theme.name).putString("accent", config.accentTheme?.name)
            .putString("shape", config.shape.name).putInt("width", config.widthDp)
            .putInt("height", config.heightDp).putInt("x", config.xDp).putInt("y", config.yDp).apply()
    }

    fun startTimer(seconds: Int) { _clock.value = IslandClock.timer(seconds, SystemClock.elapsedRealtime()) }
    fun startStopwatch() { _clock.value = IslandClock.stopwatch(SystemClock.elapsedRealtime()) }
    fun toggleClock() { _clock.value = _clock.value?.toggle(SystemClock.elapsedRealtime()) }
    fun clearClock() { _clock.value = null }
    fun setOverlay(visible: Boolean) { _overlay.value = visible }
    fun setLocation(location: String) { _location.value = location }
}
