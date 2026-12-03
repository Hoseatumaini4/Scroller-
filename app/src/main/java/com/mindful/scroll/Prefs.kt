package com.mindful.scroll

import android.content.Context
import java.time.LocalDate

class Prefs(context: Context) {
    private val p = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun flag(key: String, def: Boolean) = p.getBoolean(key, def)
    fun setFlag(key: String, v: Boolean) = p.edit().putBoolean(key, v).apply()
    fun number(key: String, def: Int) = p.getInt(key, def)
    fun setNumber(key: String, v: Int) = p.edit().putInt(key, v).apply()

    var words: String
        get() = p.getString("words", "nude,nudity,nsfw,porn,sex,sexy,onlyfans,gore") ?: ""
        set(v) = p.edit().putString("words", v).apply()

    /** Seconds spent today in the controlled apps. Resets each day. */
    var usedToday: Int
        get() = if (p.getString("day", "") == LocalDate.now().toString()) p.getInt("used", 0) else 0
        set(v) = p.edit().putString("day", LocalDate.now().toString()).putInt("used", v).apply()

    fun allowed(pkg: String) = when (pkg) {
        "com.zhiliaoapp.musically", "com.ss.android.ugc.trill" -> flag("tiktok", false)
        "com.instagram.android" -> flag("instagram", false)
        else -> false
    }
}
