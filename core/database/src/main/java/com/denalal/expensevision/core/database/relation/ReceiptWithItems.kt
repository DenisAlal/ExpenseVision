package com.denalal.expensevision.core.database.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.denalal.expensevision.core.database.entity.ReceiptDBModel
import com.denalal.expensevision.core.database.entity.ReceiptItemDBModel

data class ReceiptWithItems(
    @Embedded val receipt: ReceiptDBModel,
    @Relation(parentColumns = ["id"], entityColumns = ["receiptId"])
    val items: List<ReceiptItemDBModel>,
)