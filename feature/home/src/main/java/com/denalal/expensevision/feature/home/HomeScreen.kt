package com.denalal.expensevision.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denalal.expensevision.feature.home.component.ExpenseAnalysisCard
import com.denalal.expensevision.feature.home.component.formatMoney

@Composable
fun HomeScreen(vm: HomeViewModel = hiltViewModel()) {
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

        is HomeUIState.Success -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                ExpenseAnalysisCard(
                    sum = formatMoney(s.monthTotal),
                    stats = "12% к октябрю",
                    isIncreased = true
                )

                Spacer(Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(s.receipts, key = { it.id }) { receipt ->
                        Text(
                            text = receipt.storeName + " " + stringResource(
                                R.string.home_amount_rub,
                                formatMoney(receipt.sum)
                            ),
                        )
                    }
                }
            }
        }
    }
}
