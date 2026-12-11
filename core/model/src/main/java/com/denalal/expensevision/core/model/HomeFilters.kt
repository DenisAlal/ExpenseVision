package com.denalal.expensevision.core.model

data class HomeFilters(
    val sort: ReceiptSort = ReceiptSort.DATE_DESC,
    val category: CategoryType? = null,
    val query: String = "",
)