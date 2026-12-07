package com.denalal.expensevision.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denalal.expensevision.core.model.ThemeMode
import com.denalal.expensevision.feature.settings.component.SegmentedPill

@Composable
fun SettingsScreen(vm: SettingsViewModel = hiltViewModel()) {
    val mode by vm.themeMode.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleMedium)
        SegmentedPill(
            ThemeMode.entries,
            selected = mode,
            onSelect = vm::setTheme,
            label = { stringResource(it.labelRes()) })

        Button(modifier = Modifier.fillMaxWidth(), onClick = vm::seedData) {
            Text(stringResource(R.string.settings_seed_data))
        }
        Button(modifier = Modifier.fillMaxWidth(), onClick = vm::removeData) {
            Text(stringResource(R.string.settings_clear_data))
        }
    }
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}