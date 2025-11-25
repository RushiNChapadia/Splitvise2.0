package com.code4galaxy.splitvise.domain.model

data class GroupChatMessage(
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)