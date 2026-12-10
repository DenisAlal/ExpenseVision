package com.denalal.expensevision.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.denalal.expensevision.core.designsystem.category.labelRes
import com.denalal.expensevision.core.designsystem.text.toDayMonth
import com.denalal.expensevision.core.model.ReceiptModel
import com.denalal.expensevision.feature.home.R
private val cardShape = RoundedCornerShape(24.dp)
@Composable
fun ReceiptCard(receipt: ReceiptModel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                2.dp,
                shape = cardShape,
                spotColor = MaterialTheme.colorScheme.onSurface,
            )
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ReceiptIcon(receipt.category, 48.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = receipt.storeName + " ",
                )
                Text(
                    text = stringResource(
                        R.string.home_receipt_item_line,
                        receipt.date.toDayMonth(),
                        stringResource(receipt.category.labelRes())
                    )
                )
            }
            Text(
                stringResource(
                    R.string.home_amount_rub,
                    formatMoney(receipt.sum)
                ),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }

}