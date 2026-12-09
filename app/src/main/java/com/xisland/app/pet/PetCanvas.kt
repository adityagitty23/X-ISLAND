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
    MOCHI("Mochi", "M50 12 C75 12 91 33 91 59 Q91 89 50 89 Q9 89 9 59 C9 33 25 12 50 12Z"),
    TINY_ROBOT("Tiny Robot", "M44 17 V7 H56 V17 H76 Q92 17 92 34 V76 Q92 89 76 89 H24 Q8 89 8 76 V34 Q8 17 24 17Z"),
    WATER_DROP("Water Drop", "M50 4 C62 28 92 43 92 63 A42 33 0 0 1 8 63 C8 43 38 28 50 4Z"),
    STAR_PET("Star Pet", "M50 3 Q55 3 65 32 L94 35 Q103 39 80 60 L86 89 Q86 97 50 78 L14 94 Q8 92 20 60 L1 39 Q1 34 35 32Z"),
    MINI_ALIEN("Mini Alien", "M50 8 C103 8 100 64 72 82 Q50 104 28 82 C0 64 -3 8 50 8Z"),
    ;
    val path by lazy { PathParser().parsePathString(pathData).toPath().asAndroidPath() }
}

internal data class ChargeRing(val percent: Int, val charging: Boolean)

