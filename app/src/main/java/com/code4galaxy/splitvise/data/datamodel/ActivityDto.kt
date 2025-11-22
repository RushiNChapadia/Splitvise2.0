package com.code4galaxy.splitvise.data.datamodel

data class ActivityDto(
    val activityId: String = "",
    val type: String = "",
    val message: String = "",       // optional, but you won't need this anymore
    val userId: String = "",
    val groupId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val paidBy: String = "",
    val paidTo: String = "",
    val paidByUserId: String = "",
    val paidToUserId: String = "",
    val location: String = "",
    val amount: Double = 0.0,
    val currency: String = ""
)

