package com.denalal.expensevision.core.database.repository

import com.denalal.expensevision.core.database.dao.ReceiptItemDao
import com.denalal.expensevision.core.database.mapper.toDB
import com.denalal.expensevision.core.database.mapper.toDomain
import com.denalal.expensevision.core.model.ReceiptItemModel
import com.denalal.expensevision.core.model.repository.ReceiptItemRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReceiptItemRepositoryImpl @Inject constructor(
    private val dao: ReceiptItemDao
) : ReceiptItemRepository {
    override suspend fun save(receipt: ReceiptItemModel): Long = dao.insert(receipt.toDB())

    override fun getById(itemId: Long): Flow<ReceiptItemModel?> =
        dao.getById(itemId).map { it?.toDomain() }
}