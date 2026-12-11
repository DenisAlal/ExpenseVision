package com.denalal.expensevision.core.model

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

sealed interface AnalyticsPeriod {
    data class Month(val yearMonth: YearMonth) : AnalyticsPeriod
    data class Range(val from: LocalDate, val to: LocalDate) : AnalyticsPeriod
}

val AnalyticsPeriod.fromDate: LocalDate
    get() = when (this) {
        is AnalyticsPeriod.Month -> yearMonth.atDay(1)
        is AnalyticsPeriod.Range -> from
    }

val AnalyticsPeriod.toDate: LocalDate
    get() = when (this) {
        is AnalyticsPeriod.Month -> yearMonth.atEndOfMonth()
        is AnalyticsPeriod.Range -> to
    }

val AnalyticsPeriod.previous: AnalyticsPeriod
    get() = when (this) {
        is AnalyticsPeriod.Month ->
            AnalyticsPeriod.Month(yearMonth.minusMonths(1))

        is AnalyticsPeriod.Range -> {
            val days = ChronoUnit.DAYS.between(from, to) + 1
            AnalyticsPeriod.Range(
                from = from.minusDays(days),
                to = to.minusDays(days),
            )
        }
    }