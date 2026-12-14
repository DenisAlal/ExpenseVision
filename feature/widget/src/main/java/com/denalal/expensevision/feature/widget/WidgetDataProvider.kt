package com.denalal.expensevision.feature.widget

import android.content.Context
import com.denalal.expensevision.core.model.repository.ReceiptRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.flow.first
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class WidgetDataProvider @Inject constructor(
    private val repository: ReceiptRepository,
    @ApplicationContext private val context: Context,
) {
    suspend fun currentMonth(): WidgetData {
        val month = YearMonth.now()
        val locale = Locale.getDefault()

        val total = repository.observeTotal(
            from = month.atDay(1).toEpochDay(),
            to = month.atEndOfMonth().toEpochDay(),
        ).first()

        val amount = NumberFormat.getNumberInstance().apply {
            maximumFractionDigits = 0
        }.format(BigDecimal.valueOf(total, 2))

        val monthLabel = month
            .format(DateTimeFormatter.ofPattern("LLLL yyyy", locale))
            .replaceFirstChar { char ->
                if (char.isLowerCase()) char.titlecase(locale) else char.toString()
            }
        val monthShortLabel = month
            .format(DateTimeFormatter.ofPattern("LLL yyyy", locale))
            .replaceFirstChar { char ->
                if (char.isLowerCase()) char.titlecase(locale) else char.toString()
            }
        return WidgetData(
            monthLabel = monthLabel,
            monthShortLabel = monthShortLabel,
            totalText = context.getString(R.string.widget_amount, amount),
        )
    }
}

data class WidgetData(
    val monthLabel: String,
    val monthShortLabel: String,
    val totalText: String,
)