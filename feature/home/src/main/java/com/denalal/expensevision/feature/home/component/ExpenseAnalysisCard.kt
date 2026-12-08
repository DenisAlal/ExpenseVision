package com.denalal.expensevision.feature.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.denalal.expensevision.feature.home.R
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path

@Composable
fun ExpenseAnalysisCard(
    modifier: Modifier = Modifier,
    sum: String,
    stats: String,
    isIncreased: Boolean
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceTint,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 24.dp, horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),

            ) {
            Text(
                text = stringResource(R.string.spent_during_the_month),
                style = MaterialTheme.typography.titleLarge,
                color = LocalContentColor.current.copy(alpha = 0.8f)
            )
            Text(
                text = buildAnnotatedString {
                    append(sum)
                    withStyle(
                        style = MaterialTheme.typography.bodyLarge.toSpanStyle().copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = LocalContentColor.current.copy(alpha = 0.8f)
                        )
                    ) {
                        append("₽")
                    }
                },
                style = MaterialTheme.typography.headlineLarge,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = LocalContentColor.current.copy(alpha = 0.15f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val color = LocalContentColor.current
                    Canvas(modifier = Modifier.size(width = 10.dp, height = 7.dp)) {
                        val path = Path().apply {
                            if (isIncreased) {
                                moveTo(size.width / 2f, 0f)
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                            } else {
                                moveTo(0f, 0f)
                                lineTo(size.width, 0f)
                                lineTo(size.width / 2f, size.height)
                            }
                            close()
                        }
                        drawPath(path = path, color = color)
                    }
                    Text(
                        text = stats,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}