package com.xisland.app.pet

import com.xisland.app.overlay.TileAction

internal enum class QuickGlyph { WIFI, BLUETOOTH, TORCH, SUN, SPEAKER, TIMER, STOPWATCH, PET_FACE, ACTIVITY }

internal data class QuickTileSpec(val action: TileAction, val glyph: QuickGlyph, val caption: String, val spoken: String)

internal val quickTiles = listOf(
    QuickTileSpec(TileAction.INTERNET, QuickGlyph.WIFI, "Internet", "Open Android Internet controls"),
    QuickTileSpec(TileAction.BLUETOOTH, QuickGlyph.BLUETOOTH, "Bluetooth", "Open Android Bluetooth settings"),
    QuickTileSpec(TileAction.FLASHLIGHT, QuickGlyph.TORCH, "Torch", "Toggle flashlight"),
    QuickTileSpec(TileAction.DISPLAY, QuickGlyph.SUN, "Display", "Open Android Display settings"),
    QuickTileSpec(TileAction.VOLUME, QuickGlyph.SPEAKER, "Volume", "Open Android Volume controls"),
    QuickTileSpec(TileAction.TIMER, QuickGlyph.TIMER, "Timer", "Start a one-minute timer"),
    QuickTileSpec(TileAction.STOPWATCH, QuickGlyph.STOPWATCH, "Stopwatch", "Start stopwatch"),
    QuickTileSpec(TileAction.SETTINGS, QuickGlyph.PET_FACE, "Studio", "Open X-ISLAND Pet Studio")
)

internal fun quickTileColumns(widthDp: Float, fontScale: Float, showLabels: Boolean): Int {
    val required = if (showLabels) 61f * fontScale.coerceIn(1f, 2f) else 49f
    return (widthDp / required).toInt().coerceIn(1, 4)
}
