package com.denalal.expensevision.feature.analytics

import com.denalal.expensevision.core.model.AnalyticsPeriod
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.ReceiptModel
import java.time.YearMonth

sealed class AnalyticsUIState {
    data object Idle : AnalyticsUIState()
    data object Loading : AnalyticsUIState()
    data class Success(
        val period: AnalyticsPeriod,
        val total: Long,
        val previousTotal: Long,
        val deltaPercent: Int?,
        val categories: List<CategorySummary>,
        val receipts: List<ReceiptModel>,
        val selectedCategory: CategoryType?,
        val availableCategories: List<CategoryType>,
        val months: List<YearMonth>,
    ) : AnalyticsUIState()
    data class Error(val message: String?) : AnalyticsUIState()
}
data class CategorySummary(
    val category: CategoryType,
    val total: Long,
    val share: Float,
)