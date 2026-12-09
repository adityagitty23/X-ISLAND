package com.xisland.app.pet

import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

internal enum class PetTheme(
    val label: String, val preset: String, val body: Long, val ink: Long,
    val panel: Long, val tile: Long, val accent: Long,
    val glass: Float = 0f, private val surfaceInk: Long = ink
) {
    AMOLED("AMOLED", "Pure Black", 0xFF000000, 0xFFFFFFFF, 0xFF000000, 0xFF252525, 0xFF727272),
    NOTHING("Nothing OS", "Nothing Classic", 0xFF181818, 0xFFEEEEEE, 0xFF181818, 0xFF353535, 0xFFD71920),
    GLASS("Glassmorphism", "Clear Glass", 0xDBA6C5D8, 0xFF142C3A, 0xEE263748, 0xFA344E64, 0xFFC5DFED,
        .27f, 0xFFFFFFFF),
    PAPER("Paper Comic", "Pastel Journal", 0xFFF4E7DF, 0xFF765B65, 0xFFF4E7DF, 0xFFFFF1D8, 0xFFD8C7E7),
    LIQUID("Liquid Glass", "Clear Liquid", 0xD9A6CDE5, 0xFF172B40, 0xEB263753, 0xFA374F69, 0xFFC9E3F3,
        .74f, 0xFFFFFFFF),
    HYBRID("Hybrid Glass", "Frosted Liquid", 0xEDC6C6E6, 0xFF3B3152, 0xF4DCE5F4, 0xFFC6C6E6, 0xFF77619D, .47f),
    MONO("Minimal Mono", "Outline Mono", 0xFFE9E9E9, 0xFF222222, 0xFFFFFFFF, 0xFFE9E9E9, 0xFF222222),
    PASTEL("Pastel Jelly", "Peach Mochi", 0xFFF5CDB7, 0xFF765449, 0xFFF8E0C8, 0xFFF5CDB7, 0xFF915C54),
    ANIME("Anime", "Kawaii", 0xFFF5C4DD, 0xFF75465F, 0xFFFBE0ED, 0xFFF5C4DD, 0xFF9A4D76);

    val displayName: String get() = "$label · $preset"
    val panelInk: Long = readableInk(surfaceInk.toInt(), panel.toInt()).toLong() and 0xFFFFFFFFL
    val tileInk: Int = readableInk(surfaceInk.toInt(), tile.toInt())
}

internal enum class PetEyeStyle(val label: String) {
    THEME("Follow theme"), KAWAII_SPARKLE("Kawaii Sparkle")
}

internal val EyeSizeRange = 60..140
internal val EyeSpacingRange = 70..130
internal val CheekSizeRange = 60..140
internal val BlushIntensityRange = 0..100

internal fun eyeCenterX(index: Int, spacingPercent: Int, style: PetEyeStyle): Float {
    val halfSpacing = if (style == PetEyeStyle.KAWAII_SPARKLE) 12f else 15f
    return 50f + (if (index == 0) -1f else 1f) * halfSpacing *
        spacingPercent.coerceIn(EyeSpacingRange) / 100f
}

internal fun themeUsedBlush(theme: PetTheme): Boolean =
    theme == PetTheme.PAPER || theme == PetTheme.PASTEL || theme == PetTheme.ANIME

internal fun scaledBlushAlpha(base: Int, strength: Int): Int =
    (base.coerceIn(0, 255) * strength.coerceIn(BlushIntensityRange) / 100f).roundToInt()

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
    val body: PetTheme = PetTheme.PASTEL,
    val eyes: PetTheme? = null,
    val panel: PetTheme = PetTheme.PASTEL,
    val tiles: PetTheme? = null,
    val shape: PetShape = PetShape.MOCHI,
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
    val quickTileLabels: Boolean = true,
    val quickClearGlass: Boolean = true,
    val bubble: PetTheme? = null,
    val themeOutline: Boolean = true,
    val eyeStyle: PetEyeStyle = PetEyeStyle.KAWAII_SPARKLE,
    val eyeSizePercent: Int = 100,
    val eyeSpacingPercent: Int = 100,
    val cheekBlush: Boolean = true,
    val cheekSizePercent: Int = 100,
    val blushIntensity: Int = 80,
    val chargingEnergyRing: Boolean = true,
    val lighting: PetLight = PetLight(),
    val mochiMaterial: MochiMaterial = MochiMaterial.THEME,
) {
    val bubbleTheme: PetTheme get() = bubble ?: panel
    val coordinatedTheme: PetTheme?
        get() = body.takeIf { mochiMaterial == MochiMaterial.THEME && it == panel && eyes == null && tiles == null && bubble == null }

    // A coordinated theme intentionally sets all linked surfaces but leaves user behavior alone.
    fun withCoordinatedTheme(theme: PetTheme) =
        copy(body = theme, eyes = null, panel = theme, tiles = null, bubble = null, mochiMaterial = MochiMaterial.THEME)

    fun withMochiMaterial(material: MochiMaterial): PetAppearance {
        if (material == MochiMaterial.THEME) return copy(mochiMaterial = material)
        return copy(
            mochiMaterial = material, shape = PetShape.MOCHI, motion = PetMotion.BREATHE,
            eyes = null, eyeStyle = PetEyeStyle.KAWAII_SPARKLE, expression = PetEye.BLINK,
            eyeSizePercent = 100, eyeSpacingPercent = 100, cheekBlush = true,
            cheekSizePercent = 100, blushIntensity = 80, backShadow = false,
            outline = null, themeOutline = material == MochiMaterial.COMIC
        )
    }

    fun withMochiLook() = withCoordinatedTheme(PetTheme.PASTEL).copy(
        shape = PetShape.MOCHI, eyeStyle = PetEyeStyle.KAWAII_SPARKLE,
        eyeSizePercent = 100, eyeSpacingPercent = 100, cheekBlush = true, cheekSizePercent = 100, blushIntensity = 80
    )
}

internal fun initialPetAppearance(hasSavedCustomization: Boolean): PetAppearance =
    if (hasSavedCustomization) PetAppearance(body = PetTheme.PAPER, panel = PetTheme.PAPER,
        shape = PetShape.JELLY_BLOB, eyeStyle = PetEyeStyle.THEME, blushIntensity = 100)
    else PetAppearance()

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
