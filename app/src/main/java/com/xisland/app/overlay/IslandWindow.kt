package com.xisland.app.overlay

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.hardware.display.DisplayManager
import android.view.*
import android.view.animation.PathInterpolator
import com.xisland.app.core.*
import kotlin.math.min
import kotlin.math.roundToInt

internal enum class TileAction(val label: String, val symbol: String) {
    INTERNET("Internet", "↗"), BLUETOOTH("Bluetooth", "B"), DISPLAY("Display", "☼"),
    VOLUME("Volume", "◖"), FLASHLIGHT("Torch", "✦"), TIMER("1m timer", "◷"),
    STOPWATCH("Stopwatch", "º"), SETTINGS("Settings", "···")
}

internal data class IslandSnapshot(
    val clock: IslandClock? = null, val now: Long = 0L, val power: DevicePower = DevicePower(),
) {
    // Legacy window remains kept for reference. The active pet uses the richer power state.
    val charging: Boolean get() = power.connected
    val battery: Int get() = power.percent ?: -1
}

internal class IslandWindow(
    context: Context,
    private val openApp: () -> Unit,
    private val runControl: (TileAction) -> Unit,
    private val failed: () -> Unit
) {
    private val display = requireNotNull(context.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY))
    private val windowContext = context.createDisplayContext(display)
        .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
    private val wm = windowContext.getSystemService(WindowManager::class.java)
    private fun dp(v: Int) = (v * windowContext.resources.displayMetrics.density).roundToInt()
    private var attached = false
    private var panel = Panel.COMPACT
    private var lastAnchor = ""
    private var geometry: Frame? = null
    private var animation: ValueAnimator? = null
    private var sample = IslandSnapshot()
    var config = IslandConfig()
        set(value) {
            field = value
            if (attached) {
                animation?.cancel()
                sync(frame(panel))
                view.invalidate()
            }
        }

    private enum class Panel { COMPACT, TOOLS, ACTIVITY }
    private data class Frame(val x: Int, val y: Int, val w: Int, val h: Int)
    private val view = CanvasIsland()
    private val params = WindowManager.LayoutParams(
        0, 0,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.LEFT
        layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        setFitInsetsTypes(0)
        title = "X-ISLAND overlay"
    }

    fun show() {
        if (attached) {
            if (animation?.isRunning != true) sync(frame(panel))
            return
        }
        try {
            panel = Panel.COMPACT
            val initial = frame(panel)
            apply(initial)
            wm.addView(view, params)
            attached = true
            view.post {
                if (attached) sync(frame(panel))
            }
        } catch (_: RuntimeException) {
            failed()
        }
    }

    fun hide() {
        animation?.cancel()
        if (!attached) return
        attached = false
        geometry = null
        runCatching { wm.removeViewImmediate(view) }
    }

    fun render(value: IslandSnapshot) {
        val oldClock = sample.clock
        val previousClock = oldClock != null
        val changed = value != sample
        val contentChanged = oldClock != value.clock || sample.charging != value.charging ||
            sample.battery != value.battery ||
            oldClock?.milliseconds(sample.now)?.div(1000) != value.clock?.milliseconds(value.now)?.div(1000)
        sample = value
        if (!attached) return
        if (panel == Panel.ACTIVITY && value.clock == null && !value.charging) {
            move(Panel.COMPACT)
        } else if (previousClock != (value.clock != null)) {
            if (panel == Panel.TOOLS && value.clock != null) move(Panel.ACTIVITY)
            else if (animation?.isRunning != true) sync(frame(panel))
        }
        if (changed && (contentChanged || value.clock?.running == true)) view.invalidate()
    }

    private fun frame(panel: Panel): Frame {
        val metrics = wm.maximumWindowMetrics
        val width = metrics.bounds.width().coerceAtLeast(dp(100))
        val insets = metrics.windowInsets
        val cutout = (insets.displayCutout ?: view.rootWindowInsets?.displayCutout)?.boundingRects
            ?.filter { it.top < dp(55) && it.height() in 1..dp(100) }
            ?.minByOrNull { kotlin.math.abs(it.centerX() - width / 2) }
        val statusBar = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top
        val cutoutBounds = cutout?.let { Bounds(it.left, it.top, it.right, it.bottom) }
        val compact = compactSizeFor(
            config, windowContext.resources.displayMetrics.density, cutoutBounds,
            hasActivity = sample.clock != null || sample.charging
        )
        val w = (if (panel == Panel.COMPACT) compact.widthPx else min(width - dp(16), dp(344))).coerceIn(1, width)
        val h = when (panel) {
            Panel.COMPACT -> compact.heightPx
            Panel.TOOLS -> dp(194)
            Panel.ACTIVITY -> dp(if (sample.clock != null) 147 else 124)
        }
        val anchor = anchorFor(width, w, compact.heightPx, (statusBar / 2).takeIf { it > 0 } ?: dp(20),
            cutoutBounds, dp(config.xDp), dp(config.yDp))
        val anchorText = if (cutout != null) "Camera cutout found" else "Centered fallback"
        if (lastAnchor != anchorText) {
            lastAnchor = anchorText
            IslandStore.setLocation(anchorText)
        }
        return Frame(anchor.center - w / 2, anchor.top, w, h)
    }

    private fun apply(f: Frame) {
        params.x = f.x
        params.y = f.y
        params.width = f.w
        params.height = f.h
        geometry = f
    }

    private fun sync(f: Frame) {
        if (!attached || f == geometry) return
        apply(f)
        try {
            wm.updateViewLayout(view, params)
        } catch (_: RuntimeException) {
            hide()
            failed()
        }
    }

    private fun move(target: Panel) {
        if (!attached || panel == target) return
        animation?.cancel()
        val from = geometry ?: frame(panel)
        panel = target
        val to = frame(target)
        animation = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 235
            interpolator = PathInterpolator(.18f, .85f, .22f, 1f)
            addUpdateListener {
                val p = it.animatedValue as Float
                fun mix(a: Int, b: Int) = (a + (b - a) * p).roundToInt()
                sync(Frame(mix(from.x, to.x), mix(from.y, to.y), mix(from.w, to.w), mix(from.h, to.h)))
                view.invalidate()
            }
            start()
        }
    }

    private inner class CanvasIsland : View(windowContext) {
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1).toFloat() }
        private val type = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL) }
        private val regions = ArrayList<Pair<RectF, () -> Unit>>()
        private var downX = 0f
        private var downY = 0f
        private val gesture = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent) = true
            override fun onLongPress(e: MotionEvent) {
                if (panel == Panel.COMPACT) {
                    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    move(if (sample.clock != null || sample.charging) Panel.ACTIVITY else Panel.TOOLS)
                }
            }
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                if (panel == Panel.COMPACT) performClick()
                else if (this@IslandWindow.animation?.isRunning != true) {
                    val action = regions.firstOrNull { it.first.contains(e.x, e.y) }?.second
                    if (action != null) action() else if (e.y < dp(38)) move(Panel.COMPACT)
                }
                return true
            }
            override fun onFling(first: MotionEvent?, last: MotionEvent, vx: Float, vy: Float): Boolean {
                val dy = last.y - (first?.y ?: downY)
                if (dy < -dp(12) && panel != Panel.COMPACT) move(Panel.COMPACT)
                if (dy > dp(12) && panel == Panel.COMPACT) move(
                    if (sample.clock != null || sample.charging) Panel.ACTIVITY else Panel.TOOLS)
                return true
            }
        })

        init {
            isClickable = true
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
            contentDescription = "X-ISLAND, tap for app or active timer; hold for island controls"
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                downX = event.x
                downY = event.y
            }
            gesture.onTouchEvent(event)
            return true
        }

        override fun performClick(): Boolean {
            super.performClick()
            if (sample.clock != null || sample.charging) move(Panel.ACTIVITY) else openApp()
            return true
        }

        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            if (width < 6 || height < 6) return
            val w = width.toFloat()
            val h = height.toFloat()
            val theme = config.theme
            val accent = config.accent.toInt()
            val ink = theme.ink.toInt()
            val outline = theme.outline.toInt()
            val surface = theme.surface.toInt()
            val roomy = panel != Panel.COMPACT && h >= dp(99)
            val radius = if (roomy) dp(25).toFloat() else when (config.shape) {
                IslandShape.SOFT -> dp(8).toFloat()
                IslandShape.DROP -> dp(16).toFloat()
                else -> h / 2
            }
            regions.clear()
            fill.color = surface
            fill.shader = if (theme == IslandTheme.GLASS || theme == IslandTheme.LIQUID)
                LinearGradient(0f, 0f, w, h, blend(surface, Color.WHITE, .13f), surface, Shader.TileMode.CLAMP)
                else null
            stroke.color = outline
            val r = RectF(1f, 1f, w - 1, h - 1)
            if (!roomy && config.shape == IslandShape.DOUBLE && sample.clock == null && !sample.charging) {
                val gap = dp(4).toFloat()
                val small = min(h, w * .37f)
                round(c, RectF(1f, 1f, w - small - gap, h - 1), radius, true)
                round(c, RectF(w - small, 1f, w - 1, h - 1), radius, true)
            } else if (!roomy && config.shape == IslandShape.DOTS) {
                val speech = Path().apply {
                    addRoundRect(RectF(1f, 1f, w - 1, h - dp(4)), dp(12).toFloat(), dp(12).toFloat(), Path.Direction.CW)
                    moveTo(w * .22f, h - dp(7))
                    lineTo(w * .27f, h - 1)
                    lineTo(w * .36f, h - dp(7))
                    close()
                    fillType = Path.FillType.WINDING
                }
                c.drawPath(speech, fill)
            } else if (!roomy && config.shape == IslandShape.DROP) {
                val wave = Path().apply {
                    moveTo(r.left, r.centerY())
                    cubicTo(r.left, r.top, w * .18f, r.top, w * .25f, r.top)
                    lineTo(w * .75f, r.top)
                    cubicTo(w * .93f, r.top, r.right, h * .22f, r.right, r.centerY())
                    cubicTo(r.right, h * .81f, w * .83f, r.bottom, w * .71f, r.bottom)
                    quadTo(w / 2, h * .84f, w * .29f, r.bottom)
                    cubicTo(w * .11f, r.bottom, r.left, h * .76f, r.left, r.centerY())
                    close()
                }
                c.drawPath(wave, fill)
                c.drawPath(wave, stroke)
            } else round(c, r, radius, true)
            fill.shader = null

            if (!roomy) {
                drawCompact(c, w, h, ink, accent)
                return
            }
            if (panel == Panel.TOOLS && h > dp(176)) drawTools(c, w, ink, accent, surface)
            if (panel == Panel.ACTIVITY && h > dp(108)) drawActivity(c, w, ink, accent, surface)
        }

        private fun round(c: Canvas, rect: RectF, radius: Float, border: Boolean = false) {
            c.drawRoundRect(rect, radius, radius, fill)
            if (border) c.drawRoundRect(rect, radius, radius, stroke)
        }

        private fun drawCompact(c: Canvas, w: Float, h: Float, ink: Int, accent: Int) {
            val s = sample
            val clock = s.clock
            val centerY = h / 2
            fill.color = accent
            when {
                clock != null -> {
                    val label = if (clock.done(s.now)) "DONE" else clockLabel(clock.kind, clock.milliseconds(s.now))
                    c.drawCircle(dp(13).toFloat(), centerY, dp(2).toFloat(), fill)
                    caption(c, label, w - dp(9), centerY, if (label.length > 5) 8 else 10, ink, Paint.Align.RIGHT)
                }
                s.charging -> {
                    val label = if (s.battery >= 0) "${s.battery}%" else "+"
                    caption(c, "ϟ", dp(14).toFloat(), centerY, 13, accent, Paint.Align.CENTER)
                    caption(c, label, w - dp(10), centerY, 10, ink, Paint.Align.RIGHT)
                }
                config.shape == IslandShape.RING -> {
                    stroke.color = accent
                    c.drawCircle(w / 2, centerY, min(w, h) / 2 - dp(3), stroke)
                }
                config.shape == IslandShape.DOTS -> {
                    for (i in 0..2) c.drawCircle(w - dp(10 + i * 5), centerY, dp(1).toFloat().coerceAtLeast(1f), fill)
                }
                else -> c.drawCircle(w - dp(12), centerY, dp(2).toFloat(), fill)
            }
        }

        private fun drawTools(c: Canvas, w: Float, ink: Int, accent: Int, surface: Int) {
            caption(c, "CONTROLS", dp(17).toFloat(), dp(19).toFloat(), 10, ink)
            caption(c, "×", w - dp(18), dp(19).toFloat(), 17, ink, Paint.Align.RIGHT)
            val margin = dp(10).toFloat()
            val gap = dp(5).toFloat()
            val tileW = (w - 2 * margin - 3 * gap) / 4
            TileAction.entries.forEachIndexed { i, action ->
                val x = margin + (i % 4) * (tileW + gap)
                val y = dp(43 + (i / 4) * 70).toFloat()
                val rect = RectF(x, y, x + tileW, y + dp(65))
                fill.color = blend(surface, ink, .12f)
                round(c, rect, dp(13).toFloat())
                caption(c, action.symbol, rect.centerX(), y + dp(21), 19, accent, Paint.Align.CENTER)
                caption(c, action.label, rect.centerX(), y + dp(47), 9, ink, Paint.Align.CENTER)
                regions.add(rect to {
                    val timer = action == TileAction.TIMER || action == TileAction.STOPWATCH
                    if (!timer) move(Panel.COMPACT)
                    runControl(action)
                })
            }
        }

        private fun drawActivity(c: Canvas, w: Float, ink: Int, accent: Int, surface: Int) {
            val clock = sample.clock
            caption(c, if (clock?.kind == ClockKind.TIMER) "COUNTDOWN" else if (clock != null) "STOPWATCH" else "POWER",
                dp(15).toFloat(), dp(20).toFloat(), 10, ink)
            caption(c, "×", w - dp(16), dp(20).toFloat(), 17, ink, Paint.Align.RIGHT)
            val value = if (clock != null) {
                if (clock.done(sample.now)) "Time’s up" else clockLabel(clock.kind, clock.milliseconds(sample.now))
            } else if (sample.battery >= 0) "${sample.battery}%" else "Charging"
            caption(c, value, w / 2, dp(66).toFloat(), 30, accent, Paint.Align.CENTER)
            if (clock == null) {
                caption(c, "Plugged in", w / 2, dp(100).toFloat(), 12, ink, Paint.Align.CENTER)
                return
            }
            val left = RectF(dp(12).toFloat(), dp(100).toFloat(), w / 2 - dp(3), dp(137).toFloat())
            val right = RectF(w / 2 + dp(3), dp(100).toFloat(), w - dp(12), dp(137).toFloat())
            fill.color = blend(surface, ink, .12f)
            if (!clock.done(sample.now)) {
                round(c, left, dp(12).toFloat())
                caption(c, if (clock.running) "Pause" else "Resume", left.centerX(), left.centerY(), 11, ink, Paint.Align.CENTER)
                regions.add(left to { IslandStore.toggleClock() })
            }
            round(c, right, dp(12).toFloat())
            caption(c, "Clear", right.centerX(), right.centerY(), 11, ink, Paint.Align.CENTER)
            regions.add(right to { IslandStore.clearClock(); move(Panel.COMPACT) })
        }

        private fun caption(c: Canvas, label: String, x: Float, middle: Float, sp: Int, color: Int,
                            align: Paint.Align = Paint.Align.LEFT) {
            type.color = color
            type.textSize = sp * resources.displayMetrics.density
            type.textAlign = align
            c.drawText(label, x, middle - (type.ascent() + type.descent()) / 2f, type)
        }
    }

    private fun blend(base: Int, over: Int, fraction: Float): Int {
        fun channel(a: Int, b: Int) = (a + (b - a) * fraction).roundToInt()
        return Color.rgb(channel(Color.red(base), Color.red(over)),
            channel(Color.green(base), Color.green(over)), channel(Color.blue(base), Color.blue(over)))
    }
}
