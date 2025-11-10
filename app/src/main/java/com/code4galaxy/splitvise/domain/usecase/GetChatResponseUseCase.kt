package com.code4galaxy.splitvise.domain.usecase

import com.code4galaxy.splitvise.data.repository.ChatRepositoryImpl
import javax.inject.Inject

class GetChatResponseUseCase @Inject constructor(
    private val repository: ChatRepositoryImpl
) {
    suspend fun invoke(questionKey: String) = repository.getResponse(questionKey)
    suspend fun getAllQuestions() = repository.getAllQuestions()
}
