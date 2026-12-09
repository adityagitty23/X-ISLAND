package com.xisland.app.pet

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import kotlin.math.roundToInt

/**
 * Near-clear local artwork, not a window filter. Only the leading rim moves with the existing
 * panel spring. We never read pixels behind the window or animate an idle glass surface.
 */
internal class QuickGlassDrawable(
    context: Context,
    cornerDp: Int,
    private val tint: Boolean = true
) : Drawable() {
    private val density = context.resources.displayMetrics.density
    private val corner = cornerDp * density
    private val outer = RectF()
    private val inner = RectF()
    private val surface = Paint(Paint.ANTI_ALIAS_FLAG)
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val innerEdge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private var opacity = 255
    private var sheen: Shader? = null
    private var bevel: Shader? = null

    override fun onBoundsChange(bounds: Rect) {
        val step = density.coerceAtMost(minOf(bounds.width(), bounds.height()) / 6f)
        outer.set(bounds)
        outer.inset(step * .8f, step * .8f)
        inner.set(outer)
        // Thickness is a visual contour: one quarter of the nominal radius, capped for tiny tiles.
        val depth = (corner * .25f).coerceAtMost(minOf(inner.width(), inner.height()) * .13f)
        inner.inset(depth, depth)
        edge.strokeWidth = step * 1.25f
        innerEdge.strokeWidth = step
        bevel = if (inner.width() > 0 && inner.height() > 0) LinearGradient(
            inner.left, inner.bottom, inner.right, inner.top,
            intArrayOf(0x16FFFFFF, 0x0CFFFFFF, 0x00000000, 0x1B11151E),
            floatArrayOf(0f, .25f, .56f, 1f), Shader.TileMode.CLAMP
        ) else null
        updateSheen()
    }

    private fun updateSheen() {
        if (outer.width() <= 0 || outer.height() <= 0) {
            sheen = null
            return
        }
        val progress = level.coerceIn(0, 10000) / 10000f
        sheen = LinearGradient(
            outer.left + outer.width() * .22f * (1 - progress), outer.top,
            outer.right, outer.bottom,
            intArrayOf(0x29FFFFFF, 0x2298BFFF, 0x13000000, 0x0BEFD8C7, 0x25FFFFFF),
            floatArrayOf(0f, .20f, .57f, .78f, 1f), Shader.TileMode.CLAMP
        )
    }

    override fun onLevelChange(level: Int): Boolean {
        updateSheen()
        invalidateSelf()
        return true
    }

    override fun draw(canvas: Canvas) {
        if (outer.isEmpty) return
        val r = minOf(corner, outer.height() * .5f, outer.width() * .5f)
        if (tint) {
            surface.color = Color.WHITE
            surface.alpha = (opacity * .05f).roundToInt()
            canvas.drawRoundRect(outer, r, r, surface)
        }
        edge.shader = sheen
        edge.alpha = opacity
        canvas.drawRoundRect(outer, r, r, edge)
        if (bevel != null) {
            innerEdge.shader = bevel
            innerEdge.alpha = opacity
            val ir = (r - (inner.left - outer.left)).coerceAtLeast(0f)
            canvas.drawRoundRect(inner, ir, ir, innerEdge)
        }
    }

    override fun setAlpha(alpha: Int) { opacity = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) {
        surface.colorFilter = colorFilter
        edge.colorFilter = colorFilter
        innerEdge.colorFilter = colorFilter
        invalidateSelf()
    }
    @Deprecated("Android uses alpha for drawable opacity")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
