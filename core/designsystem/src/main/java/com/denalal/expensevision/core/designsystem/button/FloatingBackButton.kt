package com.denalal.expensevision.core.designsystem.button

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FloatingBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CircleBackButton(
        onClick = onClick,
        modifier = modifier
            .statusBarsPadding()
            .padding(start = 16.dp, top = 12.dp),
    )
}