package com.shahwan.ezidikeyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("keyboard_settings", MODE_PRIVATE) }
    private lateinit var settingsPanel: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun baseLayout(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(22), dp(18), dp(24))
        setBackgroundColor(Color.rgb(250, 247, 249))
    }

    private fun showHome() {
        val layout = baseLayout()
        layout.addView(TextView(this).apply {
            text = "Ezidi Keyboard"
            textSize = 27f
            setTextColor(Color.rgb(45, 30, 40))
        })
        layout.addView(TextView(this).apply {
            text = "Enable the keyboard, choose it as your input method, and personalize its appearance."
            textSize = 16f
            setPadding(0, dp(12), 0, dp(18))
        })
        layout.addView(actionButton("Keyboard appearance settings") { showSettings() })
        layout.addView(actionButton("Open Android keyboard settings") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        layout.addView(actionButton("Choose Ezidi Keyboard") {
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
        })
        setContentView(layout)
    }

    private fun showSettings() {
        val content = baseLayout()
        content.addView(TextView(this).apply {
            text = "Keyboard settings"
            textSize = 26f
            setTextColor(Color.rgb(45, 30, 40))
        })
        content.addView(TextView(this).apply {
            text = "Choose colors and adjust the letter and keyboard size. Changes are saved automatically."
            textSize = 15f
            setPadding(0, dp(8), 0, dp(12))
        })

        section(content, "Key color")
        colorChoices(content, "key_color", listOf(
            "Pink" to Color.rgb(255, 202, 220), "Blue" to Color.rgb(190, 220, 255),
            "Purple" to Color.rgb(220, 195, 245), "Green" to Color.rgb(195, 235, 210),
            "White" to Color.WHITE, "Black" to Color.rgb(55, 55, 60),
            "Lavender" to Color.rgb(232, 220, 255), "Mint" to Color.rgb(190, 245, 225),
            "Peach" to Color.rgb(255, 220, 190), "Yellow" to Color.rgb(255, 240, 170)
        ))
        section(content, "Keyboard background")
        colorChoices(content, "background_color", listOf(
            "Pink" to Color.rgb(239, 133, 171), "Light blue" to Color.rgb(135, 180, 225),
            "Purple" to Color.rgb(155, 125, 190), "Dark" to Color.rgb(40, 35, 45),
            "White" to Color.rgb(245, 245, 245), "Black" to Color.rgb(20, 20, 24),
            "Rose" to Color.rgb(225, 105, 150), "Mint" to Color.rgb(115, 185, 160)
        ))
        section(content, "Letter color")
        colorChoices(content, "text_color", listOf(
            "Black" to Color.rgb(28, 20, 25), "White" to Color.WHITE,
            "Navy" to Color.rgb(20, 45, 90), "Pink" to Color.rgb(180, 35, 100)
        ))

        addSlider(content, "Letter size", "key_text_size", 12, 30, 18, "sp")
        addSlider(content, "Key height", "key_height", 40, 72, 52, "dp")
        addSlider(content, "Keyboard size", "keyboard_scale", 75, 120, 100, "%")
        addSlider(content, "Key corner roundness", "key_radius", 0, 28, 8, "dp")
        addSlider(content, "Space between keys", "key_spacing", 0, 8, 2, "dp")

        content.addView(actionButton("Restore default settings") {
            prefs.edit().clear().apply()
            showSettings()
        })
        content.addView(actionButton("Back") { showHome() })

        val scroll = ScrollView(this).apply { addView(content) }
        setContentView(scroll)
    }

    private fun section(parent: LinearLayout, title: String) {
        parent.addView(TextView(this).apply {
            text = title
            textSize = 18f
            setTextColor(Color.rgb(120, 45, 80))
            setPadding(0, dp(16), 0, dp(6))
        })
    }

    private fun colorChoices(parent: LinearLayout, key: String, colors: List<Pair<String, Int>>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        colors.forEach { (name, color) ->
            val button = Button(this).apply {
                text = name
                textSize = 10f
                setTextColor(if (color == Color.WHITE || color == Color.rgb(255, 202, 220)) Color.BLACK else if (color == Color.rgb(55,55,60) || color == Color.rgb(40,35,45) || color == Color.rgb(155,125,190) || color == Color.rgb(20,45,90)) Color.WHITE else Color.BLACK)
                setBackgroundTintList(android.content.res.ColorStateList.valueOf(color))
                setOnClickListener {
                    prefs.edit().putInt(key, color).apply()
                    showSettings()
                }
            }
            row.addView(button, LinearLayout.LayoutParams(0, dp(46), 1f).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            })
        }
        parent.addView(row)
    }

    private fun addSlider(parent: LinearLayout, title: String, key: String,
                          min: Int, max: Int, default: Int, unit: String) {
        val label = TextView(this).apply { textSize = 16f; setTextColor(Color.DKGRAY) }
        fun update(value: Int) { label.text = "$title: $value$unit" }
        val current = prefs.getInt(key, default).coerceIn(min, max)
        update(current)
        parent.addView(label)
        parent.addView(SeekBar(this).apply {
            this.max = max - min
            progress = current - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = progress + min
                    update(value)
                    if (fromUser) prefs.edit().putInt(key, value).apply()
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        })
        parent.setPadding(parent.paddingLeft, parent.paddingTop, parent.paddingRight, dp(4))
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
