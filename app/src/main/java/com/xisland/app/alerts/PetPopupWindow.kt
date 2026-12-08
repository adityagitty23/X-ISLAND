package com.xisland.app.alerts

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.SystemClock
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import com.xisland.app.pet.PetTheme
import kotlin.math.roundToInt

/** Independent, tightly sized window; no fullscreen touch layer for a notification. */
internal class PetPopupWindow(private val context: Context) {
    private val wm = context.getSystemService(WindowManager::class.java)
    private fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
    private var shown: PetAlert? = null
    private var appearance: PetTheme? = null
    private var placement: PopupPlacement? = null
    private var attached = false
    private val title = line(12f, 1, true)
    private val body = line(13f, 2, false)
    private val textColumn = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        addView(title)
        addView(body)
    }
    private val dismiss = line(23f, 1, false).apply {
        text = "×"
        contentDescription = "Dismiss pet popup"
        gravity = Gravity.CENTER
        setOnClickListener { shown?.let { PetAlertFeed.dismiss(it.key) } }
    }
    private val root = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(13), dp(3), dp(2), dp(3))
        addView(textColumn, LinearLayout.LayoutParams(0, -1, 1f))
        addView(dismiss, LinearLayout.LayoutParams(dp(45), -1))
    }
    private val params = WindowManager.LayoutParams(1, 1, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_SECURE,
        PixelFormat.TRANSLUCENT).apply {
        gravity = Gravity.TOP or Gravity.LEFT
        title = "X-ISLAND pet notification"
        layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        setFitInsetsTypes(0)
    }

    fun show(alert: PetAlert, screen: ScreenBox, pet: ScreenBox, theme: PetTheme, reducedMotion: Boolean) {
        if (alert.expiresAt <= SystemClock.uptimeMillis()) { hide(); return }
        val content = listOfNotNull(alert.title, alert.content).joinToString(" · ").ifBlank { "New notification" }
        val destination = positionPopup(screen, pet, dp(275), dp(if (content.length > 54) 82 else 64), dp(5))
            ?: run { hide(); return }
        val changed = shown != alert || appearance != theme
        if (changed) {
            title.text = alert.appLabel
            body.text = content
            title.setTextColor(theme.panelInk.toInt())
            body.setTextColor(theme.panelInk.toInt())
            dismiss.setTextColor(theme.panelInk.toInt())
            root.background = GradientDrawable().apply {
                cornerRadius = dp(21).toFloat()
                setColor(theme.panel.toInt())
                setStroke(dp(1), theme.accent.toInt())
            }
            shown = alert
            appearance = theme
        }
        if (attached && placement == destination) return
        placement = destination
        params.x = destination.x; params.y = destination.y
        params.width = destination.width; params.height = destination.height
        try {
            if (attached) {
                wm.updateViewLayout(root, params)
            } else {
                val animated = !reducedMotion && ValueAnimator.areAnimatorsEnabled()
                root.alpha = if (animated) 0f else 1f
                root.scaleX = if (animated) .91f else 1f
                root.scaleY = if (animated) .84f else 1f
                wm.addView(root, params)
                attached = true
                if (animated) root.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .setDuration(240).setInterpolator(OvershootInterpolator(.95f)).start()
            }
        } catch (_: RuntimeException) {
            // OS-restricted surfaces may reject overlays. The original remains untouched.
            hide()
        }
    }

    fun hide() {
        if (attached) {
            attached = false
            root.animate().cancel()
            runCatching { wm.removeViewImmediate(root) }
        }
        placement = null
        shown = null
    }

    private fun line(sp: Float, count: Int, bold: Boolean) = TextView(context).apply {
        textSize = sp
        maxLines = count
        ellipsize = TextUtils.TruncateAt.END
        if (bold) setTypeface(typeface, Typeface.BOLD)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
    }
}
