package com.denalal.expensevision.core.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.denalal.expensevision.core.model.EnhancementType
import com.denalal.expensevision.core.model.ThemeMode
import com.denalal.expensevision.core.model.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {

    override val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        when (prefs[THEME_KEY]) {
            "light" -> ThemeMode.LIGHT
            "dark" -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }

    override val enhancement: Flow<EnhancementType> = context.dataStore.data.map { prefs ->
        when (prefs[ENHANCEMENT_KEY]) {
            "gray" -> EnhancementType.GRAY
            "bw" -> EnhancementType.BW
            else -> EnhancementType.GRAY
        }
    }

    override val autoCrop: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[CROP_KEY] ?: false
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        ThemeModeCache.write(context, themeMode)

        context.dataStore.edit {
            it[THEME_KEY] = themeMode.name.lowercase()
        }
    }

    override suspend fun setEnhancement(enhancement: EnhancementType) {
        context.dataStore.edit { it[ENHANCEMENT_KEY] = enhancement.name.lowercase() }
    }

    override suspend fun setAutoCrop(crop: Boolean) {
        context.dataStore.edit { it[CROP_KEY] = crop }
    }

    private companion object {
        val THEME_KEY = stringPreferencesKey("theme_mode")
        val CROP_KEY = booleanPreferencesKey("crop")
        val ENHANCEMENT_KEY = stringPreferencesKey("enhancement_mode")
    }
}