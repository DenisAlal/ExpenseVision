package com.denalal.expensevision.core.model

data class ReceiptItemModel(
    val id: Long = 0,
    val receiptId: Long,
    val name: String,
    val qty: Int,
    val unitPrice: Long?,
    val total: Long?,
)