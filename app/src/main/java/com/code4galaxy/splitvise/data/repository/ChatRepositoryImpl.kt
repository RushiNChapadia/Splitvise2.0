package com.code4galaxy.splitvise.data.repository

import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val firebaseSource: ChatFirebaseSource
) {
    suspend fun getResponse(questionKey: String): String? {
        return firebaseSource.getResponseForQuestion(questionKey)
    }

    suspend fun getAllQuestions(): Map<String, String>? {
        return firebaseSource.getQuestions()
    }
}
