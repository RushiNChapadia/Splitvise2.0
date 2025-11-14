package com.code4galaxy.splitvise.data.repository

import android.util.Log
import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.ActivityRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreActivityRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : ActivityRepository {

    private fun activityCollection() = firestore.collection("activities")

    override suspend fun addActivity(userId: String, activity: Activities): ResultWrapper<Unit> {
        return try {
            val ref = activityCollection().document()
            val newActivity = activity.copy(activityId = ref.id)
            ref.set(newActivity).await()
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    override suspend fun observeUserActivities(userId: String): Flow<ResultWrapper<List<Activities>>> = callbackFlow {
        trySend(ResultWrapper.Loading)

        //  attaching snap shot listener to firebase in remote.
        val listener = activityCollection()
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING) // new to old
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(ResultWrapper.Error(error))
                    return@addSnapshotListener
                }

                val activities = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Activities::class.java)?.copy(activityId = doc.id)
                } ?: emptyList()

                trySend(ResultWrapper.Success(activities))
            }

        awaitClose { listener.remove() }
    }

    fun observeGroupActivities(groupId: String): Flow<ResultWrapper<List<Activities>>> = callbackFlow {
        trySend(ResultWrapper.Loading)

        val listener = activityCollection()
            .whereEqualTo("groupId", groupId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(ResultWrapper.Error(error))
                    return@addSnapshotListener
                }

                val activities = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Activities::class.java)?.copy(activityId = doc.id)
                } ?: emptyList()

                trySend(ResultWrapper.Success(activities))
            }

        awaitClose { listener.remove() }
    }
}
