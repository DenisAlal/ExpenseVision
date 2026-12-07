package com.denalal.expensevision.core.database.seed

import com.denalal.expensevision.core.database.dao.ReceiptDao
import com.denalal.expensevision.core.model.repository.DemoDataSeeder
import com.denalal.expensevision.core.model.repository.ReceiptRepository
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReceiptSeeder @Inject constructor(
    private val repository: ReceiptRepository,
    private val receiptDao: ReceiptDao,
) : DemoDataSeeder {
    override  suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (receiptDao.count() > 0) return@withContext
        DemoReceipts.all().forEach { demo ->
            repository.saveReceiptWithItems(demo.receipt, demo.items)
        }
    }

    override suspend fun clear() = withContext(Dispatchers.IO) {
        receiptDao.deleteAll()
    }
}