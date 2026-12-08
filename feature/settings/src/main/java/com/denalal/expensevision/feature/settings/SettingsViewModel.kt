package com.denalal.expensevision.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denalal.expensevision.core.model.EnhancementType
import com.denalal.expensevision.core.model.ThemeMode
import com.denalal.expensevision.core.model.repository.DemoDataSeeder
import com.denalal.expensevision.core.model.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val seeder: DemoDataSeeder
) : ViewModel() {
    val themeMode = settings.themeMode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5),
        ThemeMode.SYSTEM
    )

    val autoCrop = settings.autoCrop.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5),
        false
    )

    val enhancement = settings.enhancement.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5),
        EnhancementType.GRAY
    )

    fun setTheme(mode: ThemeMode) = viewModelScope.launch { settings.setThemeMode(mode) }
    fun setAutoCrop(crop: Boolean) = viewModelScope.launch { settings.setAutoCrop(crop) }
    fun setEnhancement(enhancement: EnhancementType) =
        viewModelScope.launch { settings.setEnhancement(enhancement) }

    fun seedData() = viewModelScope.launch { seeder.seedIfEmpty() }

    fun removeData() = viewModelScope.launch { seeder.clear() }
}