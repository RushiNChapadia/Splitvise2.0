package com.code4galaxy.splitvise.di

import android.content.Context
import com.code4galaxy.splitvise.data.local.SecurePrefs
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurePrefsModule {

    @Provides
    @Singleton
    fun provideSecurePrefs(context: Context): SecurePrefs {
        return SecurePrefs(context)
    }
}
