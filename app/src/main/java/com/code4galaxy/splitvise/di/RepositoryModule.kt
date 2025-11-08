package com.code4galaxy.splitvise.di

import com.code4galaxy.splitvise.data.repository.FirestoreActivityRepository
import com.code4galaxy.splitvise.data.repository.FirestoreExpenseRepository
import com.code4galaxy.splitvise.data.repository.FirestoreGroupRepository
import com.code4galaxy.splitvise.domain.repository.ActivityRepository
import com.code4galaxy.splitvise.domain.repository.ExpenseRepository
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindFirestoreExpenseRepository(firestoreExpenseRepository: FirestoreExpenseRepository): ExpenseRepository


    @Binds
    @Singleton
    abstract fun bindFirestoreGroupRepository(firestoreGroupRepository: FirestoreGroupRepository): GroupRepository

    @Binds
    @Singleton
    abstract fun bindFirestoreActivityRepository(firestoreActivityRepository: FirestoreActivityRepository): ActivityRepository

}