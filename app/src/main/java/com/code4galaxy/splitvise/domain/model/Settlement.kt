package com.code4galaxy.splitvise.domain.model

data class Settlement(
    val id: String = "",
    val fromUserId: String = "",
    val toUserId: String = "",
    val amount: Double = 0.0,
    val note: String = "",
    val groupId: String? = null,
    val groups: List<String>? = null,
    val type: String = "friend",
    val status: String = "completed",
    val createdAt: Long = System.currentTimeMillis()
)