package com.denalal.expensevision.core.model

enum class ReceiptSort { DATE_DESC, DATE_ASC, SUM_DESC, SUM_ASC, STORE_ASC }

data class HomeFilters(
    val sort: ReceiptSort = ReceiptSort.DATE_DESC,
    val category: CategoryType? = null,
    val query: String = "",
)

fun List<ReceiptModel>.applyFilters(f: HomeFilters): List<ReceiptModel> {
    val filtered = asSequence()
        .filter { f.category == null || it.category == f.category }
        .filter { f.query.isBlank() || it.storeName?.contains(f.query, ignoreCase = true) == true }
        .toList()

    return when (f.sort) {
        ReceiptSort.DATE_DESC -> filtered.sortedByDescending { it.date }
        ReceiptSort.DATE_ASC -> filtered.sortedBy { it.date }
        ReceiptSort.SUM_DESC -> filtered.sortedByDescending { it.sum }
        ReceiptSort.SUM_ASC -> filtered.sortedBy { it.sum }
        ReceiptSort.STORE_ASC -> filtered.sortedBy { it.storeName.orEmpty() }
    }
}