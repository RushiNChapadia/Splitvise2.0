package com.code4galaxy.splitvise.di

import com.code4galaxy.splitvise.data.repository.FirestoreExpenseRepository
import com.code4galaxy.splitvise.data.repository.FirestoreFriendsRepository
import com.code4galaxy.splitvise.data.repository.FirestoreGroupRepository
import com.code4galaxy.splitvise.data.repository.FirestoreUserRepository
import com.code4galaxy.splitvise.domain.repository.ExpenseRepository
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import com.code4galaxy.splitvise.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.code4galaxy.splitvise.data.repository.FirestoreSettlementRepository
import com.code4galaxy.splitvise.domain.repository.SettlementRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindFirestoreExpenseRepository(
        firestoreExpenseRepository: FirestoreExpenseRepository
    ): ExpenseRepository

    @Binds
    @Singleton
    abstract fun bindFirestoreGroupRepository(firestoreGroupRepository: FirestoreGroupRepository): GroupRepository

    @Binds
    @Singleton
    abstract fun bindFirestoreSettlementRepository(
        firestoreSettlementRepository: FirestoreSettlementRepository
    ): SettlementRepository
    abstract fun bindFriendsRepository(
        firestoreFriendsRepository: FirestoreFriendsRepository
    ): FriendsRepository
    abstract fun bindFirestoreGroupRepository(
        firestoreGroupRepository: FirestoreGroupRepository
    ): GroupRepository

    @Binds
    @Singleton
    abstract fun bindFirestoreUserRepository(
        firestoreUserRepository: FirestoreUserRepository
    ): UserRepository
}