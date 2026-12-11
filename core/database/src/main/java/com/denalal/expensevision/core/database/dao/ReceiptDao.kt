package com.denalal.expensevision.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import com.denalal.expensevision.core.database.entity.ReceiptDBModel
import com.denalal.expensevision.core.database.relation.ReceiptWithItems
import com.denalal.expensevision.core.model.AmountRow
import com.denalal.expensevision.core.model.CategoryTotalRow
import com.denalal.expensevision.core.model.DailyTotalRow
import kotlinx.coroutines.flow.Flow

@Dao
interface ReceiptDao {
    @Insert
    suspend fun insert(receipt: ReceiptDBModel): Long

    @Update
    suspend fun update(receipt: ReceiptDBModel): Int

    @Query("DELETE FROM receipts WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Transaction
    @Query("SELECT * FROM receipts WHERE id = :id")
    fun observeById(id: Long): Flow<ReceiptWithItems?>

    @Query("SELECT EXISTS(SELECT 1 FROM receipts)")
    suspend fun hasAny(): Boolean

    @Query("DELETE FROM receipts")
    suspend fun deleteAll(): Int

    @Transaction
    @Query("SELECT * FROM receipts ORDER BY date DESC, id DESC")
    suspend fun getAllWithItems(): List<ReceiptWithItems>

    @Query("SELECT imagePath FROM receipts WHERE imagePath IS NOT NULL")
    suspend fun getAllImagePaths(): List<String>

    @Query(
        """
        SELECT COALESCE(SUM(sum), 0) AS total
        FROM receipts
        WHERE date BETWEEN :from AND :to
        AND (:category IS NULL OR category = :category)
    """
    )
    fun observeTotal(from: Long, to: Long, category: String?): Flow<AmountRow>

    @Query(
        """
        SELECT date, SUM(sum) AS total FROM receipts
        WHERE date BETWEEN :from AND :to
        AND (:category IS NULL OR category = :category)
        GROUP BY date ORDER BY date
    """
    )
    fun observeDailyTotals(from: Long, to: Long, category: String?): Flow<List<DailyTotalRow>>

    @Query(
        """
        SELECT * FROM receipts 
        WHERE (:category IS NULL OR category = :category) 
        ORDER BY date DESC, id DESC 
        LIMIT :limit
    """
    )
    fun observeRecent(limit: Int, category: String?): Flow<List<ReceiptDBModel>>

    @Query("""
    SELECT category, SUM(sum) AS total
    FROM receipts
    WHERE date BETWEEN :from AND :to
    GROUP BY category
    ORDER BY total DESC
""")
    fun observeCategoryTotals(
        from: Long,
        to: Long,
    ): Flow<List<CategoryTotalRow>>

    @Query("""
    SELECT * FROM receipts
    WHERE date BETWEEN :from AND :to
      AND (:category IS NULL OR category = :category)
    ORDER BY date DESC, id DESC
""")
    fun observeReceipts(
        from: Long,
        to: Long,
        category: String?,
    ): Flow<List<ReceiptDBModel>>
}