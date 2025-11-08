package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.data.mapper.toDto
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreFriendsRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : FriendsRepository {
    private fun friendsCollection() = firestore.collection("friends")
    override suspend fun addFriend(friendId: String, friend: Friend): ResultWrapper<Unit> {
        return try {
            val dto = friend.toDto()
            val ref = friendsCollection().document()
            dto.id = ref.id
            if (dto.createdAt == null) dto.createdAt = friend.createdAt
            ref.set(dto).await()
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

}