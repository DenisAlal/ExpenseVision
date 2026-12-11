package com.denalal.expensevision.feature.analytics.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.denalal.expensevision.core.designsystem.category.labelRes
import com.denalal.expensevision.core.designsystem.category.tint
import com.denalal.expensevision.core.designsystem.text.formatMoney
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.feature.analytics.CategorySummary
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import com.denalal.expensevision.core.designsystem.R as RD

@Composable
fun CategoryDonutChart(
    categories: List<CategorySummary>,
    total: Long,
    selectedCategory: CategoryType?,
    onCategoryClick: (CategoryType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val haloColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)

    val strokeWidth = 24.dp
    val haloWidth = 28.dp
    val gapDegrees = if (categories.size > 1) 2.5f else 0f
    val sum = categories.sumOf { it.total }.coerceAtLeast(1L).toFloat()

    val selectedSummary = categories.firstOrNull {
        it.category == selectedCategory
    }

    val centerTitle = if (selectedSummary != null) {
        stringResource(selectedSummary.category.labelRes())
    } else {
        stringResource(RD.string.analytics_total)
    }

    val centerAmount = selectedSummary?.total ?: total

    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
                .pointerInput(categories) {
                    detectTapGestures { tap ->
                        val radius = size.width / 2f
                        val center = Offset(radius, size.height / 2f)
                        val dx = tap.x - center.x
                        val dy = tap.y - center.y
                        val distance = hypot(dx, dy)

                        if (distance < radius * 0.55f || distance > radius) {
                            return@detectTapGestures
                        }

                        val angle = (
                                atan2(dy, dx) * 180f / PI.toFloat() + 90f + 360f
                                ) % 360f

                        var startAngle = 0f
                        for (summary in categories) {
                            val sweep = summary.total / sum * 360f
                            if (angle >= startAngle && angle < startAngle + sweep) {
                                onCategoryClick(summary.category)
                                break
                            }
                            startAngle += sweep
                        }
                    }
                },
        ) {
            if (categories.isEmpty()) {
                drawArc(
                    color = emptyColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth.toPx()),
                )
            } else {
                var start = -90f
                categories.forEach { summary ->
                    val sweep = summary.total / sum * 360f
                    if (summary.category == selectedCategory) {
                        drawArc(
                            color = haloColor,
                            startAngle = start + gapDegrees / 2f,
                            sweepAngle = sweep - gapDegrees,
                            useCenter = false,
                            style = Stroke(width = haloWidth.toPx()),
                        )
                    }
                    start += sweep
                }

                start = -90f
                categories.forEach { summary ->
                    val sweep = summary.total / sum * 360f
                    val selected = summary.category == selectedCategory

                    drawArc(
                        color = summary.category.tint().copy(
                            alpha = when {
                                selectedCategory == null -> 1f
                                selected -> 1f
                                else -> 0.35f
                            }
                        ),
                        startAngle = start + gapDegrees / 2f,
                        sweepAngle = sweep - gapDegrees,
                        useCenter = false,
                        style = Stroke(width = strokeWidth.toPx()),
                    )

                    start += sweep
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(
                    RD.string.receipt_amount_rub,
                    formatMoney(centerAmount),
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}