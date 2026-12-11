package com.denalal.expensevision.feature.details

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denalal.expensevision.core.database.storage.ReceiptImageStore
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.ReceiptItemModel
import com.denalal.expensevision.core.model.ReceiptModel
import com.denalal.expensevision.core.model.repository.ReceiptRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ReceiptDetailsUiState(
    val isLoading: Boolean = true,
    val receipt: ReceiptModel? = null,
    val draft: ReceiptModel? = null,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
    val error: ReceiptDetailsError? = null,
)

enum class ReceiptDetailsError {
    LOAD,
    SAVE,
    DELETE,
    NOT_FOUND,
}

@HiltViewModel
class ReceiptDetailsViewModel @Inject constructor(
    private val repository: ReceiptRepository,
    private val imageStore: ReceiptImageStore,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val receiptId: Long = savedStateHandle.get<Long>("receiptId") ?: 0L

    private val _state = MutableStateFlow(ReceiptDetailsUiState())
    val state = _state.asStateFlow()

    init {
        if (receiptId <= 0L) {
            _state.value = ReceiptDetailsUiState(
                isLoading = false,
                error = ReceiptDetailsError.NOT_FOUND,
            )
        } else {
            viewModelScope.launch {
                repository.observeById(receiptId)
                .catch { error ->
                    Log.e("ReceiptDetailsViewModel", "load failed", error)
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = ReceiptDetailsError.LOAD,
                        )
                    }
                }
                .collect { receipt ->
                    _state.update { current ->
                        when {
                            receipt == null -> current.copy(
                                isLoading = false,
                                receipt = null,
                                draft = null,
                                error = ReceiptDetailsError.NOT_FOUND,
                            )

                            current.isEditing -> current.copy(
                                isLoading = false,
                                receipt = receipt,
                            )

                            else -> current.copy(
                                isLoading = false,
                                receipt = receipt,
                                draft = receipt,
                                error = null,
                            )
                        }
                    }
                }
            }
        }
    }

    fun startEditing() {
        _state.update { current ->
            if (current.receipt == null ||
                current.isSaving ||
                current.isDeleting
            ) {
                current
            } else {
                current.copy(
                    isEditing = true,
                    draft = current.receipt,
                    error = null,
                )
            }
        }
    }

    fun cancelEditing() {
        _state.update { current ->
            current.copy(
                isEditing = false,
                draft = current.receipt,
            )
        }
    }

    fun onStoreNameChange(value: String) = updateDraft {
        it.copy(storeName = value.ifBlank { null })
    }

    fun onSumChange(value: Long) = updateDraft {
        it.copy(sum = value)
    }

    fun onDateChange(value: LocalDate) = updateDraft {
        it.copy(date = value)
    }

    fun onCategoryChange(value: CategoryType) = updateDraft {
        it.copy(category = value)
    }

    fun onItemsChange(value: List<ReceiptItemModel>) = updateDraft {
        it.copy(items = value)
    }

    fun save() {
        val draft = _state.value.draft ?: return
        if (_state.value.isSaving) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }

            runCatching {
                repository.updateReceiptWithItems(
                    receipt = draft,
                    items = draft.items,
                )
            }.onSuccess {
                _state.update {
                    it.copy(
                        isSaving = false,
                        isEditing = false,
                        receipt = draft,
                        draft = draft,
                    )
                }
            }.onFailure { error ->
                Log.e("ReceiptDetailsViewModel", "save failed", error)
                _state.update {
                    it.copy(
                        isSaving = false,
                        error = ReceiptDetailsError.SAVE,
                    )
                }
            }
        }
    }

    fun delete() {
        val receipt = _state.value.receipt ?: return
        if (_state.value.isDeleting) return

        viewModelScope.launch {
            _state.update { it.copy(isDeleting = true, error = null) }

            runCatching {
                repository.deleteReceipt(receipt.id)
            }.onSuccess {
                imageStore.delete(receipt.imagePath)
                _state.update {
                    it.copy(
                        isDeleting = false,
                        isDeleted = true,
                    )
                }
            }.onFailure { error ->
                Log.e("ReceiptDetailsViewModel", "delete failed", error)
                _state.update {
                    it.copy(
                        isDeleting = false,
                        error = ReceiptDetailsError.DELETE,
                    )
                }
            }
        }
    }

    private fun updateDraft(transform: (ReceiptModel) -> ReceiptModel) {
        _state.update { current ->
            val draft = current.draft
            if (!current.isEditing || draft == null) {
                current
            } else {
                current.copy(draft = transform(draft))
            }
        }
    }
}
