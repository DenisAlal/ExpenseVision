package com.denalal.expensevision.feature.settings.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

enum class SegmentedPillSize(
    val height: Dp,
    val minWidth: Dp,
    val innerPadding: Dp,
    val textStyle: @Composable () -> TextStyle,
) {
    SM(
        height = 36.dp,
        minWidth = 120.dp,
        innerPadding = 3.dp,
        textStyle = { MaterialTheme.typography.labelMedium }
    ),
    MD(
        height = 44.dp,
        minWidth = 150.dp,
        innerPadding = 4.dp,
        textStyle = { MaterialTheme.typography.labelLarge }
    ),
    LG(
        height = 52.dp,
        minWidth = 180.dp,
        innerPadding = 4.dp,
        textStyle = { MaterialTheme.typography.titleSmall }
    )
}

@Composable
fun <T> SegmentedPill(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    size: SegmentedPillSize = SegmentedPillSize.MD,
) {
    val selectedIndex = options.indexOf(selected).coerceAtLeast(0)
    val haptics = LocalHapticFeedback.current
    val outerShape = RoundedCornerShape(size.height / 2)
    val innerShape = RoundedCornerShape((size.height - size.innerPadding * 2) / 2)

    BoxWithConstraints(
        modifier = modifier
            .widthIn(min = size.minWidth)
            .height(size.height)
            .clip(outerShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        val segmentWidthPx = constraints.maxWidth.toFloat() / options.size

        val offsetX = animateFloatAsState(
            targetValue = selectedIndex * segmentWidthPx,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            label = "pillOffset",
        )

        Box(
            modifier = Modifier
                .fillMaxWidth(1f / options.size)
                .fillMaxHeight()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .padding(size.innerPadding)
                .clip(innerShape)
                .background(MaterialTheme.colorScheme.surfaceTint),
        )

        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { index, option ->
                val isSelected = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onSecondary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "pillText",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (!isSelected) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSelect(option)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label(option),
                        color = textColor,
                        style = size.textStyle(),
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}