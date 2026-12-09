package com.xisland.app.pet

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RuntimeShader
import android.os.PowerManager
import android.os.SystemClock
import android.view.View
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.vector.PathParser
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal enum class PetShape(val label: String, pathData: String) {
    SOFT_DOT("Soft Dot", "M50 9 A41 41 0 1 1 49.9 9"),
    JELLY_BLOB("Jelly Blob", "M50 9 C98 9 101 88 50 91 C-1 88 2 9 50 9"),
    SQUIRCLE("Squircle", "M50 8 Q92 8 92 50 Q92 92 50 92 Q8 92 8 50 Q8 8 50 8"),
    CLOUD("Cloud", "M20 80 C-4 80 -4 40 19 38 C10 10 43 2 55 23 C80 5 98 29 87 44 C109 58 93 82 75 80Z"),
    GHOST("Ghost", "M12 85 V43 A38 38 0 0 1 88 43 V85 Q77 95 68 82 Q50 99 34 82 Q22 96 12 85Z"),
    CAT("Cat", "M12 48 L10 10 L38 27 Q50 20 62 27 L90 10 L88 48 C108 103 -8 103 12 48Z"),
    BUNNY("Bunny", "M28 40 C4 -5 34 -8 42 38 L58 38 C66 -8 96 -5 72 40 C110 94 -10 110 28 40Z"),
    MOCHI("Mochi", "M50 26 C110 26 110 90 50 90 C-10 90 -10 26 50 26"),
    TINY_ROBOT("Tiny Robot", "M44 17 V7 H56 V17 H76 Q92 17 92 34 V76 Q92 89 76 89 H24 Q8 89 8 76 V34 Q8 17 24 17Z"),
    WATER_DROP("Water Drop", "M50 4 C62 28 92 43 92 63 A42 33 0 0 1 8 63 C8 43 38 28 50 4Z"),
    STAR_PET("Star Pet", "M50 3 Q55 3 65 32 L94 35 Q103 39 80 60 L86 89 Q86 97 50 78 L14 94 Q8 92 20 60 L1 39 Q1 34 35 32Z"),
    MINI_ALIEN("Mini Alien", "M50 8 C103 8 100 64 72 82 Q50 104 28 82 C0 64 -3 8 50 8Z"),
    ;
    val path by lazy { PathParser().parsePathString(pathData).toPath().asAndroidPath() }
}

