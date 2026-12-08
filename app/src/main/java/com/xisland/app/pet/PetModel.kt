package com.xisland.app.pet

import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

internal enum class PetTheme(val label: String, val body: Long, val ink: Long, val panel: Long, val tile: Long, val accent: Long, val glass: Float = 0f) {
    AMOLED("AMOLED", 0xFF212127, 0xFFF8F8F8, 0xFF09090A, 0xFF26262A, 0xFFC8F294),
    NOTHING("Nothing OS", 0xFFEDEDEB, 0xFF201F22, 0xFF222222, 0xFF3B3B3F, 0xFFFF625F),
    GLASS("Glassmorphism", 0xE8CBDAED, 0xFF233147, 0xED25394F, 0xFF3D5774, 0xFFB4DFFF, .28f),
    PAPER("Paper Comic", 0xFFF5D8BF, 0xFF493B37, 0xFFFFEDDA, 0xFFF1D3B6, 0xFF9A4C4F),
    LIQUID("Liquid Glass", 0xD7DCF4FF, 0xFF233147, 0xE5263654, 0xFF3A5271, 0xFFD0F0FF, .78f),
    HYBRID("Hybrid Glass", 0xE5E5C9ED, 0xFF422D59, 0xF3EEE1F7, 0xFFE0CCE8, 0xFF613577, .48f),
    MONO("Minimal Mono", 0xFFF1F1F1, 0xFF303030, 0xFFE6E6E6, 0xFFCCCCCC, 0xFF4F4F4F),
    PASTEL("Pastel Jelly", 0xFFC9E9DA, 0xFF415853, 0xFFF0E1FA, 0xFFDFD0F0, 0xFF5E458C),
    ANIME("Anime", 0xFFF5C6DF, 0xFF622750, 0xFFFBE1ED, 0xFFF3C7DC, 0xFF93285E);

    val panelInk: Long get() = when (this) {
        AMOLED, NOTHING, GLASS, LIQUID -> 0xFFFFFFFF
        else -> ink
    }
}

internal enum class PetEye(val label: String) {
    BLINK("Natural blink"), CURIOUS("Curious look"), HAPPY("Happy eyes"), SLEEPY("Sleepy eyes"),
    SURPRISE("Surprised"), WINK("Playful wink"), HEART("Heart eyes"), STAR("Star eyes"),
    ANNOYED("Annoyed"), CONFUSED("Confused"), DIZZY("Dizzy eyes"), SCAN("Digital scan"),
    SAD("Sad eyes"), MUSIC("Music eyes"), ENERGY("Energy eyes")
}

internal enum class PetMotion(val label: String) {
    BREATHE("Gentle breathing"), BOUNCE("Happy bounce"), STRETCH("Elastic stretch"),
    SQUASH("Soft squash"), SHAKE("Alert shake"), DANCE("Music dance"),
    ENERGY("Energy pulse"), SLEEP("Sleeping motion")
}
internal enum class PetShortcut(val label: String) {
    SETTINGS("Open Pet Studio"), TIMER("Start 1-minute timer"), TORCH("Toggle flashlight"), NONE("None")
}

internal data class PetAppearance(
    val body: PetTheme = PetTheme.PAPER,
    val eyes: PetTheme? = null,
    val panel: PetTheme = PetTheme.PAPER,
    val tiles: PetTheme? = null,
    val shape: PetShape = PetShape.JELLY_BLOB,
    val expression: PetEye = PetEye.BLINK,
    val motion: PetMotion = PetMotion.BREATHE,
    val sizeDp: Int = 74,
    val outline: Int? = null,
    val backShadow: Boolean = false,
    val blurBehind: Boolean = true,
    val reduceMotion: Boolean = false,
    val shortcut: PetShortcut = PetShortcut.SETTINGS,
    val restoreAfterRestart: Boolean = false,
    val autoExpressions: Boolean = true,
    val quickTileLabels: Boolean = true
)
internal data class PetAnchor(val x: Float, val y: Float) {
    companion object { val Default = PetAnchor(.5f, 0f) }
}
internal data class PetPoint(val x: Int, val y: Int)
internal data class PetArea(val minX: Int, val minY: Int, val maxX: Int, val maxY: Int) {
    fun clamp(x: Int, y: Int) = PetPoint(x.coerceIn(minX, maxX), y.coerceIn(minY, maxY))
    fun locate(anchor: PetAnchor) = clamp(
        minX + ((maxX - minX) * anchor.x.coerceIn(0f, 1f)).roundToInt(),
        minY + ((maxY - minY) * anchor.y.coerceIn(0f, 1f)).roundToInt()
    )
    fun anchor(point: PetPoint) = PetAnchor(
        if (maxX == minX) .5f else ((point.x - minX).toFloat() / (maxX - minX)).coerceIn(0f, 1f),
        if (maxY == minY) 0f else ((point.y - minY).toFloat() / (maxY - minY)).coerceIn(0f, 1f)
    )
}

internal enum class PetGesture { SINGLE, DOUBLE, TRIPLE, HOLD, SAVE, MINIMIZE, IGNORE }
internal fun settledTaps(count: Int, editing: Boolean, expanded: Boolean): PetGesture = when {
    editing || expanded -> PetGesture.IGNORE
    count == 1 -> PetGesture.SINGLE
    count == 2 -> PetGesture.DOUBLE
    count == 3 -> PetGesture.TRIPLE
    else -> PetGesture.IGNORE
}
internal fun outsideGesture(editing: Boolean, expanded: Boolean) =
    if (editing) PetGesture.SAVE else if (expanded) PetGesture.MINIMIZE else PetGesture.IGNORE

internal data class PetTransform(val x: Float = 0f, val y: Float = 0f, val sx: Float = 1f, val sy: Float = 1f)
internal fun petTransform(motion: PetMotion, time: Float, reduced: Boolean): PetTransform {
    if (reduced) return PetTransform()
    val wave = sin(time * 2f)
    return when (motion) {
        PetMotion.BREATHE -> PetTransform(sx = 1f + .025f * wave, sy = 1f + .035f * wave)
        PetMotion.BOUNCE -> PetTransform(y = -8f * kotlin.math.abs(sin(time * 3f)), sy = 1f + .05f * wave)
        PetMotion.STRETCH -> PetTransform(sx = 1f - .07f * wave, sy = 1f + .11f * wave)
        PetMotion.SQUASH -> PetTransform(sx = 1f + .10f * kotlin.math.abs(wave), sy = 1f - .13f * kotlin.math.abs(wave))
        PetMotion.SHAKE -> PetTransform(x = 3f * sin(time * 18f))
        PetMotion.DANCE -> PetTransform(x = 5f * sin(time * 5f), y = -3f * kotlin.math.abs(sin(time * 10f)))
        PetMotion.ENERGY -> PetTransform(sx = 1f + .045f * sin(time * 5f), sy = 1f + .045f * sin(time * 5f))
        PetMotion.SLEEP -> PetTransform(y = 3f, sx = 1f + .02f * sin(time), sy = .92f + .025f * sin(time))
    }
}
internal fun springFraction(input: Float): Float {
    if (input <= 0f) return 0f
    if (input >= 1f) return 1f
    return 1f - exp(-7f * input) * (kotlin.math.cos(11f * input) + 7f / 11f * sin(11f * input))
}
