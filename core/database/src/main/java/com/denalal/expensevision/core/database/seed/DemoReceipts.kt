package com.denalal.expensevision.core.database.seed

import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.ReceiptItemModel
import com.denalal.expensevision.core.model.ReceiptModel
import java.time.LocalDate

data class DemoReceipt(
    val receipt: ReceiptModel,
    val items: List<ReceiptItemModel>,
)

object DemoReceipts {
    fun all(today: LocalDate = LocalDate.now()): List<DemoReceipt> = listOf(
        DemoReceipt(
            receipt = ReceiptModel(
                date = today.minusDays(1),
                sum = 586_00,
                storeName = "ОКЕЙ",
                category = CategoryType.GROCERY,
            ),
            items = listOf(
                ReceiptItemModel(
                    receiptId = 0,
                    name = "Фанта",
                    qty = 2,
                    unitPrice = 89_00,
                    total = 178_00
                ),
                ReceiptItemModel(
                    receiptId = 0,
                    name = "Хлеб",
                    qty = 1,
                    unitPrice = 89_00,
                    total = 59_00
                ),
            ),
        ),
        DemoReceipt(
            receipt = ReceiptModel(
                date = today.minusDays(1),
                sum = 586_00,
                storeName = "SPAR",
                category = CategoryType.GROCERY,
            ),
            items = listOf(
                ReceiptItemModel(
                    receiptId = 0,
                    name = "Молоко",
                    qty = 2,
                    unitPrice = 89_00,
                    total = 178_00
                ),
                ReceiptItemModel(
                    receiptId = 0,
                    name = "Хлеб",
                    qty = 1,
                    unitPrice = 59_00,
                    total = 59_00
                ),
            ),
        ),
        DemoReceipt(
            receipt = ReceiptModel(
                date = today.minusDays(1),
                sum = 986_00,
                storeName = "Магнит косметик",
                category = CategoryType.BEAUTY,
            ),
            items = listOf(
                ReceiptItemModel(
                    receiptId = 0,
                    name = "Крем",
                    qty = 2,
                    unitPrice = 89_00,
                    total = 178_00
                ),
                ReceiptItemModel(
                    receiptId = 0,
                    name = "Шампунь",
                    qty = 1,
                    unitPrice = 99_00,
                    total = 59_00
                ),
            ),
        ),
        DemoReceipt(
            receipt = ReceiptModel(
                date = today.minusDays(1),
                sum = 586_00,
                storeName = "Лента",
                category = CategoryType.GROCERY,
            ),
            items = listOf(
                ReceiptItemModel(
                    receiptId = 0,
                    name = "Молоко",
                    qty = 2,
                    unitPrice = 89_00,
                    total = 178_00
                ),
                ReceiptItemModel(
                    receiptId = 0,
                    name = "Хлеб",
                    qty = 1,
                    unitPrice = 59_00,
                    total = 59_00
                ),
            ),
        ),
    )
}
