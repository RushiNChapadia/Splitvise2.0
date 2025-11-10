package com.code4galaxy.splitvise.domain.usecase

import com.code4galaxy.splitvise.domain.repository.ChatRepository
import javax.inject.Inject

class GetChatResponseUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend fun getResponse(questionKey: String) = repository.getResponse(questionKey)
    suspend fun getAllQuestions() = repository.getAllQuestions()
}

