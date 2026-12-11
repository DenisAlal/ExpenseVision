package com.denalal.expensevision.core.designsystem.text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat

@Composable
fun formatMoney(minor: Long): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(minor, locale) {
        val formattedNumber = NumberFormat.getNumberInstance(locale)
            .apply {
                minimumFractionDigits = 0
                maximumFractionDigits = 0
                roundingMode = RoundingMode.HALF_UP
            }
            .format(BigDecimal.valueOf(minor, 2))
        "$formattedNumber"
    }
}