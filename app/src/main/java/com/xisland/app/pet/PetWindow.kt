package com.xisland.app.pet

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.hardware.display.DisplayManager
import android.os.SystemClock
import android.text.TextUtils
import android.view.Display
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowInsets
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.ViewCompat
import com.xisland.app.alerts.AlertDiagnostics
import com.xisland.app.alerts.PetAlert
import com.xisland.app.alerts.PetAlertFeed
import com.xisland.app.alerts.PetPopupWindow
import com.xisland.app.alerts.ScreenBox
import com.xisland.app.alerts.SelectedAlertReport
import com.xisland.app.core.ClockKind
import com.xisland.app.core.IslandStore
import com.xisland.app.core.PowerPhase
import com.xisland.app.core.clockLabel
import com.xisland.app.overlay.IslandSnapshot
import com.xisland.app.overlay.TileAction
import java.util.function.Consumer
import kotlin.math.abs
import kotlin.math.roundToInt

internal class PetWindow(
    private val context: Context,
    private val command: (TileAction) -> Unit,
    private val onFailure: () -> Unit
) {
    private val display = requireNotNull(context.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY))
    private val wc = context.createDisplayContext(display).createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
    private val wm = wc.getSystemService(WindowManager::class.java)
    private fun dp(n: Int) = (n * wc.resources.displayMetrics.density).roundToInt()
    private var attached = false
    private var suspended = false
    private var edit = false
    private var expanded = false
    private var page = 0
    private var geometryWide: Boolean? = null
    private var editPoint: PetPoint? = null
    private var shownPoint = PetPoint(0, 0)
    private var panelBox: ScreenBox? = null
    private var snap = IslandSnapshot()
    private var alert: PetAlert? = null
    private val popup = PetPopupWindow(wc)
    private var progress = 0f
    private var supportsBlur = wm.isCrossWindowBlurEnabled
    private val blurChanged = Consumer<Boolean> { enabled -> supportsBlur = enabled; drawTransition() }
    private var transition: ValueAnimator? = null

    private val root = object : FrameLayout(wc) {
        private var xStart = 0f
        private var yStart = 0f
        private var watchingPanel = false
        private var swiped = false
        override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
            if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
                xStart = ev.x; yStart = ev.y
                watchingPanel = expanded && ev.x >= panel.left && ev.x <= panel.right &&
                    ev.y >= panel.top && ev.y <= panel.bottom
                swiped = false
            } else if (ev.actionMasked == MotionEvent.ACTION_MOVE && watchingPanel && !swiped) {
                val dx = ev.x - xStart
                if (abs(dx) > dp(40) && abs(dx) > abs(ev.y - yStart) * 1.5f) {
                    val cancel = MotionEvent.obtain(ev).apply { action = MotionEvent.ACTION_CANCEL }
                    super.dispatchTouchEvent(cancel)
                    cancel.recycle()
                    swiped = true
                    if (active) {
                        page = 1 - page
                        populatePanel()
                    }
                }
            }
            return swiped || super.dispatchTouchEvent(ev)
        }
    }
    private val backdrop = View(wc).apply {
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        setOnClickListener {
            when (outsideGesture(edit, expanded)) {
                PetGesture.SAVE -> finishEditing()
                PetGesture.MINIMIZE -> setExpanded(false)
                else -> Unit
            }
        }
        visibility = View.GONE
    }
    private val card = LinearLayout(wc).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), dp(8), dp(12), dp(8))
    }
    private val panel = ScrollView(wc).apply {
        addView(card)
        isFillViewport = true
        visibility = View.GONE
        isClickable = true
    }
    private val petBox = object : FrameLayout(wc) {
        override fun performClick(): Boolean {
            super.performClick()
            if (expanded) setExpanded(false) else if (!edit) singleTap()
            return true
        }
    }.apply {
        isClickable = true
        contentDescription = "X-ISLAND pet"
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
    }
    private val pet = PetCanvas(wc).apply { importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }
    private val badge = TextView(wc).apply {
        gravity = Gravity.CENTER
        textSize = 10f
        isSingleLine = true
        ellipsize = TextUtils.TruncateAt.END
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
    private var badgeTheme: PetTheme? = null
    private var quickGlass: QuickGlassDrawable? = null
    private var clockLine: TextView? = null
    private var batteryLine: TextView? = null
    private var batteryLevel: TextView? = null
    private var clockToggle: Button? = null
    private val active: Boolean get() = snap.clock != null || snap.power.connected

    private val baseFlags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
    private val window = WindowManager.LayoutParams(1, 1, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        baseFlags, PixelFormat.TRANSLUCENT).apply {
        gravity = Gravity.TOP or Gravity.LEFT
        layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        setFitInsetsTypes(0)
        title = "X-ISLAND pet"
    }
    var appearance = PetAppearance()
        set(value) {
            field = value
            pet.appearance = value
            if (attached) {
                updateBadge()
                if (expanded) populatePanel()
                relayout()
                drawTransition()
            }
        }

    private val touchSlop = ViewConfiguration.get(wc).scaledTouchSlop
    private var downAt = PetPoint(0, 0)
    private var dragFrom = PetPoint(0, 0)
    private var moved = false
    private var holding = false
    private var taps = 0
    private val resolveTaps = Runnable {
        val result = settledTaps(taps, edit, expanded)
        taps = 0
        when (result) {
            PetGesture.SINGLE -> petBox.performClick()
            PetGesture.DOUBLE -> doubleTap()
            PetGesture.TRIPLE -> startEditing()
            else -> Unit
        }
    }
    private val hold = Runnable {
        if (!moved && !edit && !expanded) {
            holding = true
            taps = 0
            root.removeCallbacks(resolveTaps)
            openPanel()
        }
    }

    init {
        root.addView(backdrop, FrameLayout.LayoutParams(-1, -1))
        root.addView(panel)
        root.addView(petBox)
        petBox.addView(pet, FrameLayout.LayoutParams(-1, dp(appearance.sizeDp)))
        petBox.addView(badge, FrameLayout.LayoutParams(-1, dp(18), Gravity.BOTTOM))
        petBox.setOnTouchListener { _, e -> touch(e) }
        petBox.setOnLongClickListener { if (edit || expanded) false else { openPanel(); true } }
        ViewCompat.addAccessibilityAction(petBox, "Edit pet position") { _, _ -> startEditing(); true }
        ViewCompat.addAccessibilityAction(petBox, "Save pet position") { _, _ ->
            if (edit) { finishEditing(); true } else false
        }
    }

    fun show() {
        if (attached && suspended) {
            suspended = false
            relayout()
            if (!attached) return
            drawTransition()
            if (!attached) return
            root.visibility = View.VISIBLE
            pet.invalidate()
            refreshPopup()
            return
        }
        if (attached) { relayout(); return }
        try {
            suspended = false
            root.visibility = View.VISIBLE
            relayout()
            wm.addView(root, window)
            attached = true
            wm.addCrossWindowBlurEnabledListener(wc.mainExecutor, blurChanged)
            updateBadge()
            refreshPopup()
        } catch (_: RuntimeException) {
            hide()
            onFailure()
        }
    }

    fun suspendForLock() {
        if (!attached || suspended) return
        suspended = true
        root.visibility = View.INVISIBLE
        popup.hide()
        resetInteraction()
        updateBadge()
        relayout()
        drawTransition()
    }

    private fun resetInteraction() {
        transition?.cancel()
        transition = null
        root.removeCallbacks(hold)
        root.removeCallbacks(resolveTaps)
        taps = 0
        edit = false; expanded = false; editPoint = null; progress = 0f
        panel.visibility = View.GONE; backdrop.visibility = View.GONE
    }

    fun hide() {
        popup.hide()
        resetInteraction()
        suspended = false
        if (!attached) return
        attached = false
        wm.removeCrossWindowBlurEnabledListener(blurChanged)
        runCatching { wm.removeViewImmediate(root) }
    }

    fun render(snapshot: IslandSnapshot) {
        val changed = snap.clock != snapshot.clock || snap.power.connected != snapshot.power.connected
        val batteryChanged = snap.power != snapshot.power
        val completed = snap.clock?.done(snap.now) != true && snapshot.clock?.done(snapshot.now) == true
        snap = snapshot
        if (changed || completed || batteryChanged) updateReaction()
        if (!attached) return
        updateBadge()
        if (expanded && changed) populatePanel()
        updateReadouts()
    }

    fun preview(value: PetAlert?) {
        alert = value
        updateReaction()
        refreshPopup()
    }

    private fun updateReaction() {
        pet.incomingCall = alert?.isIncomingCall == true
        val phase = snap.power.phase
        pet.chargingLight = phase == PowerPhase.CHARGING
        val powering = phase == PowerPhase.CHARGING || phase == PowerPhase.FULL
        val percent = snap.power.percent
        pet.powerRing = if (powering && percent != null) ChargeRing(percent, phase == PowerPhase.CHARGING) else null
        pet.reaction = activityEyes(alert != null, powering, percent ?: -1, snap.clock?.done(snap.now) == true)
    }

    private fun refreshPopup() {
        val value = alert
        if (value == null || !attached || suspended || edit || root.visibility != View.VISIBLE) {
            popup.hide()
            return
        }
        val g = geometry()
        val showing = popup.show(value, ScreenBox(g.left, g.top, g.right, g.bottom),
            ScreenBox(shownPoint.x, shownPoint.y, shownPoint.x + g.petW, shownPoint.y + g.petH),
            appearance.bubbleTheme, appearance.reduceMotion, panelBox)
        if (showing) AlertDiagnostics.popupAdded(value.testTag)
        SelectedAlertReport.popupResult(value, showing)
    }

    private fun updateBadge() {
        val clock = snap.clock
        val label = when {
            edit -> "Drag to move"
            clock != null -> clockLabel(clock.kind, clock.milliseconds(snap.now))
            snap.power.connected -> snap.power.percent?.let { "${snap.power.phase.badgeLabel} ${it}%" }
                ?: snap.power.phase.badgeLabel
            else -> ""
        }
        if (badge.text.toString() != label) badge.text = label
        badge.visibility = if (label.isBlank()) View.GONE else View.VISIBLE
        if (badgeTheme != appearance.panel) {
            badgeTheme = appearance.panel
            badge.setTextColor(appearance.panel.panelInk.toInt())
            badge.background = rounded(appearance.panel.panel, 9)
        }
        val description = if (label.isEmpty()) "X-ISLAND pet" else "X-ISLAND pet, $label"
        if (petBox.contentDescription != description) petBox.contentDescription = description
    }

    private fun touch(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                root.removeCallbacks(resolveTaps)
                downAt = PetPoint(e.rawX.roundToInt(), e.rawY.roundToInt())
                dragFrom = shownPoint
                moved = false; holding = false
                if (!edit && !expanded) root.postDelayed(hold, ViewConfiguration.getLongPressTimeout().toLong())
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = e.rawX.roundToInt() - downAt.x
                val dy = e.rawY.roundToInt() - downAt.y
                if (abs(dx) > touchSlop || abs(dy) > touchSlop) {
                    moved = true
                    root.removeCallbacks(hold)
                }
                if (edit && moved) {
                    editPoint = PetPoint(dragFrom.x + dx, dragFrom.y + dy)
                    relayout()
                }
            }
            MotionEvent.ACTION_UP -> {
                root.removeCallbacks(hold)
                if (!holding && !moved && !edit) {
                    if (expanded) setExpanded(false)
                    else {
                        taps++
                        if (taps == 3) resolveTaps.run()
                        else root.postDelayed(resolveTaps, ViewConfiguration.getDoubleTapTimeout().toLong())
                    }
                } else taps = 0
            }
            MotionEvent.ACTION_CANCEL -> {
                root.removeCallbacks(hold)
                root.removeCallbacks(resolveTaps)
                taps = 0
            }
        }
        return true
    }

    private fun singleTap() {
        pet.tapReaction()
        alert?.let { PetAlertFeed.dismiss(it.key); return }
        val clock = snap.clock
        when {
            clock?.done(snap.now) == true -> IslandStore.clearClock()
            clock != null -> IslandStore.toggleClock()
            snap.power.connected -> openPanel()
        }
    }

    private fun doubleTap() {
        pet.tapReaction()
        when (appearance.shortcut) {
            PetShortcut.SETTINGS -> command(TileAction.SETTINGS)
            PetShortcut.TIMER -> command(TileAction.TIMER)
            PetShortcut.TORCH -> command(TileAction.FLASHLIGHT)
            PetShortcut.NONE -> Unit
        }
    }

    private fun startEditing() {
        if (edit || expanded || !attached) return
        edit = true
        editPoint = shownPoint
        petBox.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        updateBadge()
        relayout()
        drawTransition()
    }

    private fun finishEditing() {
        val g = geometry()
        PetSettings.saveAnchor(context, g.wide, g.area.anchor(shownPoint))
        edit = false
        editPoint = null
        updateBadge()
        relayout()
        drawTransition()
    }

    private fun openPanel() {
        petBox.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        page = if (active) 0 else 1
        setExpanded(true)
    }

    private fun setExpanded(open: Boolean) {
        if (!attached || open == expanded) return
        transition?.cancel()
        expanded = open
        if (open) {
            populatePanel()
            panel.visibility = View.VISIBLE
        }
        relayout()
        val from = progress
        val to = if (open) 1f else 0f
        if (appearance.reduceMotion || !ValueAnimator.areAnimatorsEnabled()) {
            progress = to
            if (!open) panel.visibility = View.GONE
            relayout()
            drawTransition()
            return
        }
        transition = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = if (open) 350 else 235
            interpolator = LinearInterpolator()
            addUpdateListener {
                progress = from + (to - from) * springFraction(it.animatedValue as Float)
                drawTransition()
            }
            addListener(object : AnimatorListenerAdapter() {
                private var cancelled = false
                override fun onAnimationCancel(animation: Animator) { cancelled = true }
                override fun onAnimationEnd(animation: Animator) {
                    if (cancelled) return
                    progress = to
                    if (!expanded) panel.visibility = View.GONE
                    relayout()
                    drawTransition()
                }
            })
            start()
        }
    }

    private fun drawTransition() {
        val mask = progress.coerceIn(0f, 1f)
        val clear = quickGlass
        val blurred = clear == null && appearance.blurBehind && supportsBlur && mask > 0f
        backdrop.visibility = if (edit || expanded || mask > 0f) View.VISIBLE else View.GONE
        val dim = when {
            edit -> 36f
            clear != null -> 0f
            blurred -> mask * 39f
            else -> mask * 122f
        }
        backdrop.setBackgroundColor(dim.roundToInt() shl 24)
        clear?.level = (mask * 10000).roundToInt()
        val flags = baseFlags or when {
            suspended -> WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            blurred -> WindowManager.LayoutParams.FLAG_BLUR_BEHIND
            else -> 0
        }
        val radius = if (blurred) (dp(28) * mask).roundToInt() else 0
        if (flags != window.flags || radius != window.blurBehindRadius) {
            window.flags = flags
            window.blurBehindRadius = radius
            updateWindow()
        }
        panel.alpha = mask
        panel.scaleX = .90f + .10f * progress
        panel.scaleY = .78f + .22f * progress
        panel.pivotY = 0f
        panel.translationY = dp(8) * (1f - progress)
    }

    private data class Geometry(val width: Int, val height: Int, val wide: Boolean, val area: PetArea,
        val petW: Int, val petH: Int, val left: Int, val top: Int, val right: Int, val bottom: Int)
    private fun geometry(): Geometry {
        val metrics = wm.currentWindowMetrics
        val w = metrics.bounds.width()
        val h = metrics.bounds.height()
        val inset = metrics.windowInsets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
        val left = inset.left + dp(6)
        val right = (w - inset.right - dp(6)).coerceAtLeast(left + 1)
        val top = inset.top + dp(4)
        val bottom = (h - inset.bottom - dp(6)).coerceAtLeast(top + 1)
        val pw = dp(appearance.sizeDp + 14).coerceAtMost(right - left)
        val ph = dp(appearance.sizeDp + 18).coerceAtMost(bottom - top)
        return Geometry(w, h, w > h, PetArea(left, top, right - pw, bottom - ph), pw, ph, left, top, right, bottom)
    }

    private fun relayout() {
        val g = geometry()
        if (geometryWide != null && geometryWide != g.wide && edit) {
            edit = false; editPoint = null; updateBadge(); drawTransition()
        }
        val rotated = geometryWide != null && geometryWide != g.wide
        geometryWide = g.wide
        if (rotated && expanded) populatePanel()
        val fixed = g.area.locate(PetSettings.anchor(context, g.wide))
        var point = editPoint?.let { g.area.clamp(it.x, it.y) } ?: fixed
        val full = edit || expanded || panel.visibility == View.VISIBLE
        val panelWidth = minOf(g.right - g.left, dp(if (g.wide) 310 else 350))
        val canSide = g.wide && maxOf(g.right - point.x - g.petW, point.x - g.left) >= panelWidth + dp(6)
        val oldPanelHeight = if (canSide) g.bottom - g.top else g.bottom - g.top - g.petH - dp(6)
        val panelHeight = minOf(dp(238), oldPanelHeight.coerceAtLeast(1))
        if (full && panel.visibility == View.VISIBLE && !canSide) {
            point = point.copy(y = point.y.coerceAtMost((g.bottom - panelHeight - g.petH - dp(6)).coerceAtLeast(g.top)))
        }
        shownPoint = point
        place(petBox, if (full) point.x else 0, if (full) point.y else 0, g.petW, g.petH)
        val bodyParams = pet.layoutParams
        if (bodyParams.height != dp(appearance.sizeDp)) {
            bodyParams.height = dp(appearance.sizeDp)
            pet.layoutParams = bodyParams
        }
        if (full && panel.visibility == View.VISIBLE) {
            val x = if (canSide) {
                if (g.right - point.x - g.petW >= panelWidth + dp(6)) point.x + g.petW + dp(6)
                else point.x - panelWidth - dp(6)
            } else (point.x + g.petW / 2 - panelWidth / 2).coerceIn(g.left, g.right - panelWidth)
            val y = if (canSide) point.y.coerceIn(g.top, g.bottom - panelHeight) else point.y + g.petH + dp(6)
            place(panel, x, y, panelWidth, panelHeight)
            panelBox = ScreenBox(x, y, x + panelWidth, y + panelHeight)
        } else {
            panelBox = null
        }
        val x = if (full) 0 else point.x
        val y = if (full) 0 else point.y
        val w = if (full) -1 else g.petW
        val h = if (full) -1 else g.petH
        if (window.x != x || window.y != y || window.width != w || window.height != h) {
            window.x = x; window.y = y; window.width = w; window.height = h
            updateWindow()
        }
        if (alert != null) refreshPopup()
    }

    private fun place(view: View, x: Int, y: Int, w: Int, h: Int) {
        val p = view.layoutParams as? FrameLayout.LayoutParams
        if (p?.leftMargin == x && p.topMargin == y && p.width == w && p.height == h) return
        view.layoutParams = FrameLayout.LayoutParams(w, h, Gravity.TOP or Gravity.LEFT).apply {
            leftMargin = x; topMargin = y
        }
    }

    private fun updateWindow() {
        if (!attached) return
        try { wm.updateViewLayout(root, window) }
        catch (_: RuntimeException) { hide(); onFailure() }
    }

    private fun rounded(color: Long, round: Int) = GradientDrawable().apply {
        setColor(color.toInt())
        cornerRadius = dp(round).toFloat()
    }

    private fun label(text: String, sp: Float) = TextView(wc).apply {
        this.text = text
        textSize = sp
        setTextColor(appearance.panel.panelInk.toInt())
        setPadding(dp(4), dp(6), dp(4), dp(6))
    }

    private fun button(text: String, run: () -> Unit): Button {
        val theme = appearance.tiles ?: appearance.panel
        return Button(wc).apply {
            this.text = text
            isAllCaps = false
            textSize = 12f
            minHeight = dp(42); minimumHeight = dp(42)
            setPadding(dp(3), 0, dp(3), 0)
            setTextColor(theme.tileInk)
            background = PetSurfaceDrawable(wc, theme, 14, tile = true)
            setOnClickListener { run() }
        }
    }

    private fun row(vararg elements: View) {
        card.addView(LinearLayout(wc).apply {
            orientation = LinearLayout.HORIZONTAL
            for (element in elements) addView(element, LinearLayout.LayoutParams(0, dp(42), 1f).apply {
                setMargins(dp(3), dp(3), dp(3), dp(3))
            })
        })
    }

    private fun quickTile(
        glyph: QuickGlyph,
        caption: String,
        spoken: String,
        glass: Boolean = false,
        click: () -> Unit
    ): View {
        val theme = appearance.tiles ?: appearance.panel
        val ink = if (glass) 0xFFFDFDFF.toInt() else theme.tileInk
        val showLabels = appearance.quickTileLabels
        val symbolSize = dp(if (showLabels) 25 else 28)
        return object : LinearLayout(wc) {
            override fun getAccessibilityClassName(): CharSequence = Button::class.java.name
        }.apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isFocusable = true
            contentDescription = spoken
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            val surface = if (glass) QuickGlassDrawable(wc, 21, tint = false)
                else PetSurfaceDrawable(wc, theme, 16, tile = true)
            background = RippleDrawable(ColorStateList.valueOf((ink and 0xFFFFFF) or 0x24000000),
                surface, if (glass) rounded(0xFFFFFFFF, 21) else null)
            addView(QuickPanelIcon(wc, glyph, ink, outlined = glass), LinearLayout.LayoutParams(symbolSize, symbolSize))
            if (showLabels) {
                addView(TextView(wc).apply {
                    text = caption
                    textSize = 11f
                    setTextColor(ink)
                    if (glass) setShadowLayer(dp(2).toFloat(), 0f, 0f, 0xEE191A21.toInt())
                    gravity = Gravity.CENTER
                    isSingleLine = true
                    ellipsize = TextUtils.TruncateAt.END
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                    setPadding(dp(3), dp(3), dp(3), 0)
                }, LinearLayout.LayoutParams(-1, -2))
            }
            setOnClickListener { click() }
        }
    }

    private fun quickWidth(): Int {
        val g = geometry()
        return minOf(g.right - g.left, dp(if (g.wide) 310 else 350)) - dp(24)
    }

    private fun quickGrid(
        host: LinearLayout,
        specs: List<QuickTileSpec>,
        available: Int,
        glass: Boolean = false
    ) {
        val display = wc.resources.displayMetrics
        val fontScale = wc.resources.configuration.fontScale
        val columns = quickTileColumns(available / display.density, fontScale, appearance.quickTileLabels)
            .coerceAtMost(if (glass) 2 else 4)
        val tileHeight = dp(if (!appearance.quickTileLabels) 57 else if (fontScale >= 1.5f) 74 else 63)
        for (group in specs.chunked(columns)) {
            val gridRow = LinearLayout(wc).apply { orientation = LinearLayout.HORIZONTAL }
            for (i in 0 until columns) {
                val spec = group.getOrNull(i)
                val tile = if (spec == null) View(wc) else quickTile(spec.glyph, spec.caption, spec.spoken, glass) {
                    command(spec.action)
                    if (spec.action == TileAction.TIMER || spec.action == TileAction.STOPWATCH) {
                        page = 0
                        populatePanel()
                    } else setExpanded(false)
                }
                gridRow.addView(tile, LinearLayout.LayoutParams(0, tileHeight, 1f).apply {
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                })
            }
            host.addView(gridRow)
        }
    }

    private fun glassLabel(text: String, sp: Float) = label(text, sp).apply {
        setTextColor(0xFFFDFDFF.toInt())
        setShadowLayer(dp(2).toFloat(), 0f, 0f, 0xEE191A21.toInt())
        setPadding(dp(7), dp(4), dp(7), dp(3))
        ViewCompat.setAccessibilityHeading(this, true)
    }

    private fun groupedGlassControls() {
        val available = quickWidth()
        val fontScale = wc.resources.configuration.fontScale
        val halfWidth = available / 2 - dp(14)
        val twoAcross = available >= dp(278) && quickTileColumns(
            halfWidth / wc.resources.displayMetrics.density, fontScale, appearance.quickTileLabels
        ) >= 2
        val row = LinearLayout(wc).apply { orientation = if (twoAcross) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL }
        val deviceActions = setOf(TileAction.INTERNET, TileAction.BLUETOOTH, TileAction.DISPLAY, TileAction.VOLUME)
        val (device, tools) = quickTiles.partition { it.action in deviceActions }
        val groupWidth = (if (twoAcross) available / 2 else available) - dp(14)
        for ((title, specs) in listOf("Device" to device, "Pet tools" to tools)) {
            val module = LinearLayout(wc).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(4), dp(2), dp(4), dp(4))
                background = QuickGlassDrawable(wc, 24, tint = false)
                addView(glassLabel(title, 12f))
            }
            quickGrid(module, specs, groupWidth, glass = true)
            row.addView(module, (
                if (twoAcross) LinearLayout.LayoutParams(0, -2, 1f)
                else LinearLayout.LayoutParams(-1, -2)
            ).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) })
        }
        card.addView(row)
    }

    private fun populatePanel() {
        card.removeAllViews()
        clockLine = null; batteryLine = null; batteryLevel = null; clockToggle = null
        val activityPage = page == 0 && active
        val useGlass = !activityPage && appearance.quickClearGlass
        quickGlass = if (useGlass) QuickGlassDrawable(wc, 30) else null
        panel.background = quickGlass ?: PetSurfaceDrawable(wc, appearance.panel, 22)
        if (activityPage) {
            val clock = snap.clock
            card.addView(label(if (clock?.kind == ClockKind.TIMER) "Timer" else if (clock != null) "Stopwatch" else "Battery", 17f))
            if (clock != null) {
                clockLine = label("", 29f).also { card.addView(it) }
                clockToggle = button("") { IslandStore.toggleClock() }
                row(checkNotNull(clockToggle), button("Clear") { IslandStore.clearClock(); page = 1; populatePanel() })
            }
            if (snap.power.connected) {
                if (clock == null) batteryLevel = label("", 29f).also { card.addView(it) }
                batteryLine = label("", 14f).also { card.addView(it) }
            }
            row(button("Quick Settings") { page = 1; populatePanel() })
        } else {
            if (useGlass) {
                card.addView(glassLabel("Mini Control Center", 15f))
                groupedGlassControls()
            } else {
                card.addView(label("Mini Quick Settings", 17f))
                quickGrid(card, quickTiles, quickWidth())
            }
            if (active) card.addView(
                quickTile(QuickGlyph.ACTIVITY, "Activity", "Show current activity", useGlass) { page = 0; populatePanel() },
                LinearLayout.LayoutParams(-1, dp(55)).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) }
            )
        }
        panel.scrollTo(0, 0)
        drawTransition()
        updateReadouts()
    }

    private fun updateReadouts() {
        snap.clock?.let { clock ->
            val now = maxOf(snap.now, SystemClock.elapsedRealtime())
            val formatted = clockLabel(clock.kind, clock.milliseconds(now))
            if (clockLine?.text != formatted) clockLine?.text = formatted
            val done = clock.done(now)
            val state = if (done) "Finished" else if (clock.running) "Pause" else "Resume"
            if (clockToggle?.text != state) clockToggle?.text = state
            clockToggle?.isEnabled = !done
        }
        batteryLine?.let { detail ->
            val devicePower = snap.power
            val level = devicePower.percent?.let { "${it}%" }
            val title = batteryLevel
            if (title != null) {
                val readout = level ?: "Battery level unavailable"
                if (title.text != readout) title.text = readout
            }
            val status = "${devicePower.phase.label} · ${devicePower.source.label}"
            val text = if (title == null && level != null) "${level} · ${status}" else status
            if (detail.text != text) detail.text = text
        }
    }
}
