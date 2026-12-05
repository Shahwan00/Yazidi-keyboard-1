package com.shahwan.ezidikeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.content.res.Configuration
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

/**
 * Ezidi Keyboard — Shahwan Khalaf
 *
 * Pink mobile keyboard with a number row, Ezidi Unicode letters, a separate
 * row for additional/variant letters, and bottom language/space controls.
 */
class EzidiKeyboardService : InputMethodService() {
    private enum class LayoutMode { EZ, AR, EN, NUM, EMOJI }

    private var mode = LayoutMode.EZ
    private var dark = false
    private var shift = false
    private lateinit var root: LinearLayout

    private val pink = Color.rgb(255, 202, 220)
    private val pinkDark = Color.rgb(239, 133, 171)
    private val ink = Color.rgb(28, 20, 25)

    override fun onCreateInputView(): View {
        dark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(5), dp(3), dp(5))
        }
        render()
        return root
    }

    private fun render() {
        root.removeAllViews()
        root.setBackgroundColor(if (dark) Color.rgb(40, 32, 38) else pinkDark)

        if (mode == LayoutMode.EZ || mode == LayoutMode.AR || mode == LayoutMode.EN) {
            addRow(listOf("1","2","3","4","5","6","7","8","9","0"), 1.0f, 43)
        }

        when (mode) {
            LayoutMode.EZ -> {
                // Main Ezidi letters, using the exact Unicode characters supplied.
                addRow(listOf("𐺀","𐺁","𐺄","𐺆","𐺉","𐺊","𐺋","𐺌","𐺍","𐺏"), 1f, 52)
                addRow(listOf("𐺑","𐺒","𐺓","𐺔","𐺕","𐺗","𐺘","𐺙","𐺜","𐺝","𐺟"), 1f, 52)
                addRow(listOf("𐺠","𐺡","𐺢","𐺣","𐺤","𐺥","𐺦","𐺧","𐺨","𐺩","𐺰"), 1f, 52)
                // Extra letters and alternate forms are kept on their own row.
                addRow(listOf("𐺂","𐺃","𐺇","𐺈","𐺎","𐺐","𐺛","𐺞","𐺱"), 1f, 48)
            }
            LayoutMode.AR -> {
                addRow(listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"), 1f, 50)
                addRow(listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"), 1f, 50)
                addRow(listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ","د"), 1f, 50)
            }
            LayoutMode.EN -> {
                addRow(listOf("q","w","e","r","t","y","u","i","o","p"), 1f, 50)
                addRow(listOf("a","s","d","f","g","h","j","k","l"), 1f, 50)
                addRow(listOf("⇧","z","x","c","v","b","n","m","⌫"), 1f, 50)
            }
            LayoutMode.NUM -> {
                addRow(listOf("1","2","3","4","5","6","7","8","9","0"), 1f, 50)
                addRow(listOf("@","#","$","%","&","-","+","(",")","/"), 1f, 50)
                addRow(listOf("*","\"","'",":",";","!","?","⌫"), 1f, 50)
            }
            LayoutMode.EMOJI -> {
                addRow(listOf("😀","😁","😂","🤣","😊","😍","🥰","😘"), 1f, 50)
                addRow(listOf("😎","🤔","😭","😡","👍","🙏","❤️","🔥"), 1f, 50)
                addRow(listOf("🎉","🌹","⚽","🌞","🌙","💙","✨","⌫"), 1f, 50)
            }
        }

        addBottomControls()
    }

    private fun addRow(tokens: List<String>, weight: Float, heightDp: Int) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        tokens.forEach { token ->
            val w = when (token) {
                "⌫", "⇧" -> 1.35f
                else -> weight
            }
            row.addView(makeKey(token, w, heightDp) { onKey(token) })
        }
        root.addView(row)
    }

    private fun addBottomControls() {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val controls = listOf(
            "?123" to 1.25f,
            "," to 0.65f,
            "🌐" to 0.8f,
            "😊" to 0.8f,
            "SPACE" to 2.4f,
            "." to 0.65f,
            "⌫" to 1.0f
        )
        controls.forEach { (label, w) ->
            row.addView(makeKey(label, w, 52) { onKey(label) })
        }
        root.addView(row)
    }

    private fun makeKey(label: String, weight: Float, heightDp: Int, action: () -> Unit): Button {
        return Button(this).apply {
            text = when (label) {
                "SPACE" -> " "
                else -> label
            }
            textSize = when (label) {
                "SPACE" -> 14f
                "🌐", "😊" -> 21f
                else -> 18f
            }
            typeface = Typeface.DEFAULT
            isAllCaps = false
            minHeight = dp(heightDp)
            minimumHeight = dp(heightDp)
            setPadding(dp(1), 0, dp(1), 0)
            setTextColor(if (dark) Color.WHITE else ink)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                if (dark) Color.rgb(85, 65, 75) else pink
            ))
            layoutParams = LinearLayout.LayoutParams(0, dp(heightDp), weight).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
            setOnClickListener {
                it.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                action()
            }
        }
    }

    private fun onKey(key: String) {
        when (key) {
            "🌐" -> cycleLanguage()
            "😊" -> { mode = LayoutMode.EMOJI; render() }
            "?123" -> { mode = LayoutMode.NUM; render() }
            "ABC" -> { mode = LayoutMode.EN; render() }
            "☼" -> { dark = !dark; render() }
            "⇧" -> { shift = !shift; render() }
            "SPACE" -> currentInputConnection?.commitText(" ", 1)
            "⌫" -> deletePreviousCodePoint()
            "↵" -> sendEnter()
            else -> {
                val text = if (mode == LayoutMode.EN && shift) key.uppercase() else key
                currentInputConnection?.commitText(text, 1)
            }
        }
    }

    private fun cycleLanguage() {
        mode = when (mode) {
            LayoutMode.EZ -> LayoutMode.AR
            LayoutMode.AR -> LayoutMode.EN
            LayoutMode.EN, LayoutMode.NUM, LayoutMode.EMOJI -> LayoutMode.EZ
        }
        render()
    }

    private fun deletePreviousCodePoint() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(4, 0)
        if (before.isNullOrEmpty()) return
        val count = Character.charCount(Character.codePointBefore(before, before.length))
        ic.deleteSurroundingText(count, 0)
    }

    private fun sendEnter() {
        val ic = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
        if (action != null && action != EditorInfo.IME_ACTION_NONE &&
            action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
