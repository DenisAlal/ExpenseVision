package com.denalal.expensevision.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denalal.expensevision.feature.home.component.CategoryFilterRow
import com.denalal.expensevision.feature.home.component.MonthAnalyticsCard
import com.denalal.expensevision.core.designsystem.receipt.ReceiptCard
import com.denalal.expensevision.core.designsystem.text.monthYearLabel

@Composable
fun HomeScreen(
    topPadding: Dp,
    bottomBarPadding: Dp,
    onAnalyticsClick: () -> Unit,
    onReceiptClick: (Long) -> Unit,
    vm: HomeViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()

    when (val s = state) {
        HomeUIState.Idle, HomeUIState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is HomeUIState.Error -> {
            Text(s.message ?: "…")
        }

        is HomeUIState.Success -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 8.dp,
                end = 8.dp,
                top = topPadding,
                bottom = bottomBarPadding + 8.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                Text(
                    monthYearLabel(s.curMonth),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                MonthAnalyticsCard(
                    monthTotal = s.monthTotal,
                    deltaPercent = s.analyzePercent,
                    prevMonth = s.prevMonth,
                    dailyTotals = s.dailyTotals,
                    onAnalyticsClick =  onAnalyticsClick
                )
                Spacer(Modifier.height(4.dp))
            }
            item {
                CategoryFilterRow(
                    categories = s.availableCategories,
                    selected = s.filters.category,
                    onSelect = vm::onCategoryChange,
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.home_recent_receipts),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onAnalyticsClick) {
                        Text(
                            stringResource(R.string.home_filter_all),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            items(s.receipts, key = { it.id }) { receipt ->
                ReceiptCard(
                    receipt = receipt,
                    onClick = { onReceiptClick(receipt.id) },
                )
            }
        }


    }
}