package com.denalal.expensevision.core.database.di

import com.denalal.expensevision.core.database.seed.ReceiptSeeder
import com.denalal.expensevision.core.model.repository.DemoDataSeeder
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class SeedModule {
    @Binds
    abstract fun bindDemoDataSeeder(impl: ReceiptSeeder): DemoDataSeeder
}