package com.denalal.expensevision.core.model.repository

import com.denalal.expensevision.core.model.ReceiptItemModel
import kotlinx.coroutines.flow.Flow

interface ReceiptItemRepository {
    suspend fun save(receipt: ReceiptItemModel): Long
    fun getById(itemId: Long): Flow<ReceiptItemModel?>
}