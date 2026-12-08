package com.xisland.app.core

import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class IslandTheme(val label: String, val surface: Long, val accent: Long, val ink: Long, val outline: Long) {
    AMOLED("AMOLED", 0xFF050505, 0xFFB9FA7A, 0xFFF8F9FA, 0xFF30333A),
    NOTHING("Nothing OS", 0xFF17181C, 0xFFFF575D, 0xFFF7F4F2, 0xFF404147),
    GLASS("Glassmorphism", 0xFF202B3A, 0xFFAAD9FF, 0xFFF0F8FF, 0xFF61778D),
    PAPER("Paper Comic", 0xFFFFEBCB, 0xFFA44236, 0xFF392B28, 0xFF704D3E),
    LIQUID("Liquid Glass Hybrid", 0xFF1C2532, 0xFFFACDE5, 0xFFF8F0FF, 0xFF7C6B88)
}
enum class IslandShape(val label: String) {
    CAPSULE("Classic Pill"), SOFT("Floating Dock"), RING("Minimal Ring"),
    DROP("Liquid Capsule"), DOUBLE("Dual Bubble"), DOTS("Comic Bubble")
}
data class IslandConfig(
    val theme: IslandTheme = IslandTheme.AMOLED,
    val accentTheme: IslandTheme? = null,
    val shape: IslandShape = IslandShape.CAPSULE,
    val widthDp: Int = 118,
    val heightDp: Int = 32,
    val xDp: Int = 0,
    val yDp: Int = 0
) { val accent: Long get() = (accentTheme ?: theme).accent }

data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int)

internal data class CompactSize(val widthPx: Int, val heightPx: Int)

internal fun compactSizeFor(config: IslandConfig, density: Float, cutout: Bounds?, hasActivity: Boolean): CompactSize {
    fun dp(value: Int) = (value * density).roundToInt()
    // Android may report a cutout that includes a tall safe region, not just the lens.
    // It can anchor the island and reserve horizontal room, but must not override its height.
    val height = dp(config.heightDp).coerceAtLeast(1)
    val cutoutWidth = cutout?.let { (it.right - it.left).coerceAtLeast(0) }
    val width = if (config.shape == IslandShape.RING && !hasActivity) {
        max(height, (cutoutWidth ?: dp(19)) + dp(8))
    } else {
        max(dp(config.widthDp), (cutoutWidth ?: 0) + dp(16))
    }
    return CompactSize(width, height)
}

data class Anchor(val center: Int, val top: Int)
fun anchorFor(screenWidth: Int, islandWidth: Int, height: Int, fallbackCenterY: Int,
              cutout: Bounds?, dx: Int, dy: Int): Anchor {
    val half = islandWidth / 2
    val rightHalf = islandWidth - half
    val center = cutout?.let { (it.left + it.right) / 2 } ?: screenWidth / 2
    val y = cutout?.let { (it.top + it.bottom) / 2 } ?: fallbackCenterY
    return Anchor((center + dx).coerceIn(half, max(half, screenWidth - rightHalf)),
        max(0, y - height / 2 + dy))
}

enum class ClockKind { TIMER, STOPWATCH }
data class IslandClock(
    val kind: ClockKind,
    val bankMs: Long,
    val beganMs: Long? = null
) {
    val running: Boolean get() = beganMs != null
    fun milliseconds(now: Long): Long {
        val since = max(0L, now - (beganMs ?: now))
        return if (kind == ClockKind.TIMER) max(0L, bankMs - since) else bankMs + since
    }
    fun done(now: Long) = kind == ClockKind.TIMER && milliseconds(now) == 0L
    fun toggle(now: Long) = if (running) copy(bankMs = milliseconds(now), beganMs = null)
        else if (done(now)) this else copy(beganMs = now)
    companion object {
        fun timer(seconds: Int, now: Long): IslandClock =
            IslandClock(ClockKind.TIMER, min(21599, max(1, seconds)) * 1000L, now)
        fun stopwatch(now: Long) = IslandClock(ClockKind.STOPWATCH, 0, now)
    }
}
fun clockLabel(kind: ClockKind, ms: Long): String {
    val seconds = (ms + if (kind == ClockKind.TIMER) 999 else 0) / 1000
    return if (seconds >= 3600) String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60)
    else String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
}
