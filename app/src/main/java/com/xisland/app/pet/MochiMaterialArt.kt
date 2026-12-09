package com.xisland.app.pet

import android.graphics.Canvas
import android.graphics.DiscretePathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.sin

internal enum class MochiMaterial(val label: String) {
    THEME("Follow body theme"),
    LIQUID("Liquid Mochi"),
    COMIC("Comic Mochi")
}

internal val mochiPeach = 0xFFF4C9B8.toInt()

/** Dedicated, clipped character art. It never reads or draws a background. */
internal class MochiMaterialArt {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val matrix = Matrix()
    private val strokeTexture = DiscretePathEffect(3.3f, .34f)
    private val softBody = materialGradient(PetFinish.JELLY, mochiPeach, 100f, 100f)
    private val paper = MaterialDetails(PetFinish.PAPER_FIBER, 1f)
    private val coating = LinearGradient(18f, 15f, 77f, 88f,
        intArrayOf(0xFFFFFFFF.toInt(), 0xC3FFF8F0.toInt(), 0x00FFF8EE, 0x19AAB1FF, 0xD7FFEDE6.toInt()),
        floatArrayOf(0f, .23f, .43f, .65f, 1f), Shader.TileMode.CLAMP)
    private val reflection = RadialGradient(31f, 26f, 24f,
        intArrayOf(0xFFFFFFFF.toInt(), 0xBDFFF9F1.toInt(), 0x00FFF7EE), floatArrayOf(0f, .36f, 1f),
        Shader.TileMode.CLAMP)
    private val bevel = LinearGradient(17f, 19f, 80f, 90f,
        intArrayOf(0xDFFFFFFF.toInt(), 0x14FFF8EC, 0x12C891A1, 0xA5FFFFFF.toInt()),
        floatArrayOf(0f, .38f, .61f, 1f), Shader.TileMode.CLAMP)
    private val blush = RadialGradient(0f, 0f, 1f, intArrayOf(0xE3DD879A.toInt(), 0x00DD879A), null,
        Shader.TileMode.CLAMP)

    fun draw(canvas: Canvas, shape: Path, material: MochiMaterial, time: Float, animate: Boolean) {
        check(material != MochiMaterial.THEME)
        val liquid = material == MochiMaterial.LIQUID
        paint.color = mochiPeach
        paint.shader = if (liquid) softBody else null
        canvas.drawPath(shape, paint)
        val n = canvas.save()
        canvas.clipPath(shape)
        when (material) {
            MochiMaterial.LIQUID -> {
                // A quarter-strength optical layer over opaque mochi; no window refraction.
                val layer = canvas.saveLayerAlpha(0f, 0f, 100f, 100f, 64)
                paint.alpha = 255
                paint.shader = coating
                canvas.drawPath(shape, paint)
                val drift = if (animate) sin(time * 1.37f) else 0f
                matrix.setTranslate(drift * 9f, drift * 2.8f)
                reflection.setLocalMatrix(matrix)
                // Constrain the moving shine to a single light lobe rather than turning the body.
                paint.shader = reflection
                paint.alpha = 112
                canvas.drawPath(shape, paint)
                rim.shader = bevel
                rim.alpha = 214
                rim.strokeWidth = 3.4f
                canvas.drawPath(shape, rim)
                rim.shader = null
                canvas.restoreToCount(layer)
            }
            MochiMaterial.COMIC -> paper.draw(canvas, 100f, 100f, matte = true, textureAlpha = 89)
            MochiMaterial.THEME -> Unit
        }
        paint.shader = null
        canvas.restoreToCount(n)
    }

    fun drawnOutline(canvas: Canvas, shape: Path, outside: PetOutline) {
        rim.pathEffect = strokeTexture
        rim.color = outside.color
        rim.strokeWidth = outside.width
        canvas.drawPath(shape, rim)
        rim.color = 0xBA865E55.toInt()
        rim.strokeWidth = .92f
        canvas.drawPath(shape, rim)
        rim.pathEffect = null
    }

    fun cheeks(canvas: Canvas, size: Float, strength: Int) {
        paint.color = -1
        paint.shader = blush
        paint.alpha = scaledBlushAlpha(226, strength)
        repeat(2) { cheek ->
            val n = canvas.save()
            canvas.translate(25f + 50f * cheek, 58f)
            canvas.scale(7.9f * size, 4.8f * size)
            canvas.drawCircle(0f, 0f, 1f, paint)
            canvas.restoreToCount(n)
        }
        paint.shader = null
    }
}