internal class PetCanvas(context: Context) : View(context) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val energyStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val motif = Path()
    private val mochiArt = MochiMaterialArt()
    private val start = SystemClock.uptimeMillis()
    private var reactionAt: Long? = null
    private var idleSince = start
    private val startAppearance = PetAppearance()
    private var lighting = PetLightingRenderer(startAppearance.lighting, startAppearance.body)
    private var lightMotion: PetLightMotion? = null
    private var bodyFinish = finishFor(startAppearance.body)
    private var bodyDetail = MaterialDetails(bodyFinish, 1f)
    private var gradient = materialGradient(bodyFinish, startAppearance.body.body.toInt(), 100f, 100f)
    private var bodyOutline = startAppearance.bodyOutline()
    private var faceInk = readableInk(startAppearance.body.ink.toInt(), startAppearance.body.body.toInt())
    private var eyeHighlightInk = readableInk(Color.WHITE, faceInk)
    private var energyColor = readableInk(startAppearance.body.accent.toInt(), 0xFF1C1621.toInt())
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

    var appearance = startAppearance
        set(value) {
            if (field.autoExpressions != value.autoExpressions) idleSince = SystemClock.uptimeMillis()
            if (field.body != value.body) {
                bodyFinish = finishFor(value.body)
                bodyDetail = MaterialDetails(bodyFinish, 1f)
                gradient = materialGradient(bodyFinish, value.body.body.toInt(), 100f, 100f)
                energyColor = readableInk(value.body.accent.toInt(), 0xFF1C1621.toInt())
            }
            if (field.body != value.body || field.lighting != value.lighting) {
                lighting = PetLightingRenderer(value.lighting, value.body)
                lightMotion = value.lighting.takeIf { it.effects.isNotEmpty() }?.let(::PetLightMotion)
            }
            if (field.body != value.body || field.eyes != value.eyes || field.mochiMaterial != value.mochiMaterial) {
                val background = if (value.mochiMaterial == MochiMaterial.THEME) value.body.body.toInt() else mochiPeach
                val inkTheme = value.eyes ?: when (value.mochiMaterial) {
                    MochiMaterial.THEME -> value.body
                    MochiMaterial.LIQUID -> PetTheme.PASTEL
                    MochiMaterial.COMIC -> PetTheme.PAPER
                }
                faceInk = readableInk(inkTheme.ink.toInt(), background)
                eyeHighlightInk = readableInk(Color.WHITE, faceInk)
            }
            bodyOutline = value.bodyOutline()
            field = value
            invalidate()
        }
    var incomingCall = false
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }

    var chargingLight = false
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }

    var powerRing: ChargeRing? = null
        set(value) {
            if (field == value) return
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
        if (!incomingCall && appearance.chargingEnergyRing) powerRing?.let {
            drawPowerRing(canvas, size, it, t, noMotion || power.isPowerSaveMode)
        }
        val tf = petTransform(if (incomingCall) PetMotion.BOUNCE else appearance.motion, t, noMotion)
        canvas.save()
        canvas.translate(width / 2f, height / 2f)
        canvas.scale(size * tf.sx * (1f + pulse * .06f), size * tf.sy * (1f - pulse * .04f))
        canvas.translate(-50f + tf.x, -50f + tf.y - pulse * 5f)
        val shape = appearance.shape.path
        val material = appearance.mochiMaterial
        if (appearance.backShadow && material == MochiMaterial.THEME) {
            // Centered silhouette glow, not a cast shadow underneath.
            for (i in 3 downTo 1) {
                stroke.strokeWidth = i * 3f
                stroke.color = Color.argb(23, 22, 17, 33)
                canvas.drawPath(shape, stroke)
            }
        }
        val allowLightMotion = !noMotion && !power.isPowerSaveMode
        if (material != MochiMaterial.THEME) {
            mochiArt.draw(canvas, shape, material, t, allowLightMotion)
        } else {
            drawThemedBody(canvas, shape, t, allowLightMotion)
        }
        bodyOutline?.let {
            if (material == MochiMaterial.COMIC && appearance.outline == null) mochiArt.drawnOutline(canvas, shape, it)
            else {
                stroke.color = it.color
                stroke.strokeWidth = it.width
                canvas.drawPath(shape, stroke)
            }
        }
        drawFace(canvas, shape, now, t, pulse, noMotion)
        canvas.restore()
        if (!noMotion && isShown && windowVisibility == VISIBLE) {
            if (pulse > 0f && !power.isPowerSaveMode) postInvalidateOnAnimation()
            else postInvalidateDelayed(if (power.isPowerSaveMode) 84L else 33L)
        }
    }

    private fun drawThemedBody(canvas: Canvas, shape: Path, t: Float, allowLightMotion: Boolean) {
        val lightEffect = lightMotion
        lighting.drawHalo(canvas, shape, lightEffect?.haloOpacity(t, allowLightMotion) ?: 1f,
            lightEffect?.haloColour(t, allowLightMotion) ?: 0)
        val theme = appearance.body
        fill.color = theme.body.toInt()
        val bodyShader = if (lighting.matte) null else if (theme.glass > 0f && canvas.isHardwareAccelerated) {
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
        lighting.drawLight(canvas, shape)
        lightEffect?.draw(canvas, shape, t, allowLightMotion, chargingLight && !incomingCall)
        canvas.save()
        canvas.clipPath(shape)
        bodyDetail.draw(canvas, 100f, 100f, matte = lighting.matte)
        canvas.restore()
    }

    private fun drawFace(canvas: Canvas, shape: Path, now: Long, t: Float, pulse: Float, noMotion: Boolean) {
        val faceOffset = when (appearance.shape) {
            PetShape.BUNNY -> 9f
            PetShape.WATER_DROP -> 5f
            PetShape.MOCHI -> 2f
            else -> 0f
        }
        canvas.save()
        canvas.clipPath(shape)
        canvas.translate(0f, faceOffset)
        val eyeFrame = chooseEyeFrame(appearance.expression, appearance.autoExpressions, noMotion,
            reaction, pulse > .28f, now - idleSince)
        drawCheeks(canvas)
        drawMouth(canvas, eyeFrame.current, faceInk)
        val previous = eyeFrame.previous
        if (previous != null && previous != eyeFrame.current) {
            val incoming = (eyeFrame.mix * 255).toInt().coerceIn(0, 255)
            drawEyeLayer(canvas, previous, faceInk, t, 255 - incoming)
            drawEyeLayer(canvas, eyeFrame.current, faceInk, t, incoming)
        } else drawEyes(canvas, eyeFrame.current, faceInk, t)
        canvas.restore()
    }

    private fun drawPowerRing(canvas: Canvas, scale: Float, state: ChargeRing, time: Float, still: Boolean) {
        val cx = width / 2f
        val cy = height / 2f
        val radius = scale * 50f
        val pulse = if (state.charging && !still) (.5f + .5f * sin(time * 3f)) else .5f
        val sweep = state.percent.coerceIn(0, 100) * 3.6f
        energyStroke.color = 0x991C1621.toInt()
        energyStroke.strokeWidth = scale * 4.5f
        canvas.drawCircle(cx, cy, radius, energyStroke)
        if (sweep <= 0f) return
        energyStroke.color = energyColor
        energyStroke.alpha = (217 + pulse * 38).toInt()
        energyStroke.strokeWidth = scale * (2.2f + .8f * pulse)
        canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius, -90f, sweep, false, energyStroke)
    }

    private fun drawEyeLayer(canvas: Canvas, eye: PetEye, ink: Int, t: Float, alpha: Int) {
        if (alpha == 0) return
        val n = canvas.saveLayerAlpha(0f, 16f, 100f, 72f, alpha)
        drawEyes(canvas, eye, ink, t)
        canvas.restoreToCount(n)
    }

    private fun drawCheeks(canvas: Canvas) {
        if (!appearance.cheekBlush || appearance.blushIntensity == 0) return
        val size = appearance.cheekSizePercent.coerceIn(CheekSizeRange) / 100f
        if (appearance.mochiMaterial == MochiMaterial.LIQUID) {
            mochiArt.cheeks(canvas, size, appearance.blushIntensity)
            return
        }
        val color = when (if (appearance.mochiMaterial == MochiMaterial.COMIC) PetTheme.PAPER else appearance.eyes ?: appearance.body) {
            PetTheme.PAPER -> 0x65D79297
            PetTheme.PASTEL -> 0x96E69BA8.toInt()
            PetTheme.ANIME -> 0xA0E581A8.toInt()
            else -> 0x83E69BA8.toInt()
        }
        fill.color = color
        fill.alpha = scaledBlushAlpha(Color.alpha(color), appearance.blushIntensity)
        oval(canvas, 25f, 58f, 6.5f * size, 3.5f * size)
        oval(canvas, 75f, 58f, 6.5f * size, 3.5f * size)
    }

    private fun drawMouth(canvas: Canvas, eye: PetEye, ink: Int) {
        stroke.strokeWidth = 2.6f
        stroke.color = ink
        motif.rewind()
        motif.moveTo(43f, 63f)
        if (appearance.mochiMaterial != MochiMaterial.THEME && eye != PetEye.SAD) {
            motif.cubicTo(44f, 68.5f, 48.9f, 69f, 50f, 64f)
            motif.cubicTo(51.1f, 69f, 56f, 68.5f, 57f, 63f)
        } else motif.quadTo(50f, if (eye == PetEye.SAD) 59f else 71f, 57f, 63f)
        canvas.drawPath(motif, stroke)
    }

    private fun drawEyes(canvas: Canvas, eye: PetEye, ink: Int, t: Float) {
        stroke.strokeWidth = 2.8f
        stroke.color = ink
        val faceTheme = appearance.eyes ?: appearance.body
        val style = appearance.eyeStyle
        val sparkle = style == PetEyeStyle.KAWAII_SPARKLE
        val scale = appearance.eyeSizePercent.coerceIn(EyeSizeRange) / 100f
        if (eye == PetEye.SCAN) {
            val n = canvas.save()
            canvas.scale(scale, scale, 50f, 43f)
            fill.color = 0xFF211D27.toInt()
            val scanSpacing = (appearance.eyeSpacingPercent.coerceIn(EyeSpacingRange) / 100f) * 12.5f
            canvas.drawRoundRect(50f - scanSpacing - 10.5f, 33f, 50f + scanSpacing + 10.5f, 53f, 7f, 7f, fill)
            fill.color = 0xFF8BE7CA.toInt()
            val y = 41f + 3f * sin(t * 3f)
            canvas.drawRoundRect(44.5f - scanSpacing, y, 55.5f - scanSpacing, y + 3f, 2f, 2f, fill)
            canvas.drawRoundRect(44.5f + scanSpacing, y, 55.5f + scanSpacing, y + 3f, 2f, 2f, fill)
            canvas.restoreToCount(n)
            return
        }
        for (i in 0..1) {
            val x = eyeCenterX(i, appearance.eyeSpacingPercent, style)
            val y = 44f
            val frame = canvas.save()
            canvas.scale(scale, scale, x, y)
            val blink = if ((t + .4f) % 4.2f > 4.02f) 1.3f else 7.8f
            fill.color = ink
            motif.rewind()
            when (eye) {
                PetEye.BLINK -> when {
                    sparkle -> styledOval(canvas, x, y, 6.0f, if (blink < 2f) blink else 9.8f, true)
                    faceTheme == PetTheme.NOTHING -> if (blink < 2f) {
                        for (col in -1..1) canvas.drawCircle(x + col * 3.3f, y, 1.1f, fill)
                    } else {
                        for (row in -2..2) for (col in -1..1) {
                            if (kotlin.math.abs(row) == 2 && col != 0) continue
                            canvas.drawCircle(x + col * 3.3f, y + row * 3.3f, 1.05f, fill)
                        }
                    }
                    faceTheme == PetTheme.ANIME -> if (blink < 2f) oval(canvas, x, y, 5.4f, blink) else {
                        oval(canvas, x, y, 6.5f, 9.7f)
                        fill.color = eyeHighlightInk
                        canvas.drawCircle(x - 1.8f, y - 3.4f, 2.0f, fill)
                        canvas.drawCircle(x + 2.0f, y + 2.3f, .85f, fill)
                    }
                    else -> oval(canvas, x, y, 4.6f, blink)
                }
                PetEye.CURIOUS -> styledOval(canvas, x + sin(t * 2.5f) * 2.5f, y - 1f,
                    if (sparkle) 5.4f else 4.8f, if (i == 0) 8.5f else 6.5f, sparkle)
                PetEye.SURPRISE -> styledOval(canvas, x, y - 2f, 6.3f, 10.5f, sparkle)
                PetEye.HAPPY, PetEye.SLEEPY, PetEye.WINK -> {
                    if (eye == PetEye.WINK && i == 1) styledOval(canvas, x, y, 5f, 7.5f, sparkle)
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
            canvas.restoreToCount(frame)
        }
    }

    private fun styledOval(canvas: Canvas, x: Float, y: Float, a: Float, b: Float, sparkle: Boolean) {
        oval(canvas, x, y, a, b)
        if (!sparkle || b < 3f) return
        fill.color = eyeHighlightInk
        canvas.drawCircle(x - a * .32f, y - b * .36f, min(a * .40f, b * .32f), fill)
        canvas.drawCircle(x + a * .41f, y + b * .36f, min(a * .23f, b * .18f), fill)
    }

    private fun oval(canvas: Canvas, x: Float, y: Float, a: Float, b: Float) =
        canvas.drawOval(x - a, y - b, x + a, y + b, fill)
}
