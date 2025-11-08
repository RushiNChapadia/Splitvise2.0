package com.code4galaxy.splitvise.presentation.viewmodel


data class Activities(
    val activityId: String = "",
    val type: String = "", // ADD_EXPENSE, SETTLE_UP, JOINED_GROUP
    val message: String = "",
    val userId: String = "",
    val groupId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

