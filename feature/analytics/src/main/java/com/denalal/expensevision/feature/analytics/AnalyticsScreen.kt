package com.denalal.expensevision.feature.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denalal.expensevision.core.designsystem.button.CircleBackButton
import com.denalal.expensevision.core.designsystem.receipt.ReceiptCard
import com.denalal.expensevision.core.model.AnalyticsPeriod
import com.denalal.expensevision.feature.analytics.component.RangePickerDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.TextButton
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import com.denalal.expensevision.core.designsystem.text.formatMoney
import com.denalal.expensevision.core.designsystem.text.monthYearLabel
import com.denalal.expensevision.feature.analytics.component.CategoryDonutChart
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import com.denalal.expensevision.core.designsystem.R as RD
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.feature.analytics.component.CategoryLegend

private val RangeDateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy")

@Composable
fun AnalyticsScreen(
    onNavigateBack: () -> Unit,
    onReceiptClick: (Long) -> Unit,
    topPadding: Dp,
    bottomBarPadding: Dp,
    viewModel: AnalyticsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        AnalyticsUIState.Idle,
        AnalyticsUIState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is AnalyticsUIState.Error -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.analytics_error))
            }
        }

        is AnalyticsUIState.Success -> AnalyticsContent(
            state = s,
            viewModel = viewModel,
            onNavigateBack = onNavigateBack,
            onReceiptClick = onReceiptClick,
            topPadding = topPadding,
            bottomBarPadding = bottomBarPadding,
        )


    }
}

@Composable
private fun AnalyticsContent(
    state: AnalyticsUIState.Success,
    viewModel: AnalyticsViewModel,
    onNavigateBack: () -> Unit,
    onReceiptClick: (Long) -> Unit,
    topPadding: Dp,
    bottomBarPadding: Dp,
) {
    var showRangePicker by remember { mutableStateOf(false) }
    val selectedMonth = (state.period as? AnalyticsPeriod.Month)?.yearMonth

    LaunchedEffect(state.selectedCategory, state.availableCategories) {
        val selected = state.selectedCategory
        if (selected != null && selected !in state.availableCategories) {
            viewModel.onCategorySelected(null)
        }
    }

    if (showRangePicker) {
        RangePickerDialog(
            initial = state.period as? AnalyticsPeriod.Range,
            onDismiss = { showRangePicker = false },
            onConfirm = { from, to ->
                viewModel.onRangeSelected(from, to)
                showRangePicker = false
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topPadding + 8.dp,
            bottom = bottomBarPadding + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Header(
                onBack = onNavigateBack,
                onPeriodClick = { showRangePicker = true },
            )
        }

        if (selectedMonth != null) {
            item {
                MonthSelector(
                    months = state.months,
                    selected = selectedMonth,
                    onSelect = viewModel::onMonthSelected,
                )
            }
        } else {
            item {
                AssistChip(
                    onClick = { viewModel.onMonthSelected(state.months.last()) },
                    label = { Text(periodLabel(state.period)) },
                    trailingIcon = {
                        Icon(Icons.Default.Close, contentDescription = null)
                    },
                )
            }
        }

        item { SummaryCard(state = state, onCategoryClick = viewModel::onCategorySelected) }

        item { SectionTitle(stringResource(R.string.analytics_expenses)) }

        if (state.receipts.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.analytics_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        } else {
            items(
                items = state.receipts,
                key = { "receipt_${it.id}" },
            ) { receipt ->
                ReceiptCard(
                    receipt = receipt,
                    onClick = { onReceiptClick(receipt.id) },
                )
            }
        }
    }
}

@Composable
private fun Header(
    onBack: () -> Unit,
    onPeriodClick: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleBackButton(onClick = onBack)
        Spacer(Modifier.width(12.dp))
        Text(
            text = stringResource(R.string.analytics_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onPeriodClick) {
            Text(stringResource(R.string.analytics_period))
        }
    }
}

@Composable
private fun MonthSelector(
    months: List<YearMonth>,
    selected: YearMonth,
    onSelect: (YearMonth) -> Unit,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selected, months) {
        val index = months.indexOf(selected)
        if (index >= 0) {
            listState.animateScrollToItem(index)
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = { onSelect(selected.minusMonths(1)) },
            enabled = selected > months.first(),
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
        }

        LazyRow(
            state = listState,
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(months, key = { it.toString() }) { month ->
                FilterChip(
                    selected = month == selected,
                    onClick = { onSelect(month) },
                    label = { Text(monthShortLabel(month)) },
                )
            }
        }

        IconButton(
            onClick = { onSelect(selected.plusMonths(1)) },
            enabled = selected < months.last(),
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun SummaryCard(
    state: AnalyticsUIState.Success,
    onCategoryClick: (CategoryType?) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.analytics_spent_period),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = stringResource(
                    RD.string.receipt_amount_rub,
                    formatMoney(state.total),
                ),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (state.deltaPercent != null) {
                val sign = if (state.deltaPercent > 0) "▲" else "▼"
                Text(
                    text = stringResource(
                        R.string.analytics_delta,
                        sign,
                        abs(state.deltaPercent),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.deltaPercent > 0) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                )
            }
            Spacer(Modifier.height(20.dp))
            CategoryDonutChart(
                categories = state.categories,
                total = state.total,
                selectedCategory = state.selectedCategory,
                onCategoryClick = { category ->
                    onCategoryClick(
                        if (state.selectedCategory == category) null else category
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
            )
            Spacer(Modifier.height(20.dp))
            CategoryLegend(
                categories = state.categories,
                selectedCategory = state.selectedCategory,
                onCategoryClick = onCategoryClick,
            )
        }
    }
}


@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
private fun periodLabel(period: AnalyticsPeriod): String = when (period) {
    is AnalyticsPeriod.Month -> monthYearLabel(period.yearMonth)
    is AnalyticsPeriod.Range ->
        "${period.from.format(RangeDateFormat)} — ${period.to.format(RangeDateFormat)}"
}

@Composable
private fun monthShortLabel(month: YearMonth): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(month, locale) {
        month.format(DateTimeFormatter.ofPattern("LLL", locale))
    }
}