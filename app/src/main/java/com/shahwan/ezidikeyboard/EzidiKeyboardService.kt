package com.shahwan.ezidikeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.content.res.Configuration
import android.view.KeyEvent

class EzidiKeyboardService : InputMethodService() {
    private var mode = "EZ"
    private var dark = false
    private lateinit var root: LinearLayout

    override fun onCreateInputView(): View {
        dark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(3, 5, 3, 5)
            setBackgroundColor(if (dark) Color.rgb(28, 28, 30) else Color.rgb(230, 232, 236))
        }
        render()
        return root
    }

    private fun render() {
        root.removeAllViews()
        root.setBackgroundColor(if (dark) Color.rgb(28, 28, 30) else Color.rgb(230, 232, 236))

        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("EZ", "AR", "EN", "123", "😊", "☼").forEach { label ->
            header.addView(key(label, weight = 1f) {
                mode = when (label) {
                    "EZ" -> "EZ"
                    "AR" -> "AR"
                    "EN" -> "EN"
                    "123" -> "NUM"
                    "😊" -> "EMOJI"
                    else -> mode
                }
                if (label == "☼") dark = !dark
                render()
            })
        }
        root.addView(header)

        rowsForMode().forEach { row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { token ->
                line.addView(key(token, weight = 1f) { handle(token) })
            }
            root.addView(line)
        }
    }

    private fun rowsForMode(): List<List<String>> = when (mode) {
        "EZ" -> listOf(
            listOf("𐺀","𐺁","𐺂","𐺃","𐺄","𐺅","𐺆","𐺇","𐺈","𐺉"),
            listOf("𐺊","𐺋","𐺌","𐺍","𐺎","𐺏","𐺐","𐺑","𐺒"),
            listOf("𐺓","𐺔","𐺕","𐺖","𐺗","𐺘","𐺙","𐺚","𐺛"),
            listOf("𐺜","𐺝","𐺞","𐺟","𐺠","𐺡","𐺢","𐺣","𐺤","𐺥","𐺦","𐺧","𐺨","𐺩"),
            listOf("𐺰","𐺱","𐺫","𐺬","𐺭","SPACE","⌫","↵")
        )
        "AR" -> listOf(
            listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"),
            listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"),
            listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ","د"),
            listOf("SPACE","⌫","↵")
        )
        "EN" -> listOf(
            listOf("q","w","e","r","t","y","u","i","o","p"),
            listOf("a","s","d","f","g","h","j","k","l"),
            listOf("z","x","c","v","b","n","m","⌫"),
            listOf("123","SPACE",".",",","↵")
        )
        "NUM" -> listOf(
            listOf("1","2","3","4","5","6","7","8","9","0"),
            listOf("@","#","$","%","&","-","+","(",")","/"),
            listOf("*","\"","'",":",";","!","?","⌫"),
            listOf("ABC","SPACE",".",",","↵")
        )
        else -> listOf(
            listOf("😀","😁","😂","🤣","😊","😍","🥰","😘"),
            listOf("😎","🤔","😭","😡","👍","🙏","❤️","🔥"),
            listOf("🎉","🌹","⚽","🌞","🌙","💙","✨","⌫"),
            listOf("ABC","SPACE","↵")
        )
    }

    private fun key(label: String, weight: Float, action: () -> Unit): Button =
        Button(this).apply {
            text = if (label == "SPACE") " " else label
            textSize = if (label.codePointCount(0, label.length) > 1) 21f else 17f
            typeface = Typeface.DEFAULT
            isAllCaps = false
            setTextColor(if (dark) Color.WHITE else Color.BLACK)
            setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                if (dark) Color.rgb(65, 65, 70) else Color.WHITE
            ))
            setPadding(0, 0, 0, 0)
            minHeight = 42
            layoutParams = LinearLayout.LayoutParams(0, 48, weight).apply {
                setMargins(2, 2, 2, 2)
            }
            setOnClickListener {
                playSoundEffect(android.view.SoundEffectConstants.CLICK)
                action()
            }
        }

    private fun handle(token: String) {
        val ic = currentInputConnection ?: return
        when (token) {
            "SPACE" -> ic.commitText(" ", 1)
            "⌫" -> ic.deleteSurroundingText(1, 0)
            "↵" -> {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
            "123" -> { mode = "NUM"; render() }
            "ABC" -> { mode = "EN"; render() }
            else -> ic.commitText(token, 1)
        }
    }
}
