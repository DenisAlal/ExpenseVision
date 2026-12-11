package com.denalal.expensevision.core.designsystem.receipt

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.denalal.expensevision.core.designsystem.category.icon
import com.denalal.expensevision.core.designsystem.category.labelRes
import com.denalal.expensevision.core.designsystem.category.tint
import com.denalal.expensevision.core.model.CategoryType

@Composable
fun ReceiptIcon(category: CategoryType, size: Dp, modifier: Modifier = Modifier) {
    val tint = category.tint()
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(13.dp))
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = category.icon(),
            contentDescription = stringResource(category.labelRes()),
            tint = tint,
            modifier = Modifier.size(size / 2),
        )
    }
}