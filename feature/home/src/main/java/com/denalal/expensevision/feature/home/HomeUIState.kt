package com.denalal.expensevision.feature.home

import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.HomeFilters
import com.denalal.expensevision.core.model.ReceiptModel
import java.time.YearMonth

sealed class HomeUIState {
    data object Idle : HomeUIState()
    data object Loading : HomeUIState()
    data class Success(
        val receipts: List<ReceiptModel>,
        val monthTotal: Long,
        val curMonth: YearMonth,
        val prevMonth: YearMonth,
        val analyzePercent: Int?,
        val filters: HomeFilters,
        val dailyTotals: List<Long>,
        val availableCategories: List<CategoryType>,
    ) : HomeUIState()
    data class Error(val message: String?) : HomeUIState()
}