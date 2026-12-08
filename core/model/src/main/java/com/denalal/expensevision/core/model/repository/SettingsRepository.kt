package com.denalal.expensevision.core.model.repository

import com.denalal.expensevision.core.model.EnhancementType
import com.denalal.expensevision.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    val autoCrop: Flow<Boolean>
    val enhancement: Flow<EnhancementType>
    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun setAutoCrop(crop: Boolean)
    suspend fun setEnhancement(enhancement: EnhancementType)
}