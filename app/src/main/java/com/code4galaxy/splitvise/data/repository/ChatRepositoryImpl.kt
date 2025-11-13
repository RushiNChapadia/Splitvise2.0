package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.domain.repository.ChatRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ChatRepository {

    private val collection = firestore.collection("support_faq")

    override suspend fun getAllQuestions(): Map<String, String>? {
        return try {
            val snap = collection.get().await()
            if (snap.isEmpty) return emptyMap()
            snap.documents.associate { doc ->
                val key = doc.id
                val text = doc.getString("text").orEmpty()
                key to text
            }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getResponse(questionKey: String): String? {
        return try {
            // Try exact key first
            val doc = collection.document(questionKey).get().await()
            if (doc.exists()) {
                doc.getString("answer")
            } else {
                // Fallback to "default" canned answer
                val fallback = collection.document("default").get().await()
                fallback.getString("answer")
            }
        } catch (e: Exception) {
            null
        }
    }
}
