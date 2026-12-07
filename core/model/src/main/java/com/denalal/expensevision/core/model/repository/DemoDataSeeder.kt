package com.denalal.expensevision.core.model.repository

interface DemoDataSeeder {
    suspend fun seedIfEmpty()
    suspend fun clear(): Int
}