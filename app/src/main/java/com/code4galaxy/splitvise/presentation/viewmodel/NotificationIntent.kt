package com.code4galaxy.splitvise.presentation.viewmodel

sealed class NotificationIntent {
    data class SaveToken(val userId: String, val token: String) : NotificationIntent()
}
