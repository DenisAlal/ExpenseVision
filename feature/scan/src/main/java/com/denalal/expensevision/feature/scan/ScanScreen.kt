package com.denalal.expensevision.feature.scan

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denalal.expensevision.core.model.ReceiptDraftModel
import com.denalal.expensevision.core.ocr.crop.CropQuad
import com.denalal.expensevision.feature.scan.component.CameraCapture
import com.denalal.expensevision.feature.scan.component.CropEditor
import com.denalal.expensevision.feature.scan.component.EditingContent
import com.denalal.expensevision.feature.scan.component.FloatingBackButton

@Composable
fun ScanScreen(vm: ScanViewModel = hiltViewModel(), onNavigateBack: () -> Boolean) {
    val state by vm.state.collectAsStateWithLifecycle()

    val handleBack = {
        if (!vm.onBack()) {
            onNavigateBack()
        }
    }

    BackHandler(onBack = handleBack)

    ScanContent(
        state = state,
        onImageScanned = vm::onImageScanned,
        onCropConfirmed = vm::onCropConfirmed,
        onRotate = vm::onRotate,
        onCropRetake = vm::onCropRetake,
        onDraftChanged = vm::onDraftChanged,
        onSave = vm::onSave,
        onReset = vm::onReset,
        onBack = handleBack,
        onRedetectQuad = vm::onRedetectQuad
    )

}

@Composable
private fun ScanContent(
    state: ScanUiState,
    onImageScanned: (Bitmap) -> Unit,
    onCropConfirmed: (CropQuad) -> Unit,
    onRotate: () -> Unit,
    onCropRetake: () -> Unit,
    onDraftChanged: (ReceiptDraftModel) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
    onRedetectQuad: () -> Unit,
) {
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
                CameraCapture(onCaptured = onImageScanned)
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
                LoadingState(R.string.scan_detecting)
            }

            is ScanUiState.Cropping -> CropEditor(
                source = s.source,
                initialQuad = s.quad,
                revision = s.revision,
                onConfirm = onCropConfirmed,
                onRotate = onRotate,
                onRetake = onCropRetake,
                onRedetectQuad = onRedetectQuad
            )

            ScanUiState.Scanning -> Centered {
                LoadingState(R.string.scan_recognizing)
            }

            is ScanUiState.Editing -> EditingContent(
                draft = s.draft,
                bitmap = s.bitmap,
                onDraftChanged = onDraftChanged,
                onSave = onSave,
            )

            ScanUiState.Saving -> Centered {
                LoadingState(R.string.scan_saving)
            }

            ScanUiState.Saved -> Centered {
                Text(stringResource(R.string.scan_saved))
                Spacer(Modifier.height(16.dp))
                Button(onClick = { onReset() }) { Text(stringResource(R.string.scan_again)) }
            }

            is ScanUiState.Error -> Centered {
                Text(stringResource(s.messageRes), color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { onReset() }) { Text(stringResource(R.string.scan_retry)) }
            }

        }
        FloatingBackButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart),
        )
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
private fun LoadingState(@StringRes textRes: Int) {
    Centered {
        CircularProgressIndicator()
        Spacer(Modifier.height(12.dp))
        Text(stringResource(textRes))
    }
}
