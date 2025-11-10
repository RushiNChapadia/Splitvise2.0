package com.code4galaxy.splitvise.data.repository

import android.util.Log
import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.GroupRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreGroupRepository @Inject constructor(
    firestore: FirebaseFirestore,
    private val activityRepo: FirestoreActivityRepository // inject activity repo
) : GroupRepository {

    private val groupsCollection = firestore.collection("groups")

    override suspend fun addGroup(groupDto: GroupDto): ResultWrapper<Unit> {
        return try {
            Log.d("GroupRepo", groupDto.toString())

            val groupRef = groupsCollection.document(groupDto.groupId)
            groupRef.set(groupDto).await()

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
            groupsCollection.document(groupId).delete().await()
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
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


}