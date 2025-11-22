package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.data.datamodel.FriendDto
import com.code4galaxy.splitvise.data.mapper.toDto
import com.code4galaxy.splitvise.data.mapper.toFriend
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.google.firebase.firestore.FieldValue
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
            val idFriendFromUserTable = userDoc.id
            val currentUserId = friend.userId

            if (currentUserId == idFriendFromUserTable) {
                return ResultWrapper.Error(Exception("You cannot add yourself as a friend"))
            }

            val existingFriendQuery = friendsCollection()
                .whereEqualTo("userRef", idFriendFromUserTable)
                .whereEqualTo("userId", currentUserId)
                .get()
                .await()

            var existingIdFriend = ""
            if (!existingFriendQuery.isEmpty) {
                val doc = existingFriendQuery.documents.first()
                val isDeleted = doc.getBoolean("deleted") ?: false

                if (!isDeleted) {
                   return ResultWrapper.Error(Exception("This friend already exists"))
                } else {
                    existingIdFriend = doc.id
                }
            }

            val currentUserSnapshot = firestore.collection("users")
                .document(currentUserId)
                .get()
                .await()

            val currentUserName = currentUserSnapshot.getString("name") ?: ""
            val currentUserEmail = currentUserSnapshot.getString("email") ?: ""


            val dtoFriend = friend.toDto().apply {
                id = friendsCollection().document().id
                userRef = idFriendFromUserTable
                userId = currentUserId
                createdAt = System.currentTimeMillis()
                deleted = false
            }

            val currentUserLikeFriend = FriendDto(
                id = friendsCollection().document().id,
                userRef = currentUserId,
                userId = idFriendFromUserTable,
                name = currentUserName,
                email = currentUserEmail,
                createdAt = System.currentTimeMillis(),
                deleted = false
            )

            val reverseQuery = friendsCollection()
                .whereEqualTo("userRef", currentUserId)
                .whereEqualTo("userId", idFriendFromUserTable)
                .get()
                .await()

            var existingIdReverseFriend = ""
            if (!reverseQuery.isEmpty) {
                val doc = reverseQuery.documents.first()
                val isDeleted = doc.getBoolean("deleted") ?: false

//                if (!isDeleted) {
//                    return ResultWrapper.Error(Exception("Reverse friend already exists"))
//                } else {
                    existingIdReverseFriend = doc.id
//                }
            }


            firestore.runTransaction { transaction ->

                val idFriend  = if (existingIdFriend!="") {
                    existingIdFriend
                }else{
                    dtoFriend.id
                        ?: throw Exception("Friend creation failed")
                }


                val idCurrentUserLikeFriend  = if (existingIdReverseFriend!="") {
                    existingIdReverseFriend
                }else{
                    dtoFriend.id
                        ?: throw Exception("Reverse friend creation failed")
                }

                val refAB = friendsCollection().document(idFriend)
                transaction.set(refAB, dtoFriend)

                val refBA = friendsCollection().document(idCurrentUserLikeFriend)
                transaction.set(refBA, currentUserLikeFriend)

                val userFriendRef = firestore.collection("users").document(currentUserId)
                transaction.update(userFriendRef, "friends", FieldValue.arrayUnion(dtoFriend))

                val userCurrentRef = firestore.collection("users").document(idFriendFromUserTable)
                if (existingIdReverseFriend!="") {
                    transaction.update(
                        userCurrentRef,
                        "friends",
                        FieldValue.arrayUnion(currentUserLikeFriend)
                    )
                }
            }.await()

            // Activity for yourself
            activityRepo.addActivity(
                currentUserId,
                Activities(
                    type = "FRIEND_ADDED",
                    userId = currentUserId,
                    paidByUserId = currentUserId,
                    paidBy = friend.name,   // the friend you added
                    paidToUserId = friend.id,
                    paidTo = friend.name,   // optional, same as paidBy
                    createdAt = System.currentTimeMillis()
                )
            )

            // Activity for your friend
            activityRepo.addActivity(
                idFriendFromUserTable,
                Activities(
                    type = "FRIEND_ADDED",
                    userId = idFriendFromUserTable,
                    paidByUserId = currentUserId,
                    paidBy = currentUserName,  // your name
                    paidToUserId = idFriendFromUserTable,
                    paidTo = currentUserName,  // optional, same as paidBy
                    createdAt = System.currentTimeMillis()
                )
            )

            ResultWrapper.Success(Unit)

        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    override suspend fun getFriends(userId: String): ResultWrapper<List<Friend>> {
        return try {
            val snapshot = friendsCollection()
                .whereEqualTo("userId", userId)
                .whereEqualTo("deleted", false)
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

    override suspend fun deleteFriend(
        userId: String,
        friendId: String
    ): ResultWrapper<Unit> {

        return try {

            val directQuery = friendsCollection()
                .whereEqualTo("userRef", friendId)
                .whereEqualTo("userId", userId)
                .whereEqualTo("deleted", false)
                .get()
                .await()

            val reverseQuery = friendsCollection()
                .whereEqualTo("userRef", userId)
                .whereEqualTo("userId", friendId)
                .whereEqualTo("deleted", false)
                .get()
                .await()

            if (directQuery.isEmpty && reverseQuery.isEmpty) {
                return ResultWrapper.Error(Exception("Friend relationship not found"))
            }

            var friendName = "Unknown"
            var userName   = "Unknown"
            firestore.runTransaction { transaction ->

                var directFriendObj: FriendDto? = null
                var reverseFriendObj: FriendDto? = null

                if (!directQuery.isEmpty) {
                    val doc = directQuery.documents.first()
                    directFriendObj = doc.toObject(FriendDto::class.java)
                    friendName = directFriendObj?.name?.takeIf { it.isNotBlank() } ?: "Unknown"
                    transaction.update(doc.reference, mapOf(
                        "deleted" to true,
                        "updatedAt" to System.currentTimeMillis()
                    ))
                }

                if (!reverseQuery.isEmpty) {
                    val doc = reverseQuery.documents.first()
                    reverseFriendObj = doc.toObject(FriendDto::class.java)

                    transaction.update(doc.reference, mapOf(
                        "deleted" to true,
                        "updatedAt" to System.currentTimeMillis()
                    ))
                }

                directFriendObj?.let {
                    val currentUserRef = firestore.collection("users").document(userId)
                    transaction.update(
                        currentUserRef,
                        "friends",
                        FieldValue.arrayRemove(it)
                    )
                }

                reverseFriendObj?.let {
                    val friendRef = firestore.collection("users").document(friendId)
                    userName = directFriendObj?.name?.takeIf { it.isNotBlank() } ?: "Unknown"
                    transaction.update(
                        friendRef,
                        "friends",
                        FieldValue.arrayRemove(it)
                    )
                }

            }.await()

            activityRepo.addActivity(
                userId,
                Activities(
                    type = "FRIEND_DELETED",
                    message = "You removed friend $friendName",
                    userId = userId,
                    createdAt = System.currentTimeMillis()
                )
            )

            activityRepo.addActivity(
                friendId,
                Activities(
                    type = "FRIEND_DELETED",
                    message = "You were removed from ${userName}'s friends",
                    userId = friendId,
                    createdAt = System.currentTimeMillis()
                )
            )

            ResultWrapper.Success(Unit)

        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

}
