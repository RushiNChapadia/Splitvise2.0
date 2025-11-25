package com.code4galaxy.splitvise.domain.usecase.chat

import com.code4galaxy.splitvise.domain.repository.GroupChatRepository
import javax.inject.Inject

class SendGroupMessageUseCase @Inject constructor(
    private val repository: GroupChatRepository
) {
    suspend operator fun invoke(
        groupId: String,
        senderId: String,
        text: String
    ): Boolean {
        if (groupId.isBlank() || senderId.isBlank() || text.isBlank()) {
            return false
        }
        return repository.sendMessage(groupId, senderId, text)
    }
}