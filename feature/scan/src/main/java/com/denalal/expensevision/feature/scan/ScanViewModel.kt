package com.denalal.expensevision.feature.scan


import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denalal.expensevision.core.model.ReceiptDraftModel
import com.denalal.expensevision.core.model.ReceiptModel
import com.denalal.expensevision.core.model.parser.ReceiptParser
import com.denalal.expensevision.core.model.repository.ReceiptRepository
import com.denalal.expensevision.core.ocr.OcrEngine
import com.denalal.expensevision.core.ocr.crop.CropQuad
import com.denalal.expensevision.core.ocr.crop.ReceiptCropper
import com.denalal.expensevision.core.ocr.crop.ReceiptQuadDetector
import com.denalal.expensevision.core.ocr.crop.defaultQuad
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import androidx.core.graphics.scale
import com.denalal.expensevision.core.ocr.enhance.DocumentEnhancer

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val ocrEngine: OcrEngine,
    private val repository: ReceiptRepository,
    private val quadDetector: ReceiptQuadDetector,
    private val cropper: ReceiptCropper,
    private val enhancer: DocumentEnhancer,
) : ViewModel() {

    private val parser = ReceiptParser()

    private val _state = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    fun onImageScanned(bitmap: Bitmap) {
        viewModelScope.launch {
            _state.value = ScanUiState.Detecting
            try {
                val prepared = withContext(Dispatchers.Default) {
                    val scaled = downscale(bitmap, MAX_SIDE)
                    val quad = quadDetector.suggest(scaled)
                        ?: defaultQuad(scaled.width, scaled.height)
                    Log.d("CROP", "prepared=${scaled.width}x${scaled.height} quad=$quad")
                    scaled to quad
                }
                _state.value = ScanUiState.Cropping(prepared.first, prepared.second)
            } catch (e: Exception) {
                Log.e("ScanViewModel", "prepare failed", e)
                _state.value = ScanUiState.Error(R.string.scan_error_processing)
            }
        }
    }

    fun onRotate() {
        val s = _state.value as? ScanUiState.Cropping ?: return
        viewModelScope.launch {
            val rotated = withContext(Dispatchers.Default) { rotate90(s.source) }
            _state.value = ScanUiState.Cropping(rotated, defaultQuad(rotated.width, rotated.height))
        }
    }

    fun onCropRetake() {
        _state.value = ScanUiState.Idle
    }

    fun onCropConfirmed(quad: CropQuad) {
        val s = _state.value as? ScanUiState.Cropping ?: return
        viewModelScope.launch {
            _state.value = ScanUiState.Scanning
            try {
                val (draft, display) = withContext(Dispatchers.Default) {
                    val cropped = cropper.crop(s.source, quad)
                    val ocrBitmap = enhancer.enhance(cropped, binarize = false)
                    val ocrResult = ocrEngine.recognize(ocrBitmap)
                    Log.d("OCR", ocrResult.text)
                    parser.parse(ocrResult.text) to ocrBitmap
                }
                _state.value = ScanUiState.Editing(draft, display)
            } catch (e: Exception) {
                Log.e("ScanViewModel", "recognition failed", e)
                _state.value = ScanUiState.Error(R.string.scan_error_recognition)
            }
        }
    }

    fun onDraftChanged(draft: ReceiptDraftModel) {
        val current = _state.value as? ScanUiState.Editing ?: return
        _state.value = ScanUiState.Editing(draft, current.bitmap)
    }

    fun onSave() {
        val draft = (_state.value as? ScanUiState.Editing)?.draft ?: return
        val date = draft.date
        val sum = draft.sum
        if (date == null || sum == null) {
            _state.value = ScanUiState.Error(R.string.scan_error_missing_fields)
            return
        }
        viewModelScope.launch {
            _state.value = ScanUiState.Saving
            try {
                withContext(Dispatchers.IO) {
                    repository.save(
                        ReceiptModel(
                            id = 0,
                            date = date,
                            sum = sum,
                            storeName = draft.storeName,
                            category = draft.category,
                        )
                    )
                }
                _state.value = ScanUiState.Saved
            } catch (e: Exception) {
                Log.e("ScanViewModel", "save failed", e)
                _state.value = ScanUiState.Error(R.string.scan_error_saving)
            }
        }
    }

    fun onReset() {
        _state.value = ScanUiState.Idle
    }

    private fun downscale(bitmap: Bitmap, maxSide: Int): Bitmap {
        val longSide = max(bitmap.width, bitmap.height)
        if (longSide <= maxSide) return bitmap
        val scale = maxSide.toFloat() / longSide
        return bitmap.scale(
            (bitmap.width * scale).toInt().coerceAtLeast(1),
            (bitmap.height * scale).toInt().coerceAtLeast(1),
        )
    }

    private fun rotate90(bitmap: Bitmap): Bitmap =
        Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height,
            Matrix().apply { postRotate(90f) }, true,
        )

    companion object {
        private const val MAX_SIDE = 2400
    }
}