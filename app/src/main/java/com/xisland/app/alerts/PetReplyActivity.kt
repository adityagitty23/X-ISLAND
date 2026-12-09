package com.xisland.app.alerts

import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt

class PetReplyActivity : ComponentActivity() {
    private val ui = MainScope()
    private var token: String? = null
    private var draft: EditText? = null
    private fun dp(n: Int) = (resources.displayMetrics.density * n).roundToInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(null) // Do not restore the private draft when Android recreates this window.
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val value = intent.getStringExtra(PetReplyCoordinator.EXTRA_TOKEN)
        val active = PetReplyCoordinator.session.value?.takeIf { value != null && it.token == value }
        if (active == null || savedInstanceState != null) {
            finish()
            return
        }
        token = value
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
            isFocusableInTouchMode = true
            setPadding(dp(20), dp(24), dp(20), dp(20))
        }
        val wrapper = ScrollView(this).apply {
            isFillViewport = true
            addView(column)
        }
        setContentView(wrapper)
        ViewCompat.setOnApplyWindowInsetsListener(wrapper) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.updatePadding(left = bars.left, top = bars.top, right = bars.right, bottom = max(bars.bottom, ime.bottom))
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(wrapper)
        column.addView(TextView(this).apply {
            text = "Reply in WhatsApp"
            textSize = 23f
            isAccessibilityHeading = true
        })
        column.addView(TextView(this).apply {
            text = active.target.label
            textSize = 16f
            setPadding(0, dp(6), 0, dp(12))
        })
        val edit = EditText(this).apply {
            hint = "Type a reply"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING or EditorInfo.IME_ACTION_NONE
            filters = arrayOf(InputFilter.LengthFilter(MAX_REPLY_LENGTH))
            isSaveEnabled = false
            minLines = 2
            maxLines = 4
        }
        draft = edit
        column.addView(edit)
        column.addView(Button(this).apply {
            text = "Send"
            filterTouchesWhenObscured = true
            setOnClickListener {
                val result = PetReplyCoordinator.send(this@PetReplyActivity, active.token, edit.text)
                val status = when (result) {
                    ReplyResult.EMPTY -> "Type a reply first."
                    ReplyResult.EXPIRED -> "Reply is no longer available. Open WhatsApp to respond."
                    ReplyResult.FAILED -> "Couldn’t hand off the reply to WhatsApp."
                    ReplyResult.HANDED_OFF -> "Reply handed to WhatsApp."
                }
                Toast.makeText(this@PetReplyActivity, status, Toast.LENGTH_SHORT).show()
                if (result != ReplyResult.EMPTY) finish()
            }
        })
        column.addView(Button(this).apply {
            text = "Cancel"
            setOnClickListener { finish() }
        })
        column.requestFocus()
        ui.launch {
            PetReplyCoordinator.session.collect { current ->
                if (current?.token != active.token) finish()
            }
        }
    }

    override fun onStop() {
        draft?.text?.clear()
        token?.let { PetReplyCoordinator.clear(it) }
        if (!isFinishing) finish()
        super.onStop()
    }

    override fun onDestroy() {
        draft?.text?.clear()
        token?.let { PetReplyCoordinator.clear(it) }
        ui.cancel()
        super.onDestroy()
    }
}
