package com.denalal.expensevision.core.database.di

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection

val MIGRATION_2_3 = object : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.prepare("ALTER TABLE receipts ADD COLUMN imagePath TEXT")
            .use { it.step() }
    }
}