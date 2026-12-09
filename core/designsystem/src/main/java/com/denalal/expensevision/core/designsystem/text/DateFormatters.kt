package com.denalal.expensevision.core.designsystem.text

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DayMonth = DateTimeFormatter.ofPattern("dd.MM")

private val MonthYearPattern = DateTimeFormatter.ofPattern("LLLL yyyy")
fun LocalDate.toDayMonth(): String = format(DayMonth)

fun YearMonth.toMonthYear(locale: Locale): String =
    format(MonthYearPattern.withLocale(locale))
        .replaceFirstChar { it.titlecase(locale) }