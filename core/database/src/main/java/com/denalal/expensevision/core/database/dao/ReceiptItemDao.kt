package com.denalal.expensevision.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.denalal.expensevision.core.database.entity.ReceiptItemDBModel
import kotlinx.coroutines.flow.Flow

@Dao
interface ReceiptItemDao {
    @Insert
    suspend fun insert(item: ReceiptItemDBModel): Long

    @Insert
    suspend fun insertAll(items: List<ReceiptItemDBModel>): List<Long>

    @Query("SELECT * FROM receipt_items WHERE receiptId = :receiptId")
    suspend fun getByReceiptId(receiptId: Long): List<ReceiptItemDBModel>

    @Query("DELETE FROM receipt_items WHERE receiptId = :receiptId")
    suspend fun deleteByReceiptId(receiptId: Long): Int

    @Query("SELECT * FROM receipt_items WHERE id = :itemId")
    fun getById(itemId: Long): Flow<ReceiptItemDBModel?>
}