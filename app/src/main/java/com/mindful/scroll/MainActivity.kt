package com.mindful.scroll

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.*

class MainActivity : Activity() {
    private lateinit var prefs: Prefs
    private val saves = mutableListOf<() -> Unit>()
    private lateinit var box: LinearLayout

    private val growth = listOf(
        "Body: stand up, drink water, do 15 squats or walk 10 minutes.",
        "Soul: pray or sit quietly for 5 minutes. Write one thing you are thankful for.",
        "Mind: read 5 pages of a book.",
        "Career: spend 20 minutes on one skill, then note what you learned.",
        "Spiritual growth: read a short passage from your scripture and choose one action."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        draw()
    }

    override fun onPause() {
        saves.forEach { it() }
        super.onPause()
    }

    private fun draw() {
        saves.clear()
        box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 96)
        }
        intent.getStringExtra("message")?.let { text(it, 22f) }
        text("Used today: ${prefs.usedToday / 60} min", 18f)
        text("Do this now\n" + growth.random(), 18f)

        text("\nToday's growth", 20f)
        val today = java.time.LocalDate.now().toString()
        growth.forEach { item ->
            val name = item.substringBefore(":")
            toggle("$name done", "$today-$name", false)
        }

        text("\nApps I allow", 20f)
        toggle("Control TikTok", "tiktok", false)
        toggle("Control Instagram (use in Reels)", "instagram", false)
        toggle("Auto-scroll", "auto", false)

        text("\nMy limits", 20f)
        number("Seconds per video", "interval", 20, 5, 600)
        number("Daily limit (minutes)", "limit", 30, 1, 600)
        number("Check-in after this many auto-scrolls", "checkin", 15, 1, 200)
        number("Image filter strictness (1-9)", "strict", 5, 1, 9)

        text("Blocked words (comma separated)", 16f)
        val words = EditText(this).apply { setText(prefs.words) }
        box.addView(words)
        saves.add { prefs.words = words.text.toString() }

        val model = NsfwFilter.load(this)
        text(if (model != null) "AI image filter: READY"
             else "AI image filter: OFF (no valid model file). Only blocked words work.", 16f)
        model?.close()

        button("Save") {
            saves.forEach { it() }
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
        }
        button("Turn on / off in Accessibility settings") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        setContentView(ScrollView(this).apply { addView(box) })
    }

    private fun text(value: String, size: Float) {
        box.addView(TextView(this).apply { text = value; textSize = size; setPadding(0, 12, 0, 12) })
    }

    private fun toggle(label: String, key: String, def: Boolean) {
        box.addView(Switch(this).apply {
            text = label
            isChecked = prefs.flag(key, def)
            setOnCheckedChangeListener { _, on -> prefs.setFlag(key, on) }
        })
    }

    private fun number(label: String, key: String, def: Int, min: Int, max: Int) {
        text(label, 16f)
        val field = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(prefs.number(key, def).toString())
        }
        box.addView(field)
        saves.add { prefs.setNumber(key, (field.text.toString().toIntOrNull() ?: def).coerceIn(min, max)) }
    }

    private fun button(label: String, action: () -> Unit) {
        box.addView(Button(this).apply { text = label; setOnClickListener { action() } })
    }
}
