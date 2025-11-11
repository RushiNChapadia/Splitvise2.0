package com.code4galaxy.splitvise.di

import com.code4galaxy.splitvise.domain.repository.ChatRepository
import com.code4galaxy.splitvise.domain.usecase.GetChatResponseUseCase
import com.code4galaxy.splitvise.domain.usecase.groupdetails.GetGroupDetailsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideGetChatResponseUseCase(repository: ChatRepository): GetChatResponseUseCase {
        return GetChatResponseUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetGroupDetailsUseCase(): GetGroupDetailsUseCase = GetGroupDetailsUseCase()
}
