package com.code4galaxy.splitvise.domain.repository

interface ChatRepository {
    suspend fun getResponse(questionKey: String): String?
    suspend fun getAllQuestions(): Map<String, String>?
}
