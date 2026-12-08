package com.xisland.app.pet

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import kotlin.math.min
import kotlin.random.Random

private val white = 0xFFFFFFFF.toInt()
private val black = 0xFF000000.toInt()

private object PetPatternTiles {
    val dot by lazy {
        Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888).apply {
            val canvas = Canvas(this)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x454D535A }
            canvas.drawCircle(5.5f, 5.5f, 1.7f, p)
            p.color = 0xCCFFFFFF.toInt()
            canvas.drawCircle(5.1f, 5.1f, .6f, p)
        }
    }
    val fiber by lazy {
        Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).apply {
            val canvas = Canvas(this)
            val random = Random(16)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            repeat(100) {
                p.color = if (it % 4 == 0) 0x604C2F24 else if (it % 2 == 0) 0x305A3930 else 0xA9FFFFFF.toInt()
                val x = random.nextFloat() * width
                val y = random.nextFloat() * height
                if (it % 7 == 0) {
                    p.strokeWidth = .7f
                    canvas.drawLine(x, y, x + 2.3f, y + .6f, p)
                } else canvas.drawCircle(x, y, .3f + random.nextFloat() * .6f, p)
            }
        }
    }
}

internal fun materialGradient(finish: PetFinish, base: Int, width: Float, height: Float, small: Boolean = false): Shader? {
    if (width <= 0f || height <= 0f) return null
    val scale = if (small) .65f else 1f
    fun lighter(amount: Float) = mixRgb(base, white, amount * scale)
    fun darker(amount: Float) = mixRgb(base, black, amount * scale)
    val shape = when (finish) {
        PetFinish.FLAT_DARK, PetFinish.FLAT_MONO -> return null
        PetFinish.DOT_MATRIX -> intArrayOf(lighter(.09f), base, darker(.08f)) to null
        PetFinish.PAPER_FIBER -> intArrayOf(lighter(.14f), base, darker(.08f)) to null
        PetFinish.FROSTED -> intArrayOf(lighter(.20f), base, darker(.09f)) to floatArrayOf(0f, .52f, 1f)
        PetFinish.LIQUID_RIM -> intArrayOf(lighter(.31f), base, darker(.17f), lighter(.14f)) to floatArrayOf(0f, .18f, .78f, 1f)
        PetFinish.FROSTED_GRAIN -> intArrayOf(lighter(.16f), base, darker(.12f)) to floatArrayOf(0f, .42f, 1f)
        PetFinish.JELLY -> intArrayOf(lighter(.30f), base, darker(.10f)) to floatArrayOf(0f, .34f, 1f)
        PetFinish.CEL -> intArrayOf(lighter(.14f), base, darker(.13f), darker(.18f)) to floatArrayOf(0f, .67f, .674f, 1f)
    }
    return LinearGradient(0f, 0f, width * .54f, height, shape.first, shape.second, Shader.TileMode.CLAMP)
}

/** Texture artwork, drawn within the caller's body path or rounded panel clip. */
internal class MaterialDetails(private val finish: PetFinish, private val density: Float, private val compact: Boolean = false) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val pattern: Shader? = when (finish) {
        PetFinish.DOT_MATRIX, PetFinish.PAPER_FIBER, PetFinish.FROSTED_GRAIN -> {
            val dot = finish == PetFinish.DOT_MATRIX
            BitmapShader(if (dot) PetPatternTiles.dot else PetPatternTiles.fiber,
                Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply {
                val scale = density * if (dot) .52f else .70f
                setLocalMatrix(Matrix().apply { setScale(scale, scale) })
            }
        }
        else -> null
    }
    private val shine = Path()

    fun draw(canvas: Canvas, width: Float, height: Float) {
        if (pattern != null) {
            paint.shader = pattern
            paint.alpha = when (finish) {
                PetFinish.DOT_MATRIX -> if (compact) 106 else 155
                PetFinish.FROSTED_GRAIN -> if (compact) 30 else 62
                else -> if (compact) 76 else 139
            }
            canvas.drawRect(0f, 0f, width, height, paint)
            paint.shader = null
        }
        when (finish) {
            PetFinish.JELLY, PetFinish.LIQUID_RIM -> {
                paint.color = if (finish == PetFinish.JELLY) 0x74FFFFFF else 0x4DFFFFFF
                val cut = min(width, height) * if (compact) .11f else .15f
                canvas.drawRoundRect(width * .16f, height * .125f, width * .16f + cut * 1.8f,
                    height * .125f + cut * .33f, cut, cut, paint)
            }
            PetFinish.CEL -> {
                val cx = width * .77f
                val cy = height * .22f
                val u = min(width, height) * if (compact) .033f else .05f
                shine.rewind()
                shine.moveTo(cx, cy - u * 2)
                shine.lineTo(cx + u * .49f, cy - u * .46f)
                shine.lineTo(cx + u * 1.65f, cy)
                shine.lineTo(cx + u * .49f, cy + u * .46f)
                shine.lineTo(cx, cy + u * 2)
                shine.lineTo(cx - u * .49f, cy + u * .46f)
                shine.lineTo(cx - u * 1.65f, cy)
                shine.lineTo(cx - u * .49f, cy - u * .46f)
                shine.close()
                paint.color = 0xA4FFFFFF.toInt()
                canvas.drawPath(shine, paint)
            }
            else -> Unit
        }
    }
}

internal class PetSurfaceDrawable(
    context: Context,
    private val theme: PetTheme,
    cornerDp: Int,
    private val tile: Boolean = false,
    private val accentEdge: Boolean = false
) : Drawable() {
    private val density = context.resources.displayMetrics.density
    private val radius = cornerDp * density
    private val finish = finishFor(theme)
    private val surfaceColor = (if (tile) theme.tile else theme.panel).toInt()
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = density
    }
    private val shape = Path()
    private val frame = RectF()
    private val details = MaterialDetails(finish, density, compact = tile)
    private var viewAlpha = 255

    override fun onBoundsChange(bounds: Rect) {
        super.onBoundsChange(bounds)
        val w = bounds.width().toFloat()
        val h = bounds.height().toFloat()
        frame.set(.5f, .5f, (w - .5f).coerceAtLeast(.5f), (h - .5f).coerceAtLeast(.5f))
        shape.rewind()
        shape.addRoundRect(frame, radius, radius, Path.Direction.CW)
        fill.color = surfaceColor
        fill.shader = materialGradient(finish, surfaceColor, w, h, tile)
        if (fill.shader != null) fill.alpha = 255
        edge.color = when {
            accentEdge -> theme.accent.toInt()
            finish == PetFinish.LIQUID_RIM -> 0x7AFFFFFF
            finish == PetFinish.FROSTED -> 0x45FFFFFF
            finish == PetFinish.FROSTED_GRAIN -> 0x468F70AA
            else -> 0
        }
    }
    override fun draw(canvas: Canvas) {
        if (bounds.isEmpty) return
        val n = canvas.save()
        canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())
        val width = bounds.width().toFloat()
        val height = bounds.height().toFloat()
        if (viewAlpha < 255) canvas.saveLayerAlpha(0f, 0f, width, height, viewAlpha)
        canvas.drawPath(shape, fill)
        val clipped = canvas.save()
        canvas.clipPath(shape)
        details.draw(canvas, width, height)
        canvas.restoreToCount(clipped)
        if (edge.color != 0) canvas.drawPath(shape, edge)
        canvas.restoreToCount(n)
    }
    override fun setAlpha(alpha: Int) { viewAlpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { fill.colorFilter = colorFilter; invalidateSelf() }
    @Deprecated("Android ignores Drawable opacity for hardware rendering.")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
