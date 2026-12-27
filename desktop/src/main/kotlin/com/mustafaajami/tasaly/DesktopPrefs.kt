package com.mustafaajami.tasaly

import java.util.prefs.Preferences

object DesktopPrefs {
    private val prefs: Preferences = Preferences.userRoot().node("com/mustafaajami/tasaly")

    fun getInt(key: String, defaultValue: Int = 0): Int = prefs.getInt(key, defaultValue)

    fun putInt(key: String, value: Int) {
        prefs.putInt(key, value)
        try {
            prefs.flush()
        } catch (_: Exception) {
        }
    }
}
