package com.code4galaxy.splitvise.di


import com.code4galaxy.splitvise.domain.repository.GroupChatRepository
import com.code4galaxy.splitvise.data.repository.GroupChatRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class GroupChatModule {

    @Binds
    @Singleton
    abstract fun bindGroupChatRepository(
        impl: GroupChatRepositoryImpl
    ): GroupChatRepository
}