package com.denalal.expensevision.core.model.repository

import com.denalal.expensevision.core.model.CategoryTotalRow
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.ReceiptItemModel
import com.denalal.expensevision.core.model.ReceiptModel
import kotlinx.coroutines.flow.Flow

interface ReceiptRepository {
    suspend fun save(receipt: ReceiptModel): Long
    suspend fun updateReceiptWithItems(receipt: ReceiptModel, items: List<ReceiptItemModel>)
    suspend fun deleteReceipt(id: Long)
    fun observeById(id: Long): Flow<ReceiptModel?>
    fun observeCategories(from: Long, to: Long): Flow<List<CategoryType>>
    suspend fun saveReceiptWithItems(receipt: ReceiptModel, items: List<ReceiptItemModel>): Long
    fun observeTotal(from: Long, to: Long, category: CategoryType? = null): Flow<Long>
    fun observeDailyTotals(from: Long, to: Long, category: CategoryType? = null): Flow<List<Long>>
    fun observeRecent(limit: Int, category: CategoryType? = null): Flow<List<ReceiptModel>>

    fun observeCategoryTotals(
        from: Long,
        to: Long,
    ): Flow<List<CategoryTotalRow>>

    fun observeReceipts(
        from: Long,
        to: Long,
        category: CategoryType? = null,
    ): Flow<List<ReceiptModel>>
}