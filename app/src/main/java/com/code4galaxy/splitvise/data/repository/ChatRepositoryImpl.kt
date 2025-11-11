package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.domain.repository.ChatRepository
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val firebaseSource: ChatFirebaseSource
) : ChatRepository {

    override suspend fun getResponse(questionKey: String): String? {
        return firebaseSource.getResponseForQuestion(questionKey)
    }

    override suspend fun getAllQuestions(): Map<String, String>? {
        return firebaseSource.getQuestions()
    }
}
