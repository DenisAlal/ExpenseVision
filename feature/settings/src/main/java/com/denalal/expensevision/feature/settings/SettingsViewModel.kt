package com.denalal.expensevision.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denalal.expensevision.core.model.ThemeMode
import com.denalal.expensevision.core.model.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel  @Inject constructor(
    private val settings: SettingsRepository
) : ViewModel() {
    val themeMode = settings.themeMode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5),
        ThemeMode.SYSTEM
    )

    fun setTheme(mode: ThemeMode) = viewModelScope.launch { settings.setThemeMode(mode) }
}