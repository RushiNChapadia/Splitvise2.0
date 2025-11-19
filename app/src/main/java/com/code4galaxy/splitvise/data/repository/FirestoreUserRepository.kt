package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreUserRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRepository {

    private val usersCollection = firestore.collection("users")

    override suspend fun addUser(user: UserDto): ResultWrapper<Unit> {
        return try {
            usersCollection.document(user.userId).set(user).await()
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    override suspend fun getUser(userId: String): ResultWrapper<UserDto> {
        return try {
            val snapshot = usersCollection.document(userId).get().await()
            val user = snapshot.toObject(UserDto::class.java)
            if (user != null) ResultWrapper.Success(user)
            else ResultWrapper.Error(Exception("User not found"))
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    override fun observeUser(userId: String): Flow<ResultWrapper<UserDto>> = callbackFlow {
        val listener = usersCollection.document(userId)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    trySend(ResultWrapper.Error(e))
                    return@addSnapshotListener
                }
                val user = snapshot?.toObject(UserDto::class.java)
                if (user != null) {
                    trySend(ResultWrapper.Success(user))
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateUserDetails(userId: String, name: String, phone: String, profileImage: String) {
        firestore.collection("users").document(userId)
            .update(
                mapOf(
                    "name" to name,
                    "phone" to phone,
                    "profileImage" to profileImage
                )
            )
    }
    override suspend fun searchUsersByEmail(query: String, limit: Int): ResultWrapper<List<UserDto>> = try {
        val snapshot = usersCollection
            .orderBy("email")
            .startAt(query)
            .endAt("$query\uf8ff")
            .limit(limit.toLong())
            .get()
            .await()

        val users = snapshot.documents.mapNotNull { it.toObject(UserDto::class.java) }
        ResultWrapper.Success(users)
    } catch (e: Exception) {
        ResultWrapper.Error(e)
    }

    suspend fun saveUserToken(userId: String, token: String) {
        firestore.collection("users")
            .document(userId)
            .update("fcmToken", token)
            .await()
    }
}