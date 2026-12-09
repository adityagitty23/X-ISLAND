package com.xisland.app.pet

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal enum class LightingEffect(val label: String) {
    MOVING_REFLECTION("Moving reflection"),
    BREATHING_GLOW("Breathing rear glow"),
    CHARGING_RIM("Charging energy rim"),
    LIQUID_HIGHLIGHTS("Liquid highlights"),
    LIGHT_PULSE("Soft light pulse"),
    COLOUR_GLOW("Dynamic colour glow"),
}

/** Modulates only the pet's illumination. The body and its face never rotate. */
internal class PetLightMotion(private val settings: PetLight) {
    private val strength = settings.intensity / 100f
    private val softness = settings.softness / 100f
    private val selected = settings.effects
    private val direction = settings.direction * PI / 180.0
    private val dx = sin(direction).toFloat()
    private val dy = -cos(direction).toFloat()
    private val matrix = Matrix()
    private val glowHsv = FloatArray(3).apply { Color.colorToHSV(settings.glowColour, this) }
    private val initialHue = glowHsv[0]

    private val ribbon = LinearGradient(
        50f - dx * 13f, 50f - dy * 13f, 50f + dx * 13f, 50f + dy * 13f,
        intArrayOf(tint(settings.keyColour, 0f), tint(settings.keyColour, .40f * strength),
            tint(settings.keyColour, 0f)), floatArrayOf(0f, .47f, 1f), Shader.TileMode.CLAMP
    )
    private val ribbonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = ribbon }
    private val pulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(50 + dx * 26f, 50 + dy * 26f, 44f + softness * 45f,
            tint(settings.keyColour, .31f * strength), tint(settings.keyColour, 0f), Shader.TileMode.CLAMP)
    }
    private val chargeGradient = LinearGradient(
        50f, 6f, 50f, 94f,
        intArrayOf(tint(0xFF9FE7C4.toInt(), .92f), tint(0xFF77D9AD.toInt(), .33f),
            tint(0xFF77D9AD.toInt(), .09f)), floatArrayOf(0f, .58f, 1f), Shader.TileMode.CLAMP
    )
    private val chargePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = chargeGradient
        isDither = true
        style = Paint.Style.STROKE
        strokeWidth = 5.7f
        strokeJoin = Paint.Join.ROUND
    }
    private val liquidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.1f
        strokeCap = Paint.Cap.ROUND
    }
    private val mainGlint = Path().apply {
        moveTo(20f, 43f)
        cubicTo(25f, 33f, 36f, 24f, 49f, 23f)
    }
    private val returnGlint = Path().apply {
        moveTo(67f, 77f)
        quadTo(76f, 76f, 80f, 69f)
    }

    fun haloOpacity(seconds: Float, animating: Boolean): Float =
        if (animating && LightingEffect.BREATHING_GLOW in selected) .50f + .50f * wave(seconds, 3f) else 1f

    /** Zero means retain the configured rear-glow colour. */
    fun haloColour(seconds: Float, animating: Boolean): Int {
        if (!animating || settings.rearGlow == 0 || LightingEffect.COLOUR_GLOW !in selected) return 0
        glowHsv[0] = (initialHue + (seconds % 8f) * 45f) % 360f
        glowHsv[1] = glowHsv[1].coerceAtLeast(.29f)
        return Color.HSVToColor(glowHsv)
    }

    fun draw(canvas: Canvas, shape: Path, seconds: Float, animating: Boolean, charging: Boolean) {
        if (animating && strength > 0f) {
            if (LightingEffect.MOVING_REFLECTION in selected) {
                val shift = -54f + wave(seconds, 4f) * 112f
                matrix.setTranslate(dx * shift, dy * shift)
                ribbon.setLocalMatrix(matrix)
                canvas.drawPath(shape, ribbonPaint)
            }
            if (LightingEffect.LIGHT_PULSE in selected) {
                pulsePaint.alpha = (30 + 190 * wave(seconds, 3f)).roundToInt()
                canvas.drawPath(shape, pulsePaint)
            }
            if (LightingEffect.LIQUID_HIGHLIGHTS in selected) {
                val glint = wave(seconds, 4f)
                val saved = canvas.save()
                canvas.clipPath(shape)
                canvas.rotate(settings.direction.toFloat() - 315f + (glint - .5f) * 20f, 50f, 50f)
                canvas.translate((glint - .5f) * 6f, glint * 2.5f)
                liquidPaint.color = tint(settings.keyColour, (.30f + glint * .42f) * strength)
                canvas.drawPath(mainGlint, liquidPaint)
                liquidPaint.color = tint(settings.fillColour, (.55f - glint * .28f) * strength)
                canvas.drawPath(returnGlint, liquidPaint)
                canvas.restoreToCount(saved)
            }
        }
        if (charging && LightingEffect.CHARGING_RIM in selected) {
            val saved = canvas.save()
            canvas.clipPath(shape)
            matrix.setRotate(if (animating) (seconds % 3f) * 120f else 0f, 50f, 50f)
            chargeGradient.setLocalMatrix(matrix)
            chargePaint.alpha = if (animating) (162 + wave(seconds, 3f) * 74).roundToInt() else 196
            canvas.drawPath(shape, chargePaint)
            canvas.restoreToCount(saved)
        }
    }

    private companion object {
        fun wave(t: Float, period: Float): Float = (.5 - .5 * cos((t % period) * 2.0 * PI / period)).toFloat()
        fun tint(color: Int, alpha: Float) =
            (color and 0x00FFFFFF) or ((alpha.coerceIn(0f, 1f) * 255f).roundToInt() shl 24)
    }
}
