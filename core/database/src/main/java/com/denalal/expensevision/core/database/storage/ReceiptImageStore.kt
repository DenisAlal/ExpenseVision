package com.denalal.expensevision.core.database.storage

import android.content.Context
import android.graphics.Bitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ReceiptImageStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dir: File
        get() = File(context.filesDir, "receipts").apply { mkdirs() }

    suspend fun save(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val name = "${UUID.randomUUID()}.jpg"
        FileOutputStream(File(dir, name)).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        "receipts/$name"
    }

    fun resolve(path: String): File =
        if (File(path).isAbsolute) File(path) else File(context.filesDir, path)

    suspend fun delete(path: String?) = withContext(Dispatchers.IO) {
        path?.let { runCatching { resolve(it).delete() } }
    }
}