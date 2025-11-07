package com.code4galaxy.splitvise.domain

data class Settlement(
    val id: String = "",
    val fromUserId: String,
    val toUserId: String,
    val amount: Double,
    val groupId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "dummy"
)
