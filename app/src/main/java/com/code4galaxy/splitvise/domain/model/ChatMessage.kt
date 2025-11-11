package com.code4galaxy.splitvise.domain.model

data class ChatMessage(
    val id: String = "",
    val message: String = "",
    val isUser: Boolean = false
)
