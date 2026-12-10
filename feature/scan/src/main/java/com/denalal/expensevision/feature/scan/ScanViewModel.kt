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
import com.denalal.expensevision.core.database.storage.ReceiptImageStore
import com.denalal.expensevision.core.model.parser.LineItemParser
import com.denalal.expensevision.core.ocr.enhance.DocumentEnhancer
import kotlinx.coroutines.Job
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val ocrEngine: OcrEngine,
    private val repository: ReceiptRepository,
    private val quadDetector: ReceiptQuadDetector,
    private val cropper: ReceiptCropper,
    private val enhancer: DocumentEnhancer,
    private val imageStore: ReceiptImageStore
) : ViewModel() {

    private val parser = ReceiptParser()

    private val _state = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    private var processingJob: Job? = null
    private var lastSource: Bitmap? = null
    private var lastQuad: CropQuad? = null
    private var lastEditingState: ScanUiState.Editing? = null

    private val lineItemParser = LineItemParser()
    fun onImageScanned(bitmap: Bitmap) {
        processingJob?.cancel()
        processingJob = viewModelScope.launch {
            _state.value = ScanUiState.Detecting
            try {
                val prepared = withContext(Dispatchers.Default) {
                    val scaled = downscale(bitmap, MAX_SIDE)
                    val quad = quadDetector.suggest(scaled)
                        ?: defaultQuad(scaled.width, scaled.height)
                    scaled to quad
                }
                _state.value = ScanUiState.Cropping(prepared.first, prepared.second)
            } catch (e: CancellationException) {
                throw e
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
        lastSource = s.source
        lastQuad = quad

        processingJob?.cancel()
        processingJob = viewModelScope.launch {
            _state.value = ScanUiState.Scanning
            try {
                val (draft, display) = withContext(Dispatchers.Default) {
                    val cropped = cropper.crop(s.source, quad)
                    val ocrBitmap = enhancer.enhance(cropped, binarize = false)
                    val ocrResult = ocrEngine.recognize(ocrBitmap)
                    val raw = ocrResult.text
                    Log.d("OCR", raw)

                    val summary = parser.parse(raw)
                    val items = lineItemParser.parse(raw) { message ->
                        Log.d("ITEM_PARSE", message)
                    }
                    val draft = summary.copy(items = items)
                    logParseResult(raw, draft)
                    draft to ocrBitmap
                }
                _state.value = ScanUiState.Editing(draft, display)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ScanViewModel", "recognition failed", e)
                _state.value = ScanUiState.Error(R.string.scan_error_recognition)
            }
        }
    }


    private fun logParseResult(rawText: String, draft: ReceiptDraftModel) {
        Log.d("PARSE", "========== OCR LINES (${rawText.lines().size}) ==========")
        rawText.lines().forEachIndexed { index, line ->
            Log.d("PARSE", "%02d | %s".format(index, line))
        }

        Log.d("PARSE", "========== SUMMARY ==========")
        Log.d(
            "PARSE",
            "date=${draft.date} | sum=${draft.sum} | store=${draft.storeName} | category=${draft.category}",
        )

        Log.d("PARSE", "========== ITEMS (${draft.items.size}) ==========")
        draft.items.forEachIndexed { index, item ->
            Log.d(
                "PARSE",
                "[$index] name='${item.name}' | qty=${item.qty} | unit=${item.unitPrice} | total=${item.total}",
            )
        }

        val itemsTotal = draft.items.sumOf { it.total ?: 0L }
        val receiptSum = draft.sum ?: 0L
        Log.d("PARSE", "itemsTotal=$itemsTotal | receiptSum=$receiptSum | diff=${receiptSum - itemsTotal}")
        Log.d("PARSE", "============================================")
    }

    fun onDraftChanged(draft: ReceiptDraftModel) {
        val current = _state.value as? ScanUiState.Editing ?: return
        _state.value = ScanUiState.Editing(draft, current.bitmap)
    }

    fun onSave() {
        val editing = _state.value as? ScanUiState.Editing ?: return
        val draft = editing.draft
        val bitmap = editing.bitmap
        val date = draft.date ?: return
        val sum = draft.sum ?: return

        viewModelScope.launch {
            _state.value = ScanUiState.Saving
            var imagePath: String? = null

            try {
                imagePath = runCatching { imageStore.save(bitmap) }.getOrNull()

                withContext(Dispatchers.IO) {
                    repository.saveReceiptWithItems(
                        receipt = ReceiptModel(
                            date = date,
                            sum = sum,
                            storeName = draft.storeName,
                            category = draft.category,
                            imagePath = imagePath,
                        ),
                        items = draft.items,
                    )
                }
                _state.value = ScanUiState.Saved
            } catch (e: Exception) {
                withContext(Dispatchers.IO) { imageStore.delete(imagePath) }
                Log.e("ScanViewModel", "save failed", e)
                _state.value = ScanUiState.Error(R.string.scan_error_saving)
            }
        }
    }

    fun onBack(): Boolean {
        return when (_state.value) {
            ScanUiState.Detecting -> {
                processingJob?.cancel()
                onReset()
                true
            }

            ScanUiState.Scanning -> {
                processingJob?.cancel()
                restoreCroppingOrReset()
                true
            }

            ScanUiState.Saving -> {
                processingJob?.cancel()
                _state.value = lastEditingState ?: ScanUiState.Idle
                true
            }

            is ScanUiState.Editing -> {
                restoreCroppingOrReset()
                true
            }

            is ScanUiState.Cropping,
            is ScanUiState.Error -> {
                onReset()
                true
            }

            ScanUiState.Idle,
            ScanUiState.Saved -> {
                clearSession()
                false
            }
        }
    }
    private fun restoreCroppingOrReset() {
        val source = lastSource
        val quad = lastQuad
        if (source != null && quad != null) {
            _state.value = ScanUiState.Cropping(source, quad)
        } else {
            onReset()
        }
    }

    fun onReset() {
        processingJob?.cancel()
        clearSession()
        _state.value = ScanUiState.Idle
    }

    private fun clearSession() {
        lastSource = null
        lastQuad = null
        lastEditingState = null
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

    fun onRedetectQuad() {
        val s = _state.value as? ScanUiState.Cropping ?: return
        viewModelScope.launch {
            val newQuad = withContext(Dispatchers.Default) {
                quadDetector.suggest(s.source)
                    ?: defaultQuad(s.source.width, s.source.height)
            }
            _state.value = s.copy(
                quad = newQuad,
                revision = s.revision + 1,
            )
        }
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