package com.denalal.expensevision.core.database.di

import com.denalal.expensevision.core.database.repository.ReceiptItemRepositoryImpl
import com.denalal.expensevision.core.database.repository.ReceiptRepositoryImpl
import com.denalal.expensevision.core.model.repository.ReceiptItemRepository
import com.denalal.expensevision.core.model.repository.ReceiptRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindReceiptRepository(impl: ReceiptRepositoryImpl): ReceiptRepository

    @Binds
    abstract fun bindReceiptItemRepository(impl: ReceiptItemRepositoryImpl): ReceiptItemRepository
}