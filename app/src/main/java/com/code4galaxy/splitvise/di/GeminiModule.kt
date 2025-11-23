package com.code4galaxy.splitvise.di

import com.code4galaxy.splitvise.data.repository.GeminiReceiptService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object GeminiModule {
    @Provides
    @Singleton
    fun provideGeminiReceiptService(): GeminiReceiptService = GeminiReceiptService()
}