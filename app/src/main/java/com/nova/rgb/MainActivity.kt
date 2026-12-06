package com.nova.rgb

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private var isFa = true
    private var red = 0
    private var green = 145
    private var blue = 255
    private var brightness = 55
    private var busy = false

    private lateinit var root: LinearLayout
    private lateinit var preview: View
    private lateinit var hexText: TextView
    private lateinit var status: TextView
    private lateinit var brightnessValue: TextView
    private lateinit var rValue: TextView
    private lateinit var gValue: TextView
    private lateinit var bValue: TextView
    private lateinit var languageButton: Button
    private lateinit var applyButton: Button
    private lateinit var brightnessBar: SeekBar
    private lateinit var redBar: SeekBar
    private lateinit var greenBar: SeekBar
    private lateinit var blueBar: SeekBar
    private val sectionLabels = mutableListOf<TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        render()
        updatePreview()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 20): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }

    private fun addLabel(parent: LinearLayout, value: String) {
        val label = text(value, 13f, Color.rgb(174, 190, 218), true).apply {
            setPadding(0, dp(14), 0, dp(6))
        }
        sectionLabels.add(label)
        parent.addView(label)
    }

    private fun buildUi() {
        val navy = Color.rgb(8, 14, 29)
        val cardColor = Color.rgb(18, 28, 49)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(24))
            setBackgroundColor(navy)
        }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        heading.addView(text("NOVA", 27f, Color.WHITE, true))
        heading.addView(text("RGB LIGHT CONTROL", 11f, Color.rgb(106, 164, 255), true))
        header.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        languageButton = Button(this).apply {
            text = "EN"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(38, 75, 130), 14)
        }
        header.addView(languageButton, LinearLayout.LayoutParams(dp(64), dp(44)))
        root.addView(header)

        root.addView(text("Control your light, your way", 14f, Color.rgb(174, 190, 218)).apply {
            setPadding(0, dp(8), 0, dp(18))
        })

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(cardColor, 22)
        }
        root.addView(card, LinearLayout.LayoutParams(-1, -2))

        preview = View(this).apply { background = rounded(Color.rgb(red, green, blue), 18) }
        card.addView(preview, LinearLayout.LayoutParams(-1, dp(112)))

        hexText = text("#0091FF", 19f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(4))
        }
        card.addView(hexText)

        addLabel(card, "BRIGHTNESS")
        brightnessValue = text("55%", 13f, Color.WHITE, true)
        card.addView(brightnessValue)
        brightnessBar = seek(card, 100, brightness) { value ->
            brightness = value
            brightnessValue.text = "$value%"
            updatePreview()
        }

        addLabel(card, "RED")
        rValue = text("0", 13f, Color.WHITE)
        card.addView(rValue)
        redBar = seek(card, 255, red) { value -> red = value; rValue.text = value.toString(); updatePreview() }

        addLabel(card, "GREEN")
        gValue = text("145", 13f, Color.WHITE)
        card.addView(gValue)
        greenBar = seek(card, 255, green) { value -> green = value; gValue.text = value.toString(); updatePreview() }

        addLabel(card, "BLUE")
        bValue = text("255", 13f, Color.WHITE)
        card.addView(bValue)
        blueBar = seek(card, 255, blue) { value -> blue = value; bValue.text = value.toString(); updatePreview() }

        applyButton = Button(this).apply {
            text = "APPLY COLOR"
            isAllCaps = false
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(37, 112, 225), 16)
        }
        val buttonParams = LinearLayout.LayoutParams(-1, dp(54))
        buttonParams.topMargin = dp(18)
        card.addView(applyButton, buttonParams)

        status = text("Not connected • Join NOVA-RGB Wi-Fi first", 12f, Color.rgb(174, 190, 218)).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(4))
        }
        root.addView(status)

        val note = text("ESP32-S3  •  Local Wi-Fi  •  No internet required", 11f,
            Color.rgb(112, 132, 165)).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, 0)
        }
        root.addView(note)

        languageButton.setOnClickListener {
            isFa = !isFa
            render()
        }
        applyButton.setOnClickListener { sendColor() }
    }

    private fun seek(parent: LinearLayout, max: Int, initial: Int, changed: (Int) -> Unit): SeekBar {
        val bar = SeekBar(this).apply {
            this.max = max
            progress = initial
        }
        parent.addView(bar, LinearLayout.LayoutParams(-1, dp(34)))
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                changed(value)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        return bar
    }

    private fun updatePreview() {
        val color = Color.rgb(red, green, blue)
        preview.background = rounded(color, 18)
        hexText.text = String.format(Locale.US, "#%02X%02X%02X", red, green, blue)
    }

    private fun render() {
        languageButton.text = if (isFa) "EN" else "FA"
        if (isFa) {
            (root.getChildAt(1) as? TextView)?.text = "نور را به سلیقه خودت تنظیم کن"
            status.text = "اتصال برقرار نیست • ابتدا به Wi-Fi نوا وصل شو"
            applyButton.text = "اعمال رنگ"
            brightnessValue.text = "$brightness٪"
            listOf("روشنایی", "قرمز", "سبز", "آبی").forEachIndexed { i, value ->
                sectionLabels.getOrNull(i)?.text = value
            }
        } else {
            (root.getChildAt(1) as? TextView)?.text = "Control your light, your way"
            status.text = "Not connected • Join NOVA-RGB Wi-Fi first"
            applyButton.text = "APPLY COLOR"
            brightnessValue.text = "$brightness%"
            listOf("BRIGHTNESS", "RED", "GREEN", "BLUE").forEachIndexed { i, value ->
                sectionLabels.getOrNull(i)?.text = value
            }
        }
    }

    private fun sendColor() {
        if (busy) return
        busy = true
        applyButton.isEnabled = false
        status.text = if (isFa) "در حال ارسال..." else "Sending..."
        val hex = String.format(Locale.US, "%02X%02X%02X", red, green, blue)
        val level = brightness
        worker.execute {
            var success = false
            try {
                val url = URL("http://192.168.4.1/set?color=$hex&brightness=$level")
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 3500
                    readTimeout = 3500
                }
                success = connection.responseCode == 200
                connection.disconnect()
            } catch (_: Exception) {
                success = false
            }
            val result = success
            runOnUiThread {
                busy = false
                applyButton.isEnabled = true
                status.text = when {
                    result && isFa -> "✓ رنگ با موفقیت ارسال شد"
                    result -> "✓ Color sent successfully"
                    isFa -> "اتصال ناموفق • به Wi-Fi NOVA-RGB وصل شو"
                    else -> "Connection failed • Connect to NOVA-RGB Wi-Fi"
                }
            }
        }
    }

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }
}
