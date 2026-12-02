package com.denalal.expensevision.feature.scan

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.denalal.expensevision.core.designsystem.category.labelRes
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.ReceiptDraftModel
import com.denalal.expensevision.feature.scan.component.CameraCapture
import com.denalal.expensevision.feature.scan.component.CropEditor


@Composable
fun ScanScreen() {
    val vm: ScanViewModel = hiltViewModel()
    val state by vm.state.collectAsState()
    val context = LocalContext.current

    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            granted = it
        }

    LaunchedEffect(Unit) {
        if (!granted) permLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(Modifier.fillMaxSize()) {
        when (val s = state) {
            ScanUiState.Idle -> if (granted) {
                CameraCapture(onCaptured = vm::onImageScanned)
            } else {
                Centered {
                    Text(stringResource(R.string.scan_permission_needed))
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { permLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text(stringResource(R.string.scan_permission_grant))
                    }
                }
            }
            ScanUiState.Detecting -> Centered {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.scan_detecting))
            }

            is ScanUiState.Cropping -> CropEditor(
                source = s.source,
                initialQuad = s.quad,
                onConfirm = vm::onCropConfirmed,
                onRotate = vm::onRotate,
                onRetake = vm::onCropRetake,
            )

            ScanUiState.Scanning -> Centered {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.scan_recognizing))
            }

            is ScanUiState.Editing -> EditingContent(
                draft = s.draft,
                bitmap = s.bitmap,
                onDraftChanged = vm::onDraftChanged,
                onSave = vm::onSave,
            )

            ScanUiState.Saving -> Centered {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.scan_saving))
            }

            ScanUiState.Saved -> Centered {
                Text(stringResource(R.string.scan_saved))
                Spacer(Modifier.height(16.dp))
                Button(onClick = { vm.onReset() }) { Text(stringResource(R.string.scan_again)) }
            }

            is ScanUiState.Error -> Centered {
                Text(stringResource(s.messageRes), color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { vm.onReset() }) { Text(stringResource(R.string.scan_retry)) }
            }
        }
    }
}

@Composable
private fun Centered(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        content = content,
    )
}

@Composable
private fun EditingContent(
    draft: ReceiptDraftModel,
    bitmap: Bitmap,
    onDraftChanged: (ReceiptDraftModel) -> Unit,
    onSave: () -> Unit,
) {
    var storeText by remember { mutableStateOf(draft.storeName ?: "") }
    var sumText by remember { mutableStateOf(formatRub(draft.sum)) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var showRaw by remember { mutableStateOf(false) }

    val selectedCategory = draft.category
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(stringResource(R.string.scan_confirm_title), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        Text(
            stringResource(
                R.string.scan_date,
                draft.date?.toString() ?: stringResource(R.string.scan_date_unknown),
            )
        )
        Spacer(Modifier.height(8.dp))
        Box {
            Image(bitmap = imageBitmap, modifier = Modifier.fillMaxWidth(), contentDescription = null)
        }
        OutlinedTextField(
            value = storeText,
            onValueChange = {
                storeText = it
                onDraftChanged(draft.copy(storeName = it.ifBlank { null }))
            },
            label = { Text(stringResource(R.string.scan_store)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = sumText,
            onValueChange = {
                sumText = it
                onDraftChanged(draft.copy(sum = parseRub(it)))
            },
            label = { Text(stringResource(R.string.scan_sum)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))

        Box {
            OutlinedButton(
                onClick = { categoryExpanded = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.scan_category, stringResource(selectedCategory.labelRes())))
            }
            DropdownMenu(
                expanded = categoryExpanded,
                onDismissRequest = { categoryExpanded = false },
            ) {
                CategoryType.entries.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(stringResource(category.labelRes())) },
                        onClick = {
                            onDraftChanged(draft.copy(category = category))
                            categoryExpanded = false
                        },
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        TextButton(onClick = { showRaw = !showRaw }) {
            Text(stringResource(if (showRaw) R.string.scan_hide_raw else R.string.scan_show_raw))
        }
        if (showRaw) {
            Text(draft.rawText, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(16.dp))
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.scan_save))
        }
    }
}

private fun formatRub(minor: Long?): String {
    if (minor == null) return ""
    val rub = minor / 100
    val kop = minor % 100
    return "$rub,${kop.toString().padStart(2, '0')}"
}

private fun parseRub(text: String): Long? {
    val cleaned = text.replace(" ", "").replace(',', '.').trim()
    return cleaned.toBigDecimalOrNull()
        ?.multiply(java.math.BigDecimal(100))
        ?.toLong()
}
