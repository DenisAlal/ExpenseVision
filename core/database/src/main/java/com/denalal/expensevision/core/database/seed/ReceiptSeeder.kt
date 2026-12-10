package com.denalal.expensevision.core.database.seed

import com.denalal.expensevision.core.database.dao.ReceiptDao
import com.denalal.expensevision.core.database.storage.ReceiptImageStore
import com.denalal.expensevision.core.model.repository.DemoDataSeeder
import com.denalal.expensevision.core.model.repository.ReceiptRepository
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReceiptSeeder @Inject constructor(
    private val repository: ReceiptRepository,
    private val receiptDao: ReceiptDao,
    private val imageStore: ReceiptImageStore
) : DemoDataSeeder {

    override suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (receiptDao.count() > 0) return@withContext
        insertDemo()
    }

    override suspend fun clear(): Int = withContext(Dispatchers.IO) {
        val paths = receiptDao.getAllImagePaths()
        val deleted = receiptDao.deleteAll()
        paths.forEach { imageStore.delete(it) }
        deleted
    }

    private suspend fun insertDemo(): Int {
        val demo = DemoReceipts.all()
        demo.forEach { repository.saveReceiptWithItems(it.receipt, it.items) }
        return demo.size
    }
}
