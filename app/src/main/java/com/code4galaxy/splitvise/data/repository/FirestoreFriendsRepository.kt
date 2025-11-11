package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.data.datamodel.FriendDto
import com.code4galaxy.splitvise.data.mapper.toDto
import com.code4galaxy.splitvise.data.mapper.toFriend
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreFriendsRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val activityRepo: FirestoreActivityRepository
) : FriendsRepository {
    private fun friendsCollection() = firestore.collection("friends")
    override suspend fun addFriend(friend: Friend): ResultWrapper<Unit> {
        return try {

            val friendEmail = friend.email

            val userQuery = firestore.collection("users")
                .whereEqualTo("email", friendEmail)
                .get()
                .await()

            if (userQuery.isEmpty) {
                return ResultWrapper.Error(Exception("User with this email not found"))
            }

            val userDoc = userQuery.documents.first()
            val userId = userDoc.id

            val dto = friend.toDto()
            val ref = friendsCollection().document()

            dto.id = ref.id
            dto.userRef = userId
            if (dto.createdAt == null) dto.createdAt = friend.createdAt

            ref.set(dto).await()

            // Add activity for adding friend
            val activity = Activities(
                type = "FRIEND_ADDED",
                message = "You added ${friend.name} as a friend",
                userId = friend.userId,
                createdAt = System.currentTimeMillis()
            )

            activityRepo.addActivity(friend.userId, activity)
            ResultWrapper.Success(Unit)

        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    override suspend fun getFriends(userId: String): ResultWrapper<List<Friend>> {
        return try {
            val snapshot = friendsCollection()
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val friends = snapshot.documents.mapNotNull { doc ->
                doc.toObject(FriendDto::class.java)?.toFriend()
            }

            ResultWrapper.Success(friends)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

}