internal class PetCanvas(context: Context) : View(context) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val motif = Path()
    private val start = SystemClock.uptimeMillis()
    private var reactionAt: Long? = null
    private var idleSince = start
    private var bodyFinish = finishFor(PetTheme.PAPER)
    private var bodyDetail = MaterialDetails(bodyFinish, 1f)
    private var gradient = materialGradient(bodyFinish, PetTheme.PAPER.body.toInt(), 100f, 100f)
    private var bodyOutline = PetAppearance().bodyOutline()
    private var faceInk = readableInk(PetTheme.PAPER.ink.toInt(), PetTheme.PAPER.body.toInt())
    private val power = context.getSystemService(PowerManager::class.java)
    private val shader by lazy {
        runCatching {
            RuntimeShader("""
                uniform float4 pigment;
                uniform float gloss;
                uniform float rimWeight;
                half4 main(float2 p) {
                    float2 xy = p / 100.0;
                    float soft = exp(-9.0 * length(xy - float2(0.28, 0.18)));
                    float edge = smoothstep(0.3, 0.65, length(xy - float2(0.5, 0.53)));
                    float highlight = gloss * min(0.91, (1.2 - rimWeight) * soft + rimWeight * edge);
                    float3 rgb = mix(pigment.rgb, float3(1.0), highlight);
                    return half4(rgb * pigment.a, pigment.a);
                }
            """.trimIndent())
        }.getOrNull()
    }

    var appearance = PetAppearance()
        set(value) {
            if (field.autoExpressions != value.autoExpressions) idleSince = SystemClock.uptimeMillis()
            if (field.body != value.body) {
                bodyFinish = finishFor(value.body)
                bodyDetail = MaterialDetails(bodyFinish, 1f)
                gradient = materialGradient(bodyFinish, value.body.body.toInt(), 100f, 100f)
            }
            if (field.body != value.body || field.eyes != value.eyes) {
                faceInk = readableInk((value.eyes ?: value.body).ink.toInt(), value.body.body.toInt())
            }
            bodyOutline = value.bodyOutline()
            field = value
            invalidate()
        }
    var reaction: PetEye? = null
        set(value) {
            if (field == value) return
            if (value == null) idleSince = SystemClock.uptimeMillis()
            field = value
            invalidate()
        }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) invalidate()
    }

    fun tapReaction() { reactionAt = SystemClock.uptimeMillis(); invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val now = SystemClock.uptimeMillis()
        val noMotion = appearance.reduceMotion || !ValueAnimator.areAnimatorsEnabled()
        val t = if (noMotion) 0f else ((now - start) % 120_000) / 1000f
        val pulse = if (noMotion) 0f else reactionAt?.let {
            val dt = (now - it) / 340f
            if (dt in 0f..1f) sin(PI.toFloat() * dt) else 0f
        } ?: 0f
        val size = min(width, height) / 110f
        if (size <= 0f) return
        val tf = petTransform(appearance.motion, t, noMotion)
        canvas.save()
        canvas.translate(width / 2f, height / 2f)
        canvas.scale(size * tf.sx * (1f + pulse * .06f), size * tf.sy * (1f - pulse * .04f))
        canvas.translate(-50f + tf.x, -50f + tf.y - pulse * 5f)
        val shape = appearance.shape.path
        if (appearance.backShadow) {
            // Centered silhouette glow, not a cast shadow underneath.
            for (i in 3 downTo 1) {
                stroke.strokeWidth = i * 3f
                stroke.color = Color.argb(23, 22, 17, 33)
                canvas.drawPath(shape, stroke)
            }
        }
        val theme = appearance.body
        fill.color = theme.body.toInt()
        val bodyShader = if (theme.glass > 0f && canvas.isHardwareAccelerated) {
            shader?.apply {
                val color = theme.body.toInt()
                setFloatUniform("pigment", Color.red(color) / 255f, Color.green(color) / 255f,
                    Color.blue(color) / 255f, Color.alpha(color) / 255f)
                setFloatUniform("gloss", theme.glass)
                setFloatUniform("rimWeight", when (bodyFinish) {
                    PetFinish.FROSTED -> .13f
                    PetFinish.LIQUID_RIM -> .80f
                    else -> .35f
                })
            } ?: gradient
        } else gradient
        fill.shader = bodyShader
        if (bodyShader != null) fill.alpha = 255
        canvas.drawPath(shape, fill)
        fill.shader = null
        canvas.save()
        canvas.clipPath(shape)
        bodyDetail.draw(canvas, 100f, 100f)
        canvas.restore()
        bodyOutline?.let {
            stroke.color = it.color
            stroke.strokeWidth = it.width
            canvas.drawPath(shape, stroke)
        }
        val faceOffset = when (appearance.shape) {
            PetShape.BUNNY -> 9f
            PetShape.WATER_DROP, PetShape.MOCHI -> 5f
            else -> 0f
        }
        canvas.save()
        canvas.clipPath(shape)
        canvas.translate(0f, faceOffset)
        val eyeFrame = chooseEyeFrame(appearance.expression, appearance.autoExpressions, noMotion,
            reaction, pulse > .28f, now - idleSince)
        val previous = eyeFrame.previous
        if (previous != null && previous != eyeFrame.current) {
            val incoming = (eyeFrame.mix * 255).toInt().coerceIn(0, 255)
            drawEyeLayer(canvas, previous, faceInk, t, 255 - incoming)
            drawEyeLayer(canvas, eyeFrame.current, faceInk, t, incoming)
        } else face(canvas, eyeFrame.current, faceInk, t)
        canvas.restore()
        canvas.restore()
        if (!noMotion && isShown && windowVisibility == VISIBLE) {
            if (pulse > 0f && !power.isPowerSaveMode) postInvalidateOnAnimation()
            else postInvalidateDelayed(if (power.isPowerSaveMode) 84L else 33L)
        }
    }

    private fun drawEyeLayer(canvas: Canvas, eye: PetEye, ink: Int, t: Float, alpha: Int) {
        if (alpha == 0) return
        val n = canvas.saveLayerAlpha(2f, 22f, 98f, 77f, alpha)
        face(canvas, eye, ink, t)
        canvas.restoreToCount(n)
    }

    private fun face(canvas: Canvas, eye: PetEye, ink: Int, t: Float) {
        stroke.strokeWidth = 2.8f
        stroke.color = ink
        val faceTheme = appearance.eyes ?: appearance.body
        val blush = when (faceTheme) {
            PetTheme.PAPER -> 0x65D79297
            PetTheme.PASTEL -> 0x78D98880
            PetTheme.ANIME -> 0xA0E581A8.toInt()
            else -> 0
        }
        if (blush != 0) {
            fill.color = blush
            canvas.drawOval(18f, 53f, 32f, 61f, fill)
            canvas.drawOval(68f, 53f, 82f, 61f, fill)
        }
        motif.rewind()
        motif.moveTo(43f, 61f)
        motif.quadTo(50f, if (eye == PetEye.SAD) 57f else 70f, 57f, 61f)
        canvas.drawPath(motif, stroke)
        if (eye == PetEye.SCAN) {
            fill.color = 0xFF211D27.toInt()
            canvas.drawRoundRect(27f, 33f, 73f, 53f, 7f, 7f, fill)
            fill.color = 0xFF8BE7CA.toInt()
            val y = 41f + 3f * sin(t * 3f)
            canvas.drawRoundRect(32f, y, 43f, y + 3f, 2f, 2f, fill)
            canvas.drawRoundRect(57f, y, 68f, y + 3f, 2f, 2f, fill)
            return
        }
        for (i in 0..1) {
            val x = if (i == 0) 35f else 65f
            val y = 44f
            val blink = if ((t + .4f) % 4.2f > 4.02f) 1.3f else 7.8f
            fill.color = ink
            motif.rewind()
            when (eye) {
                PetEye.BLINK -> when (faceTheme) {
                    PetTheme.NOTHING -> if (blink < 2f) {
                        for (col in -1..1) canvas.drawCircle(x + col * 3.3f, y, 1.1f, fill)
                    } else {
                        for (row in -2..2) for (col in -1..1) {
                            if (kotlin.math.abs(row) == 2 && col != 0) continue
                            canvas.drawCircle(x + col * 3.3f, y + row * 3.3f, 1.05f, fill)
                        }
                    }
                    PetTheme.ANIME -> if (blink < 2f) oval(canvas, x, y, 5.4f, blink) else {
                        oval(canvas, x, y, 6.5f, 9.7f)
                        fill.color = Color.WHITE
                        canvas.drawCircle(x - 1.8f, y - 3.4f, 2.0f, fill)
                        canvas.drawCircle(x + 2.0f, y + 2.3f, .85f, fill)
                    }
                    else -> oval(canvas, x, y, 4.6f, blink)
                }
                PetEye.CURIOUS -> oval(canvas, x + sin(t * 2.5f) * 2.5f, y - 1f, 4.8f, if (i == 0) 8.5f else 6.5f)
                PetEye.SURPRISE -> oval(canvas, x, y - 2f, 6.3f, 10.5f)
                PetEye.HAPPY, PetEye.SLEEPY, PetEye.WINK -> {
                    if (eye == PetEye.WINK && i == 1) oval(canvas, x, y, 5f, 7.5f)
                    else {
                        val bend = if (eye == PetEye.SLEEPY) 6f else -8f
                        motif.moveTo(x - 6f, y + 2f); motif.quadTo(x, y + bend, x + 6f, y + 2f)
                        canvas.drawPath(motif, stroke)
                    }
                }
                PetEye.HEART -> {
                    motif.moveTo(x, y + 7f); motif.cubicTo(x - 16f, y - 4f, x - 4f, y - 10f, x, y - 3f)
                    motif.cubicTo(x + 4f, y - 10f, x + 16f, y - 4f, x, y + 7f)
                    fill.color = 0xFFD94E75.toInt(); canvas.drawPath(motif, fill)
                }
                PetEye.STAR -> {
                    for (pt in 0..7) {
                        val angle = PI / 4 * pt
                        val radius = if (pt % 2 == 0) 9 else 3
                        val px = x + (sin(angle) * radius).toFloat()
                        val py = y - (cos(angle) * radius).toFloat()
                        if (pt == 0) motif.moveTo(px, py) else motif.lineTo(px, py)
                    }
                    motif.close(); fill.color = 0xFFB77B26.toInt(); canvas.drawPath(motif, fill)
                }
                PetEye.ANNOYED, PetEye.SAD -> {
                    val sign = if ((eye == PetEye.ANNOYED) == (i == 0)) 1 else -1
                    canvas.drawLine(x - 6f, y - 8f - sign * 2, x + 6f, y - 8f + sign * 2, stroke)
                    oval(canvas, x, y + 2f, 4f, 5f)
                }
                PetEye.CONFUSED -> if (i == 0) canvas.drawCircle(x, y, 6f, stroke) else oval(canvas, x, y, 4.2f, 7.5f)
                PetEye.DIZZY -> {
                    motif.moveTo(x - 6f, y + 1f)
                    motif.cubicTo(x - 11f, y - 10f, x + 11f, y - 10f, x + 7f, y + 3f)
                    motif.cubicTo(x + 5f, y + 10f, x - 8f, y + 6f, x - 3f, y - 1f)
                    motif.quadTo(x + 1f, y - 5f, x + 3f, y)
                    canvas.drawPath(motif, stroke)
                }
                PetEye.MUSIC -> {
                    val h = 7f + 3f * sin(t * 8f + i * 1.8f)
                    canvas.drawRoundRect(x - 4f, y - h, x + 4f, y + h, 4f, 4f, fill)
                }
                PetEye.ENERGY -> {
                    motif.moveTo(x + 2f, y - 10f); motif.lineTo(x - 6f, y + 1f)
                    motif.lineTo(x - 1f, y + 1f); motif.lineTo(x - 2f, y + 10f)
                    motif.lineTo(x + 7f, y - 3f); motif.lineTo(x + 1f, y - 3f); motif.close()
                    fill.color = 0xFF347951.toInt(); canvas.drawPath(motif, fill)
                }
                PetEye.SCAN -> Unit
            }
        }
    }

    private fun oval(canvas: Canvas, x: Float, y: Float, a: Float, b: Float) =
        canvas.drawOval(x - a, y - b, x + a, y + b, fill)
}
