package com.code4galaxy.splitvise.di

import com.code4galaxy.splitvise.domain.usecase.UserPreferencesManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface UserPrefsEntryPoint {
    fun userPreferencesManager(): UserPreferencesManager
}