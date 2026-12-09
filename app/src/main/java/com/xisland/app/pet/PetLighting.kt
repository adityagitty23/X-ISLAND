package com.xisland.app.pet

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal enum class LightingStyle(val label: String) {
    NATURAL_DIFFUSE("Natural Diffuse"), SOFT_STUDIO("Soft Studio"), SATIN_HIGHLIGHT("Satin Highlight"),
    GLOSSY_JELLY("Glossy Jelly"), LIQUID_REFLECTION("Liquid Reflection"), GLASS_EDGE("Glass Edge"),
    PEARLESCENT_LIGHT("Pearlescent Light"), AMBIENT_GLOW("Ambient Glow"), NEON_RIM("Neon Rim"),
    ANIME_LIGHTING("Anime Lighting"), DUAL_COLOUR("Dual Colour Lighting"), FLAT_MATTE("Flat Matte")
}

internal data class PetLight(
    val style: LightingStyle = LightingStyle.NATURAL_DIFFUSE,
    val intensity: Int = 65,
    val direction: Int = 315,
    val softness: Int = 70,
    val rearGlow: Int = 30,
    val keyColour: Int = 0xFFFFF3E9.toInt(),
    val fillColour: Int = 0xFFB5A1F3.toInt(),
    val glowColour: Int = 0xFFF2B6A7.toInt(),
    val effects: Set<LightingEffect> = emptySet(),
)

/** Shape-local optical layers, built only when lighting/theme settings change. */
internal class PetLightingRenderer(light: PetLight, theme: PetTheme) {
    private val strength = light.intensity.coerceIn(0, 100) / 100f
    private val soft = light.softness.coerceIn(0, 100) / 100f
    private val angle = (light.direction.coerceIn(0, 359) * (PI / 180.0))
    private val dx = sin(angle).toFloat()
    private val dy = -cos(angle).toFloat()
    val matte = light.style == LightingStyle.FLAT_MATTE
    private val faces: Array<Paint>
    private val rims: Array<Paint>
    private val halo: Array<Paint>
    private val haloColors: IntArray

