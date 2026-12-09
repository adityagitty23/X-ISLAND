package com.xisland.app.pet

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Project-drawn glyphs on the same 24-unit grid. No platform/SF Symbols assets. */
internal class QuickPanelIcon(context: Context, private val glyph: QuickGlyph, ink: Int, outlined: Boolean = false) : View(context) {
    private val outline = Path()
    private val marks = Path()
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        style = Paint.Style.STROKE
        strokeWidth = 1.65f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink }
    private val keyline = if (outlined) Paint(stroke).apply {
        color = 0xCF191A21.toInt()
        strokeWidth = 3.05f
    } else null

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        when (glyph) {
            QuickGlyph.WIFI -> {
                curve(2.9f, 9.4f, 12f, .8f, 21.1f, 9.4f)
                curve(6f, 12.8f, 12f, 7.4f, 18f, 12.8f)
                curve(9.3f, 16.1f, 12f, 13.5f, 14.7f, 16.1f)
                marks.addCircle(12f, 19.4f, 1.15f, Path.Direction.CW)
            }
            QuickGlyph.BLUETOOTH -> line(6.3f, 6f, 17.4f, 16.6f, 12f, 21.2f, 12f, 2.8f,
                17.4f, 7.4f, 6.3f, 18f)
            QuickGlyph.TORCH -> {
                line(6.6f, 3.8f, 17.4f, 3.8f, 17.4f, 7.4f, 14.45f, 11.2f, 14.45f, 20f,
                    9.55f, 20f, 9.55f, 11.2f, 6.6f, 7.4f, 6.6f, 3.8f)
                line(7f, 7.4f, 17f, 7.4f)
                marks.addCircle(12f, 14.5f, .85f, Path.Direction.CW)
            }
            QuickGlyph.SUN -> {
                outline.addCircle(12f, 12f, 4.2f, Path.Direction.CW)
                repeat(8) { i ->
                    val angle = i * PI / 4
                    val dx = cos(angle).toFloat()
                    val dy = sin(angle).toFloat()
                    line(12 + 7.35f * dx, 12 + 7.35f * dy, 12 + 9.25f * dx, 12 + 9.25f * dy)
                }
            }
            QuickGlyph.SPEAKER -> {
                line(3.3f, 9f, 7f, 9f, 11.2f, 5.2f, 11.2f, 18.8f, 7f, 15f, 3.3f, 15f, 3.3f, 9f)
                curve(14.2f, 8.7f, 17.6f, 12f, 14.2f, 15.3f)
                curve(17.2f, 5.6f, 23.7f, 12f, 17.2f, 18.4f)
            }
            QuickGlyph.TIMER -> {
                outline.addCircle(12f, 12f, 8.2f, Path.Direction.CW)
                line(12f, 7.4f, 12f, 12f, 15.9f, 14.5f)
                marks.addCircle(12f, 12f, .85f, Path.Direction.CW)
            }
            QuickGlyph.STOPWATCH -> {
                outline.addCircle(12f, 13.3f, 7.35f, Path.Direction.CW)
                line(9.5f, 2.6f, 14.5f, 2.6f)
                line(12f, 2.8f, 12f, 5.8f)
                line(17.5f, 7.8f, 19.2f, 6.1f)
                line(12f, 13.3f, 15.2f, 9.7f)
                marks.addCircle(12f, 13.3f, .85f, Path.Direction.CW)
            }
            QuickGlyph.PET_FACE -> {
                outline.moveTo(12f, 3.25f)
                outline.cubicTo(17.35f, 3.1f, 21.25f, 7.5f, 21f, 13.1f)
                outline.cubicTo(20.75f, 18.15f, 17.1f, 20.85f, 12f, 20.85f)
                outline.cubicTo(6.9f, 20.85f, 3.25f, 18.15f, 3f, 13.1f)
                outline.cubicTo(2.75f, 7.5f, 6.65f, 3.1f, 12f, 3.25f)
                outline.close()
                marks.addOval(7.2f, 9.2f, 9.25f, 12.35f, Path.Direction.CW)
                marks.addOval(14.75f, 9.2f, 16.8f, 12.35f, Path.Direction.CW)
                curve(9.9f, 14.4f, 12f, 17.3f, 14.1f, 14.4f)
            }
            QuickGlyph.ACTIVITY -> line(2.7f, 12.4f, 7f, 12.4f, 9.4f, 6.3f, 13.2f, 17.9f,
                15.9f, 10.1f, 17.4f, 12.4f, 21.3f, 12.4f)
        }
    }

    private fun line(vararg points: Float) {
        outline.moveTo(points[0], points[1])
        for (i in 2 until points.size step 2) outline.lineTo(points[i], points[i + 1])
    }
    private fun curve(x: Float, y: Float, cx: Float, cy: Float, ex: Float, ey: Float) {
        outline.moveTo(x, y)
        outline.quadTo(cx, cy, ex, ey)
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        if (size == 0f) return
        val it = canvas.save()
        canvas.translate((width - size) / 2f, (height - size) / 2f)
        canvas.scale(size / 24f, size / 24f)
        keyline?.let { canvas.drawPath(outline, it); canvas.drawPath(marks, it) }
        canvas.drawPath(outline, stroke)
        canvas.drawPath(marks, fill)
        canvas.restoreToCount(it)
    }
}
