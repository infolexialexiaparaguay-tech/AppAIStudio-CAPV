package com.example.lexiapy.ui.theme

import android.content.Context

object ThemePreferences {
    private const val PREFS_NAME = "lexia_theme_prefs"
    private const val KEY_IS_DARK_MODE = "is_dark_mode"

    fun hasSavedPreference(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.contains(KEY_IS_DARK_MODE)
    }

    fun getIsDarkMode(context: Context, defaultSystemDark: Boolean): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return if (prefs.contains(KEY_IS_DARK_MODE)) {
            prefs.getBoolean(KEY_IS_DARK_MODE, defaultSystemDark)
        } else {
            defaultSystemDark
        }
    }

    fun setIsDarkMode(context: Context, isDark: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_IS_DARK_MODE, isDark)
            .apply()
    }
}
