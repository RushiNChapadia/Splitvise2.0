package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.data.datamodel.FriendDto
import com.code4galaxy.splitvise.data.mapper.toDto
import com.code4galaxy.splitvise.data.mapper.toFriend
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import com.google.firebase.firestore.FieldValue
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
    private fun usersCollection() = firestore.collection("users")

    override suspend fun addFriend(friend: Friend): ResultWrapper<Unit> {
        return try {
            val friendEmail = friend.email
            val currentUserId = friend.userId

            val userQuery = usersCollection()
                .whereEqualTo("email", friendEmail)
                .get()
                .await()

            if (userQuery.isEmpty) {
                return ResultWrapper.Error(Exception("User with this email not found"))
            }

            val friendUserDoc = userQuery.documents.first()
            val friendUserId = friendUserDoc.id

            if (currentUserId == friendUserId) {
                return ResultWrapper.Error(Exception("You cannot add yourself as a friend"))
            }

            // 3. Проверяем прямую связь: currentUserId (владелец) -> friendUserId (userRef)
            val directQuery = friendsCollection()
                .whereEqualTo("userRef", friendUserId)
                .whereEqualTo("userId", currentUserId)
                .get()
                .await()

            var existingDirectDto: FriendDto? = null
            var directDocId: String? = null

            if (!directQuery.isEmpty) {
                val doc = directQuery.documents.first()
                val isDeleted = doc.getBoolean("deleted") ?: false
                val dto = doc.toObject(FriendDto::class.java)

                if (!isDeleted) {
                    return ResultWrapper.Error(Exception("This friend already exists"))
                } else if (dto != null) {
                    existingDirectDto = dto
                    directDocId = doc.id
                }
            }

            val reverseQuery = friendsCollection()
                .whereEqualTo("userRef", currentUserId)
                .whereEqualTo("userId", friendUserId)
                .get()
                .await()

            var existingReverseDto: FriendDto? = null
            var reverseDocId: String? = null

            if (!reverseQuery.isEmpty) {
                val doc = reverseQuery.documents.first()
                val dto = doc.toObject(FriendDto::class.java)
                if (dto != null) {
                    existingReverseDto = dto
                    reverseDocId = doc.id
                }
            }

            val currentUserSnapshot = usersCollection()
                .document(currentUserId)
                .get()
                .await()

            val currentUserName = currentUserSnapshot.getString("name") ?: ""
            val currentUserEmail = currentUserSnapshot.getString("email") ?: ""

            val now = System.currentTimeMillis()

            val directNewDto = friend.toDto().apply {
                id = directDocId ?: friendsCollection().document().id
                userRef = friendUserId
                userId = currentUserId
                createdAt = existingDirectDto?.createdAt ?: now
                deleted = false
            }

            val reverseNewDto = FriendDto(
                id = reverseDocId ?: friendsCollection().document().id,
                userRef = currentUserId,
                userId = friendUserId,
                name = currentUserName,
                email = currentUserEmail,
                createdAt = existingReverseDto?.createdAt ?: now,
                deleted = false
            )

            firestore.runTransaction { transaction ->
                val currentUserRef = usersCollection().document(currentUserId)
                val friendUserRef = usersCollection().document(friendUserId)

                val refDirect = friendsCollection().document(directNewDto.id!!)
                transaction.set(refDirect, directNewDto)

                val refReverse = friendsCollection().document(reverseNewDto.id!!)
                transaction.set(refReverse, reverseNewDto)

                existingDirectDto?.let {
                    transaction.update(
                        currentUserRef,
                        "friends",
                        FieldValue.arrayRemove(it)
                    )
                }

                existingReverseDto?.let {
                    transaction.update(
                        friendUserRef,
                        "friends",
                        FieldValue.arrayRemove(it)
                    )
                }

                transaction.update(
                    currentUserRef,
                    "friends",
                    FieldValue.arrayUnion(directNewDto)
                )

                transaction.update(
                    friendUserRef,
                    "friends",
                    FieldValue.arrayUnion(reverseNewDto)
                )

                null
            }.await()

            activityRepo.addActivity(
                currentUserId,
                Activities(
                    type = "FRIEND_ADDED",
                    message = "You added ${friend.name} as a friend",
                    paidByUserId = friend.userId, // your userId is given
                    paidTo = friend.name, // this is friend's name not your name or the user who has added
                    userId = currentUserId,
                    createdAt = now
                )
            )

            activityRepo.addActivity(
                friendUserId,
                Activities(
                    type = "FRIEND_ADDED",
                    message = "$currentUserName added you as a friend",
                    paidByUserId = friend.userId, // your userId is given
                    paidBy = currentUserName, // the friend who added user's name
                    userId = friendUserId,
                    createdAt = now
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
            var userName = "Unknown"
            val now = System.currentTimeMillis()

            firestore.runTransaction { transaction ->
                var directFriendObj: FriendDto? = null
                var reverseFriendObj: FriendDto? = null

                if (!directQuery.isEmpty) {
                    val doc = directQuery.documents.first()
                    directFriendObj = doc.toObject(FriendDto::class.java)
                    friendName = directFriendObj?.name?.takeIf { it.isNotBlank() } ?: "Unknown"

                    transaction.update(
                        doc.reference,
                        mapOf(
                            "deleted" to true,
                            "updatedAt" to now
                        )
                    )
                }

                if (!reverseQuery.isEmpty) {
                    val doc = reverseQuery.documents.first()
                    reverseFriendObj = doc.toObject(FriendDto::class.java)
                    userName = reverseFriendObj?.name?.takeIf { it.isNotBlank() } ?: "Unknown"

                    transaction.update(
                        doc.reference,
                        mapOf(
                            "deleted" to true,
                            "updatedAt" to now
                        )
                    )
                }

                directFriendObj?.let {
                    val currentUserRef = usersCollection().document(userId)
                    transaction.update(
                        currentUserRef,
                        "friends",
                        FieldValue.arrayRemove(it)
                    )
                }

                reverseFriendObj?.let {
                    val friendRef = usersCollection().document(friendId)
                    transaction.update(
                        friendRef,
                        "friends",
                        FieldValue.arrayRemove(it)
                    )
                }

                null
            }.await()

            activityRepo.addActivity(
                userId,
                Activities(
                    type = "FRIEND_DELETED",
                    message = "You removed $friendName from your friends.",
                    paidByUserId = userId, // your userId is given
                    paidTo = friendName, // this is friend's name not your name or the user who has added
                    userId = userId,
                    createdAt = now
                )
            )

            activityRepo.addActivity(
                friendId,
                Activities(
                    type = "FRIEND_DELETED",
                    message = "You were removed from ${userName}'s friends",
                    paidByUserId = userId, // your userId or the user who has removed from friends
                    paidBy = userName,  // name of user who has removed you
                    userId = friendId,
                    createdAt = now
                )
            )

            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }
}

