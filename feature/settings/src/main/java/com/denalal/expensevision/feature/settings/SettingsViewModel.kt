package com.denalal.expensevision.feature.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denalal.expensevision.core.database.backup.DBBackupManager
import com.denalal.expensevision.core.model.EnhancementType
import com.denalal.expensevision.core.model.ThemeMode
import com.denalal.expensevision.core.model.repository.DemoDataSeeder
import com.denalal.expensevision.core.model.repository.SettingsRepository
import com.denalal.expensevision.core.settings.ThemeModeCache
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val seeder: DemoDataSeeder,
    private val backup: DBBackupManager,
    @ApplicationContext context: Context,
) : ViewModel() {
    private val _messageRes = MutableStateFlow<Int?>(null)
    fun export(uri: Uri) = viewModelScope.launch {
        runCatching { backup.export(uri) }
            .onSuccess { _messageRes.value = R.string.settings_export_done }
            .onFailure { _messageRes.value = R.string.settings_export_error }
    }

    fun import(uri: Uri) = viewModelScope.launch {
        runCatching { backup.import(uri) }
            .onSuccess { _messageRes.value = R.string.settings_import_done }
            .onFailure { _messageRes.value = R.string.settings_import_error }
    }
    val themeMode = settings.themeMode.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000),
        ThemeModeCache.read(context),
    )

    val autoCrop = settings.autoCrop.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000),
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