package com.code4galaxy.splitvise.data.repository

import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.GenericTypeIndicator
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ChatFirebaseSource @Inject constructor(
    private val db: FirebaseDatabase
) {
    suspend fun getResponseForQuestion(questionKey: String): String? {
        val snapshot = db.getReference("chatbot/responses/$questionKey").get().await()
        return snapshot.getValue(String::class.java)
    }

    suspend fun getQuestions(): Map<String, String>? {
        val snapshot = db.getReference("chatbot/questions").get().await()
        return snapshot.getValue(object : GenericTypeIndicator<Map<String, String>>() {})
    }
}
