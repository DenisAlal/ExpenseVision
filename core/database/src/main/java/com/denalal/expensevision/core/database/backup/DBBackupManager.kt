package com.denalal.expensevision.core.database.backup

import android.content.Context
import android.net.Uri
import androidx.room3.withWriteTransaction
import com.denalal.expensevision.core.database.AppDatabase
import com.denalal.expensevision.core.database.dao.ReceiptDao
import com.denalal.expensevision.core.database.dao.ReceiptItemDao
import com.denalal.expensevision.core.database.entity.ReceiptDBModel
import com.denalal.expensevision.core.database.entity.ReceiptItemDBModel
import com.denalal.expensevision.core.database.relation.ReceiptWithItems
import com.denalal.expensevision.core.database.storage.ReceiptImageStore
import com.denalal.expensevision.core.model.CategoryType
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class DBBackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: AppDatabase,
    private val receiptDao: ReceiptDao,
    private val itemDao: ReceiptItemDao,
    private val images: ReceiptImageStore,
) {
    suspend fun export(uri: Uri) = withContext(Dispatchers.IO) {
        val rows = receiptDao.getAllWithItems()

        val root = JSONObject().apply {
            put("version", 1)
            put("exportedAt", LocalDateTime.now().toString())
            put("receipts", JSONArray().apply {
                rows.forEach { put(it.toJson()) }
            })
        }

        context.contentResolver.openOutputStream(uri)?.use { out ->
            ZipOutputStream(BufferedOutputStream(out)).use { zip ->
                zip.putNextEntry(ZipEntry("backup.json"))
                zip.write(root.toString(2).toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                rows.forEach { row ->
                    val path = row.receipt.imagePath ?: return@forEach
                    val file = images.resolve(path)
                    if (!file.exists()) return@forEach

                    zip.putNextEntry(ZipEntry("images/${file.name}"))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
    }

    suspend fun import(uri: Uri) = withContext(Dispatchers.IO) {
        var json: String? = null

        context.contentResolver.openInputStream(uri)?.use { input ->
            ZipInputStream(BufferedInputStream(input)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    when {
                        entry.name == "backup.json" -> {
                            json = zip.readBytes().toString(Charsets.UTF_8)
                        }
                        entry.name.startsWith("images/") -> {
                            val name = File(entry.name).name // защита от ../ путей
                            val dir = File(context.filesDir, "receipts").apply { mkdirs() }
                            File(dir, name).outputStream().use { zip.copyTo(it) }
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        }

        val root = JSONObject(json ?: error("backup.json не найден"))
        require(root.optInt("version", 0) == 1) { "Неподдерживаемая версия бэкапа" }
        val receipts = root.getJSONArray("receipts")

        db.withWriteTransaction {
            receiptDao.deleteAll()

            for (i in 0 until receipts.length()) {
                val r = receipts.getJSONObject(i)

                val imagePath = r.optString("imagePath")
                    .takeIf { it.isNotBlank() && it != "null" }
                    ?.let { "receipts/${File(it).name}" }
                    ?.takeIf { File(context.filesDir, it).exists() }

                val newId = receiptDao.insert(
                    ReceiptDBModel(
                        date = LocalDate.parse(r.getString("date")).toEpochDay(),
                        sum = r.getLong("sum"),
                        storeName = r.optString("storeName")
                            .takeIf { it.isNotBlank() && it != "null" },
                        category = r.optString("category", CategoryType.OTHER.name),
                        imagePath = imagePath,
                    )
                )

                val items = r.optJSONArray("items") ?: JSONArray()
                val itemRows = (0 until items.length()).map { j ->
                    val item = items.getJSONObject(j)
                    ReceiptItemDBModel(
                        receiptId = newId,
                        name = item.getString("name"),
                        qty = item.optInt("qty", 1),
                        unitPrice = if (item.isNull("unitPrice")) null else item.getLong("unitPrice"),
                        total = if (item.isNull("total")) null else item.getLong("total"),
                    )
                }
                if (itemRows.isNotEmpty()) itemDao.insertAll(itemRows)
            }
        }
    }

    private fun ReceiptWithItems.toJson(): JSONObject = JSONObject().apply {
        put("date", LocalDate.ofEpochDay(receipt.date).toString())
        put("sum", receipt.sum)
        put("storeName", receipt.storeName ?: JSONObject.NULL)
        put("category", receipt.category)
        put("imagePath", receipt.imagePath ?: JSONObject.NULL)
        put("items", JSONArray().apply {
            items.forEach { item ->
                put(JSONObject().apply {
                    put("name", item.name)
                    put("qty", item.qty)
                    put("unitPrice", item.unitPrice ?: JSONObject.NULL)
                    put("total", item.total ?: JSONObject.NULL)
                })
            }
        })
    }
}