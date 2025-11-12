package com.code4galaxy.splitvise.di

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.code4galaxy.splitvise.R
import com.google.firebase.sessions.dagger.Module
import com.google.firebase.sessions.dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

//@Module
//@InstallIn(SingletonComponent::class)
//object NotificationModule {
//
//    @Singleton
//    @Provides
//    fun provideNotificationBuilder(
//        @ApplicationContext context: Context
//    ): NotificationCompat.Builder {
//        return NotificationCompat.Builder(context, "Main Channel ID")
//            .setContentTitle("Welcome")
//            .setContentText("You added to your friends list!")
//            .setSmallIcon(R.drawable.baseline_notifications_active_24)
//            .setAutoCancel(true)
//    }
//
//    @Singleton
//    @Provides
//    fun provideNotificationManager(
//        @ApplicationContext context: Context
//    ): NotificationManagerCompat {
//        val notificationManager = NotificationManagerCompat.from(context)
//        val channel = NotificationChannel(
//            "Main Channel ID",
//            "Main Channel",
//            NotificationManager.IMPORTANCE_DEFAULT
//        )
//        notificationManager.createNotificationChannel(channel)
//        return notificationManager
//    }
//}