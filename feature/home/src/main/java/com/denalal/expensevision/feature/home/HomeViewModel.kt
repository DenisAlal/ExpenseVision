package com.denalal.expensevision.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.HomeFilters
import com.denalal.expensevision.core.model.ReceiptSort
import com.denalal.expensevision.core.model.applyFilters
import com.denalal.expensevision.core.model.repository.ReceiptRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate

@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: ReceiptRepository
) : ViewModel() {
    private val filters = MutableStateFlow(HomeFilters())
    private val contentFlow: Flow<HomeUIState> = combine(
        repository.observeAll(),
        filters,
    ) { receipts, f ->
        val visible = receipts.applyFilters(f)
        val now = LocalDate.now()
        val monthTotal = visible
            .filter { it.date.year == now.year && it.date.monthValue == now.monthValue }
            .sumOf { it.sum }

        HomeUIState.Success(
            receipts = visible,
            monthTotal = monthTotal,
            filters = f,
        )
    }
    val state: StateFlow<HomeUIState> = contentFlow
        .catch { e -> emit(HomeUIState.Error(e.message)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUIState.Loading,
        )
    fun onSortChange(sort: ReceiptSort) = filters.update { it.copy(sort = sort) }
    fun onCategoryChange(category: CategoryType?) = filters.update { it.copy(category = category) }
    fun onQueryChange(query: String) = filters.update { it.copy(query = query) }

}