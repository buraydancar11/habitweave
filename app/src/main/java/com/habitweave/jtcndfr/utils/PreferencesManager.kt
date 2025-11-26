package com.habitweave.jtcndfr.utils

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "HabitWeavePrefs",
        Context.MODE_PRIVATE
    )

    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    fun saveLink(link: String) {
        prefs.edit().putString(KEY_LINK, link).apply()
    }

    fun getLink(): String? {
        return prefs.getString(KEY_LINK, null)
    }

    fun saveTheme(isDark: Boolean?) {
        if (isDark == null) {
            prefs.edit().remove(KEY_THEME).apply()
        } else {
            prefs.edit().putBoolean(KEY_THEME, isDark).apply()
        }
    }

    fun getTheme(): Boolean? {
        return if (prefs.contains(KEY_THEME)) {
            prefs.getBoolean(KEY_THEME, false)
        } else {
            null
        }
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_LINK = "link"
        private const val KEY_THEME = "theme"
    }
}

