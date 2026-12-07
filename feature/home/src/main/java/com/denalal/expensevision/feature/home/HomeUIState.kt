package com.denalal.expensevision.feature.home

import com.denalal.expensevision.core.model.HomeFilters
import com.denalal.expensevision.core.model.ReceiptModel

sealed class HomeUIState {
    data object Idle : HomeUIState()
    data object Loading : HomeUIState()
    data class Success(
        val receipts: List<ReceiptModel>,
        val monthTotal: Long,
        val filters: HomeFilters
    ) : HomeUIState()
    data class Error(val message: String?) : HomeUIState()
}