package com.denalal.expensevision.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import com.denalal.expensevision.core.designsystem.theme.AnalyticsCardCaption
import com.denalal.expensevision.core.designsystem.theme.AnalyticsCardContent
import com.denalal.expensevision.core.designsystem.theme.AnalyticsCardGradient
import com.denalal.expensevision.core.designsystem.theme.AnalyticsCardPositive
import com.denalal.expensevision.core.designsystem.theme.AnalyticsCardSpark
import com.denalal.expensevision.core.designsystem.theme.AnalyticsCardWarning
import com.denalal.expensevision.core.designsystem.text.formatMoney
import com.denalal.expensevision.feature.home.R
import java.time.YearMonth
import kotlin.math.abs
import androidx.compose.ui.platform.LocalResources

@Composable
fun MonthAnalyticsCard(
    monthTotal: Long,
    deltaPercent: Int?,
    prevMonth: YearMonth,
    dailyTotals: List<Long>,
    modifier: Modifier = Modifier,
    onAnalyticsClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onAnalyticsClick)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(24.dp),
            )
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(AnalyticsCardGradient))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.spent_during_the_month),
                color = AnalyticsCardCaption,
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 0.8.sp,
            )
            Text(
                text = formatMoneyAnnotated(
                    amount = formatMoney(monthTotal),
                    currencySize = 22.sp,
                ),
                color = AnalyticsCardContent,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                DeltaChip(deltaPercent, prevMonth)
                Spacer(Modifier.weight(1f))
                Sparkline(
                    values = dailyTotals,
                    modifier = Modifier.size(width = 96.dp, height = 40.dp),
                )
            }
        }
    }
}

@Composable
fun formatMoneyAnnotated(
    amount: String,
    currencySize: TextUnit = 22.sp,
): AnnotatedString {
    return buildAnnotatedString {
        append(amount)
        withStyle(
            style = SpanStyle(
                fontSize = currencySize,
                fontWeight = FontWeight.SemiBold,
            )
        ) {
            append("\u00A0₽")
        }
    }
}

@Composable
fun DeltaChip(deltaPercent: Int?, prevMonth: YearMonth) {
    if (deltaPercent == null) return
    val up = deltaPercent > 0
    val tint = if (up) AnalyticsCardWarning else AnalyticsCardPositive
    val sign = if (up) "▲" else "▼"

    val monthName = LocalResources.current
        .getStringArray(R.array.month_names_dative)[prevMonth.monthValue - 1]

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "$sign " + stringResource(
                R.string.home_delta,
                abs(deltaPercent),
                monthName,
            ),
            color = tint,
            style = MaterialTheme.typography.labelMedium
        )
    }
}


@Composable
fun Sparkline(values: List<Long>, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        if (values.size < 2) return@Canvas
        val max = values.maxOrNull()?.coerceAtLeast(1L)?.toFloat() ?: 1f
        val stepX = size.width / (values.size - 1)

        val pts = values.mapIndexed { i, v ->
            Offset(
                x = i * stepX,
                y = size.height - (v / max) * size.height,
            )
        }

        val line = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            pts.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val fill = Path().apply {
            addPath(line)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }

        drawPath(
            path = fill,
            brush = Brush.verticalGradient(
                listOf(AnalyticsCardSpark.copy(alpha = 0.45f), Color.Transparent),
            ),
        )
        drawPath(
            path = line,
            color = AnalyticsCardSpark,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}