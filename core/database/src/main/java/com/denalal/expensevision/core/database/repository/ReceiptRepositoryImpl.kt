package com.denalal.expensevision.core.database.repository

import androidx.room3.withWriteTransaction
import com.denalal.expensevision.core.database.AppDatabase
import com.denalal.expensevision.core.database.dao.ReceiptDao
import com.denalal.expensevision.core.database.dao.ReceiptItemDao
import com.denalal.expensevision.core.database.mapper.toDB
import com.denalal.expensevision.core.database.mapper.toDomain
import com.denalal.expensevision.core.model.CategoryTotalRow
import com.denalal.expensevision.core.model.CategoryType
import com.denalal.expensevision.core.model.ReceiptItemModel
import com.denalal.expensevision.core.model.ReceiptModel
import com.denalal.expensevision.core.model.repository.ReceiptRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReceiptRepositoryImpl @Inject constructor(
    private val db: AppDatabase,
    private val receiptDao: ReceiptDao,
    private val itemDao: ReceiptItemDao,
) : ReceiptRepository {

    override suspend fun save(receipt: ReceiptModel): Long =
        receiptDao.insert(receipt.toDB())

    override suspend fun saveReceiptWithItems(
        receipt: ReceiptModel,
        items: List<ReceiptItemModel>,
    ): Long = db.withWriteTransaction {
        val receiptId = receiptDao.insert(receipt.toDB())
        if (items.isNotEmpty()) {
            itemDao.insertAll(items.map { it.copy(receiptId = receiptId).toDB() })
        }
        receiptId
    }

    override suspend fun updateReceiptWithItems(
        receipt: ReceiptModel,
        items: List<ReceiptItemModel>,
    ): Unit = db.withWriteTransaction {
        receiptDao.update(receipt.toDB())
        itemDao.deleteByReceiptId(receipt.id)
        if (items.isNotEmpty()) {
            itemDao.insertAll(
                items.map {
                    it.copy(id = 0, receiptId = receipt.id).toDB()
                }
            )
        }
    }

    override suspend fun deleteReceipt(id: Long): Unit = db.withWriteTransaction {
        receiptDao.deleteById(id)
    }

    override fun observeById(id: Long): Flow<ReceiptModel?> =
        receiptDao.observeById(id).map { it?.toDomain() }

    override fun observeTotal(from: Long, to: Long, category: CategoryType?) =
        receiptDao.observeTotal(from, to, category?.name).map { it.total }

    override fun observeDailyTotals(from: Long, to: Long, category: CategoryType?) =
        receiptDao.observeDailyTotals(from, to, category?.name)
            .map { rows -> rows.map { it.total } }

    override fun observeRecent(limit: Int, category: CategoryType?) =
        receiptDao.observeRecent(limit, category?.name).map { rows -> rows.map { it.toDomain() } }

    override fun observeCategories(
        from: Long,
        to: Long,
    ): Flow<List<CategoryType>> =
        receiptDao.observeCategoryTotals(from, to).map { rows ->
            val used = rows.map { it.category }.toSet()
            CategoryType.entries.filter { it.name in used }
        }

    override fun observeCategoryTotals(
        from: Long,
        to: Long,
    ): Flow<List<CategoryTotalRow>> =
        receiptDao.observeCategoryTotals(from, to)

    override fun observeReceipts(
        from: Long,
        to: Long,
        category: CategoryType?,
    ): Flow<List<ReceiptModel>> =
        receiptDao.observeReceipts(from, to, category?.name)
            .map { rows -> rows.map { it.toDomain() } }
}
