package com.denalal.expensevision.core.model

enum class ReceiptSort { DATE_DESC, DATE_ASC, SUM_DESC, SUM_ASC, STORE_ASC }

data class AnalyticsFilters(
    val period: AnalyticsPeriod,
    val sort: ReceiptSort = ReceiptSort.DATE_DESC,
    val category: CategoryType? = null,
    val query: String = "",
)