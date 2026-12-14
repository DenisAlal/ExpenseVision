package com.denalal.expensevision.core.settings

import android.content.Context
import com.denalal.expensevision.core.model.ThemeMode
import androidx.core.content.edit

object ThemeModeCache {
    private const val PREFS = "settings_cache"
    private const val KEY = "theme_mode"

    fun read(context: Context): ThemeMode =
        when (
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY, null)
        ) {
            "DARK" -> ThemeMode.DARK
            "LIGHT" -> ThemeMode.LIGHT
            else -> ThemeMode.SYSTEM
        }

    fun write(context: Context, mode: ThemeMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit {
                putString(KEY, mode.name)
            }
    }
}