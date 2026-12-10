package com.denalal.expensevision.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denalal.expensevision.core.model.EnhancementType
import com.denalal.expensevision.core.model.ThemeMode
import com.denalal.expensevision.feature.settings.component.SegmentedPill
import com.denalal.expensevision.feature.settings.component.SegmentedPillSize
import com.denalal.expensevision.feature.settings.component.SettingsCard
import java.time.LocalDate

@Composable
fun SettingsScreen(modifier: Modifier = Modifier, vm: SettingsViewModel = hiltViewModel()) {
    val mode by vm.themeMode.collectAsStateWithLifecycle()
    val enhancement by vm.enhancement.collectAsStateWithLifecycle()
    val autoCrop by vm.autoCrop.collectAsStateWithLifecycle()
    Column(
        modifier
            .fillMaxSize()
            .padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium
        )
        SettingsCard(
            modifier = Modifier,
            title = {
                Text(
                    stringResource(R.string.settings_theme),
                    style = MaterialTheme.typography.titleMedium
                )
            }) {
            SegmentedPill(
                ThemeMode.entries,
                selected = mode,
                onSelect = vm::setTheme,
                label = { stringResource(it.labelRes()) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        SettingsCard(
            modifier = Modifier,
            title = {
                Text(
                    stringResource(R.string.settings_scanner_title),
                    style = MaterialTheme.typography.titleMedium
                )
            }) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    stringResource(R.string.settings_scanner_crop),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = autoCrop,
                    onCheckedChange = vm::setAutoCrop,
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    stringResource(R.string.settings_scanner_enhancement),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(0.45f)
                )
                SegmentedPill(
                    EnhancementType.entries,
                    selected = enhancement,
                    onSelect = vm::setEnhancement,
                    label = { stringResource(it.labelRes()) }, modifier = Modifier
                        .weight(0.55f)
                        .widthIn(min = 180.dp),
                    size = SegmentedPillSize.SM
                )
            }

        }

        SettingsCard(
            modifier = Modifier,
            title = {
                Text(
                    stringResource(R.string.settings_data_title),
                    style = MaterialTheme.typography.titleMedium
                )
            }) {
            val exportLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("application/zip")
            ) { uri -> uri?.let(vm::export) }

            val importLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri -> uri?.let(vm::import) }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { exportLauncher.launch("expense_vision_${LocalDate.now()}.zip") },
            ) {
                Text(stringResource(R.string.settings_export))
            }

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { importLauncher.launch(arrayOf("application/zip", "application/octet-stream")) },
            ) {
                Text(stringResource(R.string.settings_import))
            }
//            Button(modifier = Modifier.fillMaxWidth(), onClick = vm::seedData) {
//                Text(stringResource(R.string.settings_seed_data))
//            }
            Button(modifier = Modifier.fillMaxWidth(), onClick = vm::removeData) {
                Text(stringResource(R.string.settings_clear_data))
            }

        }

    }
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}

@StringRes
private fun EnhancementType.labelRes(): Int = when (this) {
    EnhancementType.GRAY -> R.string.settings_scanner_enhancement_gray
    EnhancementType.BW -> R.string.settings_scanner_enhancement_bw
}