package com.denalal.expensevision.feature.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.HomeFilters
import com.denalal.expensevision.core.model.repository.ReceiptRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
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
import java.time.YearMonth
import kotlin.math.roundToInt
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: ReceiptRepository,
    clock: Clock,
) : ViewModel() {
    private val currentMonth: YearMonth = YearMonth.now(clock)
    private val preMonth = currentMonth.minusMonths(1)
    private val from = currentMonth.atDay(1).toEpochDay()
    private val to = currentMonth.atEndOfMonth().toEpochDay()
    private val prevFrom = preMonth.atDay(1).toEpochDay()
    private val prevTo = preMonth.atEndOfMonth().toEpochDay()
    private val filters = MutableStateFlow(HomeFilters())

    private val contentFlow: Flow<HomeUIState> = filters
        .flatMapLatest { f ->
            combine(
                repository.observeTotal(from, to, f.category),
                repository.observeTotal(prevFrom, prevTo, f.category),
                repository.observeDailyTotals(from, to, f.category),
                repository.observeRecent(limit = 10, category = f.category),
                repository.observeCategories(from = from, to = to),
            ) { current, previous, daily, recent, categories ->
                HomeUIState.Success(
                    receipts = recent,
                    monthTotal = current,
                    curMonth = currentMonth,
                    prevMonth = preMonth,
                    analyzePercent = if (previous > 0) ((current - previous) * 100.0 / previous).roundToInt() else null,
                    dailyTotals = daily,
                    filters = f,
                    availableCategories = categories,
                )
            }
        }

    val state: StateFlow<HomeUIState> = contentFlow
        .catch { e ->
            Log.e("HomeViewModel", "load failed", e)
            emit(HomeUIState.Error(e.message))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUIState.Loading)
    fun onCategoryChange(category: CategoryType?) =
        filters.update { it.copy(category = category) }
}