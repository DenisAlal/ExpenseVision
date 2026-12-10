package com.denalal.expensevision.feature.scan

import android.graphics.Bitmap
import androidx.annotation.StringRes
import com.denalal.expensevision.core.model.ReceiptDraftModel
import com.denalal.expensevision.core.ocr.crop.CropQuad

sealed class ScanUiState {
    data object Idle : ScanUiState()
    data object Detecting : ScanUiState()
    data class Cropping(val source: Bitmap, val quad: CropQuad, val revision: Int = 0) :
        ScanUiState()

    data object Scanning : ScanUiState()
    data class Editing(val draft: ReceiptDraftModel, val bitmap: Bitmap) : ScanUiState()
    data object Saving : ScanUiState()
    data object Saved : ScanUiState()
    data class Error(@StringRes val messageRes: Int) : ScanUiState()
}