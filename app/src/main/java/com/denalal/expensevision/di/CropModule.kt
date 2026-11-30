package com.denalal.expensevision.di

import android.content.Context
import com.denalal.expensevision.core.ocr.crop.PerspectiveCropper
import com.denalal.expensevision.core.ocr.crop.ReceiptCropper
import com.denalal.expensevision.core.ocr.crop.ReceiptQuadDetector
import com.denalal.expensevision.core.ocr.crop.U2NetQuadDetector
import com.denalal.expensevision.core.ocr.enhance.DocumentEnhancer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CropModule {
    @Provides
    @Singleton
    fun provideQuadDetector(@ApplicationContext context: Context): ReceiptQuadDetector =
        U2NetQuadDetector(context)

    @Provides
    @Singleton
    fun provideCropper(): ReceiptCropper = PerspectiveCropper()

    @Provides
    @Singleton
    fun provideEnhancer(): DocumentEnhancer = DocumentEnhancer()
}