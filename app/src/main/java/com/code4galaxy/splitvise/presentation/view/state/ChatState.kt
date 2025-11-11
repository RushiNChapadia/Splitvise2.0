package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.domain.model.ChatMessage

data class ChatState(
    val isLoading: Boolean = false,
    val messages: List<ChatMessage> = emptyList(),
    val questions: Map<String, String> = emptyMap(),
    val error: String? = null
)
