package com.denalal.expensevision.feature.analytics

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denalal.expensevision.core.model.AnalyticsFilters
import com.denalal.expensevision.core.model.AnalyticsPeriod
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.fromDate
import com.denalal.expensevision.core.model.previous
import com.denalal.expensevision.core.model.repository.ReceiptRepository
import com.denalal.expensevision.core.model.toDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlin.math.roundToInt

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    repository: ReceiptRepository,
    clock: Clock,
) : ViewModel() {
    private val currentMonth: YearMonth = YearMonth.now(clock)

    private val months: List<YearMonth> =
        (0 until 12)
            .map { currentMonth.minusMonths(it.toLong()) }
            .reversed()

    private val filters = MutableStateFlow(
        AnalyticsFilters(
            period = AnalyticsPeriod.Month(currentMonth),
        )
    )
    private val contentFlow: Flow<AnalyticsUIState> = filters
        .flatMapLatest { f ->
            val from = f.period.fromDate.toEpochDay()
            val to = f.period.toDate.toEpochDay()

            val previousPeriod = f.period.previous
            val prevFrom = previousPeriod.fromDate.toEpochDay()
            val prevTo = previousPeriod.toDate.toEpochDay()
            combine(
                repository.observeTotal(from, to, category = null),
                repository.observeTotal(prevFrom, prevTo, category = null),
                repository.observeCategoryTotals(from, to),
                repository.observeReceipts(from, to, category = f.category)
            ) { total, previousTotal, categoryRows, receipts ->
                val categories = categoryRows.mapNotNull { row ->
                    val category = runCatching {
                        CategoryType.valueOf(row.category)
                    }.getOrNull() ?: return@mapNotNull null

                    CategorySummary(
                        category = category,
                        total = row.total,
                        share = if (total > 0) row.total.toFloat() / total else 0f,
                    )
                }
                AnalyticsUIState.Success(
                    period = f.period,
                    total = total,
                    previousTotal = previousTotal,
                    deltaPercent = if (previousTotal > 0) {
                        ((total - previousTotal) * 100.0 / previousTotal).roundToInt()
                    } else {
                        null
                    },
                    categories = categories,
                    receipts = receipts,
                    selectedCategory = f.category,
                    availableCategories = categories.map { it.category },
                    months = months,
                )
            }
        }
    val state: StateFlow<AnalyticsUIState> = contentFlow
        .catch { e ->
            Log.e("AnalyticsViewModel", "load failed", e)
            emit(AnalyticsUIState.Error(e.message))
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AnalyticsUIState.Loading,
        )

    fun onMonthSelected(month: YearMonth) =
        filters.update {
            it.copy(period = AnalyticsPeriod.Month(month))
        }

    fun onRangeSelected(from: LocalDate, to: LocalDate) {
        val start = if (from <= to) from else to
        val end = if (from <= to) to else from
        filters.update {
            it.copy(period = AnalyticsPeriod.Range(start, end))
        }
    }

    fun onCategorySelected(category: CategoryType?) =
        filters.update { it.copy(category = category) }
}