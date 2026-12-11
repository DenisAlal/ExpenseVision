package com.denalal.expensevision.core.designsystem.receipt

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.denalal.expensevision.core.designsystem.R
import com.denalal.expensevision.core.designsystem.category.labelRes
import com.denalal.expensevision.core.designsystem.text.formatMoney
import com.denalal.expensevision.core.designsystem.text.toDayMonth
import com.denalal.expensevision.core.model.ReceiptModel
private val cardShape = RoundedCornerShape(24.dp)
@Composable
fun ReceiptCard(
    receipt: ReceiptModel,
    onClick: (() -> Unit)? = null,
) {
    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        ) {
            ReceiptIcon(receipt.category, 48.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = receipt.storeName + " ",
                )
                Text(
                    text = stringResource(
                        R.string.receipt_item_line,
                        receipt.date.toDayMonth(),
                        stringResource(receipt.category.labelRes())
                    )
                )
            }
            Text(
                stringResource(
                    R.string.receipt_amount_rub,
                    formatMoney(receipt.sum)
                ),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }

}