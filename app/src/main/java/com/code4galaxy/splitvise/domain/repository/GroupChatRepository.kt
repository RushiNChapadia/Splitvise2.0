package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

interface GroupChatRepository {
    suspend fun sendMessage(groupId: String, senderId: String, text: String): Boolean

    fun listenToMessages(groupId: String): Flow<List<ChatMessage>>
}