    init {
        val surfaces = mutableListOf<Paint>()
        val outline = mutableListOf<Paint>()
        val key = light.keyColour
        val fill = light.fillColour
        val preserveBlack = theme == PetTheme.AMOLED &&
            (light.style == LightingStyle.NATURAL_DIFFUSE || light.style == LightingStyle.FLAT_MATTE)
        fun spot(along: Float, across: Float, radius: Float, color: Int, peak: Float) {
            val x = 50 + dx * along - dy * across
            val y = 50 + dy * along + dx * across
            surfaces += paint(RadialGradient(x, y, radius,
                intArrayOf(tint(color, peak * strength), tint(color, peak * strength * .42f), tint(color, 0f)),
                floatArrayOf(0f, .33f + soft * .20f, 1f), Shader.TileMode.CLAMP))
        }
        fun ribbon(along: Float, width: Float, color: Int, peak: Float) {
            surfaces += paint(line(along - width, along + width,
                intArrayOf(tint(color, 0f), tint(color, peak * strength * .28f),
                    tint(color, peak * strength), tint(color, peak * strength * .18f), tint(color, 0f)),
                floatArrayOf(0f, .30f, .53f, .72f, 1f)))
        }
        fun rim(near: Int, far: Int, peak: Float, falloff: Float, width: Float) {
            outline += paint(line(-60f, 60f,
                intArrayOf(tint(far, falloff * strength), tint(far, .035f * strength), tint(near, peak * strength)),
                floatArrayOf(0f, .46f + soft * .08f, 1f)), width)
        }

        if (strength > 0f && !preserveBlack) when (light.style) {
            LightingStyle.NATURAL_DIFFUSE -> spot(35f, 0f, 46f + soft * 40f, key, .24f)
            LightingStyle.SOFT_STUDIO -> {
                spot(-37f, 8f, 49f + soft * 23f, fill, .34f)
                spot(31f, -11f, 43f + soft * 42f, key, .49f)
            }
            LightingStyle.SATIN_HIGHLIGHT -> ribbon(24f, 11f + soft * 19f, key, .47f)
            LightingStyle.GLOSSY_JELLY -> {
                spot(-40f, -11f, 39f + soft * 20f, fill, .27f)
                spot(34f, -2f, 28f + soft * 24f, key, .59f)
                spot(39f, 12f, 6f + soft * 8f, key, .83f)
            }
            LightingStyle.LIQUID_REFLECTION -> {
                ribbon(33f, 7f + soft * 8f, key, .68f)
                ribbon(-33f, 4f + soft * 9f, fill, .43f)
                rim(key, fill, .55f, .24f, 5f + soft * 2f)
            }
            LightingStyle.GLASS_EDGE -> rim(key, fill, .86f, .48f, 8f + soft * 6f)
            LightingStyle.PEARLESCENT_LIGHT -> {
                surfaces += paint(line(-65f, 65f,
                    intArrayOf(tint(fill, .06f * strength), tint(key, .43f * strength),
                        tint(fill, .50f * strength), tint(key, .72f * strength), tint(key, 0f)),
                    floatArrayOf(0f, .22f, .46f, .63f + soft * .08f, 1f)))
            }
            LightingStyle.AMBIENT_GLOW -> spot(27f, 0f, 54f + soft * 30f, key, .17f)
            LightingStyle.NEON_RIM -> {
                rim(key, fill, .46f, .46f, 13f + soft * 4f)
                rim(key, fill, .97f, .93f, 6f)
            }
            LightingStyle.ANIME_LIGHTING -> {
                val edge = .015f + soft * .045f
                surfaces += paint(line(-58f, 58f,
                    intArrayOf(tint(fill, .34f * strength), tint(fill, .34f * strength), tint(fill, 0f),
                        tint(key, 0f), tint(key, .57f * strength), tint(key, .57f * strength)),
                    floatArrayOf(0f, .32f, .32f + edge, .67f - edge, .67f, 1f)))
            }
            LightingStyle.DUAL_COLOUR -> {
                spot(-35f, 0f, 39f + soft * 34f, fill, .77f)
                spot(35f, 0f, 39f + soft * 34f, key, .73f)
            }
            LightingStyle.FLAT_MATTE -> spot(38f, 0f, 60f + soft * 36f, key, .16f)
        }
        faces = surfaces.toTypedArray()
        rims = outline.toTypedArray()

        val reach = 5f + soft * 7f
        val glowStrength = light.rearGlow.coerceIn(0, 100) / 100f
        val haloBoost = when (light.style) {
            LightingStyle.AMBIENT_GLOW -> 1f
            LightingStyle.NEON_RIM -> .86f
            else -> .55f
        }
        halo = if (glowStrength == 0f) emptyArray() else Array(4) { i ->
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeJoin = Paint.Join.ROUND
                strokeWidth = reach * (4 - i) * .45f
                color = tint(light.glowColour, glowStrength * haloBoost * (.10f + .18f * i))
            }
        }
        haloColors = IntArray(halo.size) { halo[it].color }
    }

    private fun line(from: Float, to: Float, colors: IntArray, stops: FloatArray) =
        LinearGradient(50 + from * dx, 50 + from * dy, 50 + to * dx, 50 + to * dy,
            colors, stops, Shader.TileMode.CLAMP)

    fun drawHalo(canvas: Canvas, shape: Path, opacity: Float = 1f, hueColour: Int = 0) {
        if (halo.isEmpty()) return
        val save = canvas.save()
        canvas.clipOutPath(shape)
        for (i in halo.indices) {
            val color = haloColors[i]
            val rgb = (if (hueColour == 0) color else hueColour) and 0x00FFFFFF
            halo[i].color = rgb or ((((color ushr 24) * opacity).roundToInt().coerceIn(0, 255)) shl 24)
            canvas.drawPath(shape, halo[i])
        }
        canvas.restoreToCount(save)
    }

    fun drawLight(canvas: Canvas, shape: Path) {
        for (paint in faces) canvas.drawPath(shape, paint)
        if (rims.isEmpty()) return
        val save = canvas.save()
        canvas.clipPath(shape)
        for (paint in rims) canvas.drawPath(shape, paint)
        canvas.restoreToCount(save)
    }

    private companion object {
        fun tint(color: Int, alpha: Float): Int =
            (color and 0x00FFFFFF) or ((alpha.coerceIn(0f, 1f) * 255f).roundToInt() shl 24)
        fun paint(gradient: Shader, rimWidth: Float = 0f) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = gradient
            if (rimWidth > 0f) {
                style = Paint.Style.STROKE
                strokeJoin = Paint.Join.ROUND
                strokeWidth = rimWidth
            }
        }
    }
}
