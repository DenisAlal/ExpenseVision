package com.denalal.expensevision.core.database.mapper

import com.denalal.expensevision.core.database.entity.ReceiptItemDBModel
import com.denalal.expensevision.core.model.ReceiptItemModel

fun ReceiptItemDBModel.toDomain(): ReceiptItemModel = ReceiptItemModel(
    id = id,
    receiptId = receiptId,
    name = name,
    qty = qty,
    unitPrice = unitPrice,
    total = total
)

fun ReceiptItemModel.toDB(): ReceiptItemDBModel = ReceiptItemDBModel(
    id = id,
    receiptId = receiptId,
    name = name,
    qty = qty,
    unitPrice = unitPrice,
    total = total
)