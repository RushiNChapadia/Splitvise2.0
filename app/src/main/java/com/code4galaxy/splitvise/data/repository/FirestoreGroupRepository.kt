package com.code4galaxy.splitvise.data.repository

import android.util.Log
import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FirestoreGroupRepository @Inject constructor(
    firestore: FirebaseFirestore,
    private val activityRepo: FirestoreActivityRepository
) : GroupRepository {

    private val groupsCollection = firestore.collection("groups")

    private val usersCollection = firestore.collection("users")

    override suspend fun addGroup(groupDto: GroupDto): ResultWrapper<Unit> {
        return try {

            val docRef = if (groupDto.groupId.isBlank()) {
                groupsCollection.document()
            } else {
                groupsCollection.document(groupDto.groupId)
            }
            val finalGroupId = docRef.id


            val finalImage = if (groupDto.groupImage.isBlank()) {
                com.code4galaxy.splitvise.presentation.util.GroupAvatars.randomName()
            } else groupDto.groupImage


            val finalDto = groupDto.copy(
                groupId = finalGroupId,
                groupImage = finalImage
            )

            Log.d("GroupRepo", groupDto.toString())

            val groupRef = groupsCollection.document(groupDto.groupId)
            groupRef.set(groupDto).await()
            docRef.set(finalDto).await()

            // Create activity for new group
            val activity = Activities(
                type = "GROUP_CREATED",
                message = "You created the group '${groupDto.groupName}'",
                userId = groupDto.createdBy,
                groupId = groupDto.groupId,
                createdAt = System.currentTimeMillis()
            )

            // Add activity to Firestore
            activityRepo.addActivity(groupDto.createdBy, activity)

            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    override suspend fun getGroup(userId: String): ResultWrapper<List<GroupDto>> {
        return try {
            val snapshot = groupsCollection
                .whereArrayContains("memberIds", userId)
                .get()
                .await()

            val groups = snapshot.documents.mapNotNull { doc ->
                try {
                    doc.toObject(GroupDto::class.java)
                } catch (e: Exception) {
                    null
                }
            }.sortedByDescending { it.createdAt }
            Log.d("GroupRepository", groups.toString())

            ResultWrapper.Success(groups)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    override suspend fun deleteGroup(groupId: String): ResultWrapper<Unit> {
        return try {
            val groupDocument = groupsCollection.document(groupId).get().await()
            Log.d("group document",groupDocument.toString())
            if (!groupDocument.exists()) {
                return ResultWrapper.Error(Exception("Group not found"))
            }

            val groupDto = groupDocument.toObject(GroupDto::class.java)
            groupDto ?: throw Exception("Failed to retrieve group data")

            // Delete the group document
            groupsCollection.document(groupId).delete().await()

            // Create activity for new group creation (or any other activity type you need)
            val activity = Activities(
                type = "GROUP_DELETED",
                message = "You deleted the group '${groupDto.groupName}'",
                userId = groupDto.createdBy,
                groupId = "",
                createdAt = System.currentTimeMillis()
            )

            activityRepo.addActivity(groupDto.createdBy, activity)

            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            // Return error with exception
            ResultWrapper.Error(e)
        }
    }


    override suspend fun getGroupById(groupId: String): ResultWrapper<GroupDto?> {
        return try {
            val snapshot = groupsCollection.document(groupId).get().await()
            val group = snapshot.toObject(GroupDto::class.java)
            ResultWrapper.Success(group)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    override suspend fun getGroupMembers(groupId: String): List<UserDto> {
        return try {
            val snapshot = groupsCollection.document(groupId).get().await()
            val group = snapshot.toObject(GroupDto::class.java)
            group?.members ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Resolve members from memberIds ∪ {createdBy}, not the embedded 'members' list.
     * Handles Firestore whereIn(…10 max) via chunking and preserves input order.
     */
    override suspend fun getGroupMembersv1(groupId: String): List<UserDto> = withContext(Dispatchers.IO) {
        try {
            // 1) Load group
            val groupSnap = groupsCollection.document(groupId).get().await()
            val group = groupSnap.toObject(GroupDto::class.java) ?: return@withContext emptyList()

            // 2) Build unique ids = memberIds U {createdBy}
            val ids = (group.memberIds + group.createdBy)
                .filter { it.isNotBlank() }
                .distinct()

            if (ids.isEmpty()) return@withContext emptyList()

            // 3) Firestore whereIn supports up to 10 values — chunk them
            val chunks = ids.chunked(10)

            // 4) Fetch each chunk in parallel
            val fetched: List<UserDto> = coroutineScope {
                chunks.map { chunk ->
                    async {
                        usersCollection
                            .whereIn("userId", chunk)
                            .get()
                            .await()
                            .documents
                            .mapNotNull { it.toObject(UserDto::class.java) }
                    }
                }.awaitAll().flatten()
            }

            // 5) Preserve original ids order; fill placeholders when a user doc is missing
            val byId = fetched.associateBy { it.userId }
            ids.map { id -> byId[id] ?: UserDto(userId = id, name = "") }
        } catch (e: Exception) {
            emptyList()
        }
    }


}