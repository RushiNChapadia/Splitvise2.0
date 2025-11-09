package com.code4galaxy.splitvise.data.repository

import android.util.Log
import com.code4galaxy.splitvise.data.datamodel.ExpenseDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.viewmodel.Activities
import com.code4galaxy.splitvise.domain.repository.ActivityRepository
import com.google.firebase.firestore.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreActivityRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : ActivityRepository {

    override suspend fun observeUserActivities(userId: String): Flow<ResultWrapper<List<Activities>>> =
        callbackFlow {
            trySend(ResultWrapper.Loading)

            val activitiesListener = firestore.collection("activities")
                .whereEqualTo("userId", userId)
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

            awaitClose { activitiesListener.remove() }
        }

    override suspend fun addActivity(userId: String, activity: Activities): ResultWrapper<Unit> {
        return try {
            val ref = firestore.collection("activities").document()
            val newActivity = activity.copy(activityId = ref.id)
            ref.set(newActivity).await()
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }
}

