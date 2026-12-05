package com.shahwan.ezidikeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.Typeface
import android.content.res.Configuration
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

/** Ezidi Keyboard — customizable Ezidi Unicode keyboard. */
class EzidiKeyboardService : InputMethodService() {
    private enum class LayoutMode { EZ, AR, EN, NUM, EMOJI }

    private var mode = LayoutMode.EZ
    private var shift = false
    private lateinit var root: LinearLayout

    private var keyColor = Color.rgb(255, 202, 220)
    private var backgroundColor = Color.rgb(239, 133, 171)
    private var textColor = Color.rgb(28, 20, 25)
    private var keyTextSize = 18f
    private var keyHeight = 52
    private var keyboardScale = 100
    private var keyRadius = 8
    private var keySpacing = 2

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(5), dp(3), dp(5))
        }
        loadPreferences()
        render()
        return root
    }

    private fun loadPreferences() {
        val prefs = getSharedPreferences("keyboard_settings", MODE_PRIVATE)
        keyColor = prefs.getInt("key_color", Color.rgb(255, 202, 220))
        backgroundColor = prefs.getInt("background_color", Color.rgb(239, 133, 171))
        textColor = prefs.getInt("text_color", Color.rgb(28, 20, 25))
        keyTextSize = prefs.getInt("key_text_size", 18).toFloat()
        keyHeight = prefs.getInt("key_height", 52)
        keyboardScale = prefs.getInt("keyboard_scale", 100)
        keyRadius = prefs.getInt("key_radius", 8)
        keySpacing = prefs.getInt("key_spacing", 2)
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        loadPreferences()
        render()
    }

    private fun scaled(value: Int): Int = (value * keyboardScale / 100f).toInt().coerceAtLeast(28)

    private fun render() {
        root.removeAllViews()
        root.setBackgroundColor(backgroundColor)

        if (mode == LayoutMode.EZ || mode == LayoutMode.AR || mode == LayoutMode.EN) {
            addRow(listOf("1","2","3","4","5","6","7","8","9","0"), 1f, scaled(43))
        }

        when (mode) {
            LayoutMode.EZ -> {
                addRow(listOf("𐺀","𐺁","𐺄","𐺆","𐺉","𐺊","𐺋","𐺌","𐺍","𐺏"), 1f, scaled(keyHeight))
                addRow(listOf("𐺑","𐺒","𐺓","𐺔","𐺕","𐺗","𐺘","𐺙","𐺜","𐺝","𐺟"), 1f, scaled(keyHeight))
                addRow(listOf("𐺠","𐺡","𐺢","𐺣","𐺤","𐺥","𐺦","𐺧","𐺨","𐺩","𐺰"), 1f, scaled(keyHeight))
                addRow(listOf("𐺂","𐺃","𐺇","𐺈","𐺎","𐺐","𐺛","𐺞","𐺱"), 1f, scaled(keyHeight - 4))
            }
            LayoutMode.AR -> {
                addRow(listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"), 1f, scaled(50))
                addRow(listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"), 1f, scaled(50))
                addRow(listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ","د"), 1f, scaled(50))
            }
            LayoutMode.EN -> {
                addRow(listOf("q","w","e","r","t","y","u","i","o","p"), 1f, scaled(50))
                addRow(listOf("a","s","d","f","g","h","j","k","l"), 1f, scaled(50))
                addRow(listOf("⇧","z","x","c","v","b","n","m","⌫"), 1f, scaled(50))
            }
            LayoutMode.NUM -> {
                addRow(listOf("1","2","3","4","5","6","7","8","9","0"), 1f, scaled(50))
                addRow(listOf("@","#","$","%","&","-","+","(",")","/"), 1f, scaled(50))
                addRow(listOf("*","\\","'",":",";","!","?","⌫"), 1f, scaled(50))
            }
            LayoutMode.EMOJI -> {
                addRow(listOf("😀","😁","😂","🤣","😊","😍","🥰","😘"), 1f, scaled(50))
                addRow(listOf("😎","🤔","😭","😡","👍","🙏","❤️","🔥"), 1f, scaled(50))
                addRow(listOf("🎉","🌹","⚽","🌞","🌙","💙","✨","⌫"), 1f, scaled(50))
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
            val w = if (token == "⌫" || token == "⇧") 1.35f else weight
            row.addView(makeKey(token, w, heightDp) { onKey(token) })
        }
        root.addView(row)
    }

    private fun addBottomControls() {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val controls = listOf("?123" to 1.25f, "," to 0.65f, "🌐" to 0.8f,
            "😊" to 0.8f, "SPACE" to 2.4f, "." to 0.65f, "⌫" to 1.0f)
        controls.forEach { (label, weight) ->
            row.addView(makeKey(label, weight, scaled(keyHeight)) { onKey(label) })
        }
        root.addView(row)
    }

    private fun makeKey(label: String, weight: Float, heightDp: Int, action: () -> Unit): Button {
        return Button(this).apply {
            text = if (label == "SPACE") " " else label
            textSize = when (label) {
                "SPACE" -> (keyTextSize - 4f).coerceAtLeast(10f)
                "🌐", "😊" -> keyTextSize + 3f
                else -> keyTextSize
            } * (keyboardScale / 100f)
            typeface = Typeface.DEFAULT
            isAllCaps = false
            minHeight = dp(heightDp)
            minimumHeight = dp(heightDp)
            setPadding(dp(1), 0, dp(1), 0)
            setTextColor(textColor)
            background = GradientDrawable().apply {
                setColor(keyColor)
                cornerRadius = dp(keyRadius).toFloat()
                setStroke(dp(1), adjustColor(keyColor, 0.88f))
            }
            layoutParams = LinearLayout.LayoutParams(0, dp(heightDp), weight).apply {
                setMargins(dp(keySpacing), dp(keySpacing), dp(keySpacing), dp(keySpacing))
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
            "⇧" -> { shift = !shift; render() }
            "SPACE" -> currentInputConnection?.commitText(" ", 1)
            "⌫" -> deletePreviousCodePoint()
            "↵" -> sendEnter()
            else -> {
                val value = if (mode == LayoutMode.EN && shift) key.uppercase() else key
                currentInputConnection?.commitText(value, 1)
            }
        }
    }

    private fun cycleLanguage() {
        mode = when (mode) {
            LayoutMode.EZ -> LayoutMode.AR
            LayoutMode.AR -> LayoutMode.EN
            else -> LayoutMode.EZ
        }
        render()
    }

    private fun deletePreviousCodePoint() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(4, 0) ?: return
        if (before.isEmpty()) return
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

    private fun adjustColor(color: Int, factor: Float): Int = Color.rgb(
        (Color.red(color) * factor).toInt().coerceIn(0, 255),
        (Color.green(color) * factor).toInt().coerceIn(0, 255),
        (Color.blue(color) * factor).toInt().coerceIn(0, 255)
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
