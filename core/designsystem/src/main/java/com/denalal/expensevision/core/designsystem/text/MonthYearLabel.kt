package com.denalal.expensevision.core.designsystem.text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.time.YearMonth

@Composable
fun monthYearLabel(month: YearMonth): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(month, locale) {
        month.toMonthYear(locale)
    }
}