package com.xisland.app.alerts

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.SystemClock
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.xisland.app.pet.PetTheme
import com.xisland.app.pet.PetSurfaceDrawable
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
    private val reply = line(12f, 1, true).apply {
        text = "Reply"
        contentDescription = "Reply in WhatsApp"
        gravity = Gravity.CENTER
        visibility = View.GONE
        filterTouchesWhenObscured = true
        setOnClickListener {
            val alert = shown ?: return@setOnClickListener
            if (PetReplyCoordinator.open(context, alert)) PetAlertFeed.dismiss(alert.key)
            else Toast.makeText(context, "Reply isn’t available. Open WhatsApp to respond.", Toast.LENGTH_SHORT).show()
        }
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
        addView(reply, LinearLayout.LayoutParams(dp(54), -1))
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

    fun show(alert: PetAlert, screen: ScreenBox, pet: ScreenBox, theme: PetTheme, reducedMotion: Boolean,
        expandedPanel: ScreenBox? = null): Boolean {
        if (alert.expiresAt <= SystemClock.uptimeMillis()) { hide(); return false }
        val content = listOfNotNull(alert.title, alert.content).joinToString(" · ").ifBlank { "New notification" }
        val wantsReply = alert.replyPostTime != null
        val destination = positionPopup(screen, pet, dp(275), dp(if (content.length > 54) 82 else 64), dp(5), expandedPanel,
            minimumSideWidth = dp(if (wantsReply) 205 else 160))
            ?: if (wantsReply) positionPopup(screen, pet, dp(275), dp(if (content.length > 54) 82 else 64),
                dp(5), expandedPanel, minimumSideWidth = dp(160)) else null
        if (destination == null) { hide(); return false }
        val showReply = wantsReply && destination.width >= dp(205)
        val changed = shown != alert || appearance != theme
        if (changed) {
            title.text = alert.appLabel
            body.text = content
            title.setTextColor(theme.panelInk.toInt())
            body.setTextColor(theme.panelInk.toInt())
            dismiss.setTextColor(theme.panelInk.toInt())
            reply.setTextColor(theme.panelInk.toInt())
            root.background = PetSurfaceDrawable(context, theme, 21, accentEdge = true)
            shown = alert
            appearance = theme
        }
        reply.visibility = if (showReply) View.VISIBLE else View.GONE
        if (attached && placement == destination) return true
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
        return attached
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
