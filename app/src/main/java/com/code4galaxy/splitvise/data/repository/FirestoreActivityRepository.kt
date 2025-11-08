package com.code4galaxy.splitvise.data.repository

import android.util.Log
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.viewmodel.Activities
import com.code4galaxy.splitvise.domain.repository.ActivityRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreActivityRepository @Inject constructor
    (
    private val firestore: FirebaseFirestore
) : ActivityRepository {

    private fun activitiesCollection(userId: String) =
        firestore.collection("users").document(userId).collection("activities")

    override fun observeUserActivities(userId: String): Flow<ResultWrapper<List<Activities>>> =
        callbackFlow {
            trySend(ResultWrapper.Loading)
            Log.d("User Id", userId)
            val registration = activitiesCollection(userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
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
            awaitClose { registration.remove() }
        }

    override suspend fun addActivity(userId: String, activity: Activities): ResultWrapper<Unit> {
        return try {
            val ref = activitiesCollection(userId).document()
            activity.activityId = ref.id
            ref.set(activity).await()
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

//    fun addDummyActivities(userId: String) {
//        val db = FirebaseFirestore.getInstance()
//        val activitiesCollection = db.collection("activities")
//
//        val dummyActivities = listOf(
//            hashMapOf(
//                "activityId" to "act1",
//                "type" to "ADD_EXPENSE",
//                "message" to "You added a new expense for LunchTrip",
//                "userId" to userId,
//                "groupId" to "groupA",
//                "createdAt" to System.currentTimeMillis()
//            ),
//            hashMapOf(
//                "activityId" to "act2",
//                "type" to "SETTLE_UP",
//                "message" to "You settled ₹200 with Alex",
//                "userId" to userId,
//                "groupId" to "groupA",
//                "createdAt" to System.currentTimeMillis() - 1000000
//            ),
//            hashMapOf(
//                "activityId" to "act3",
//                "type" to "JOINED_GROUP",
//                "message" to "You joined the group ‘Goa Trip’",
//                "userId" to userId,
//                "groupId" to "groupB",
//                "createdAt" to System.currentTimeMillis() - 2000000
//            )
//        )
//
//        for (activity in dummyActivities) {
//            activitiesCollection
//                .add(activity)
//                .addOnSuccessListener { docRef ->
//                    Log.d("Firestore", "Added dummy activity: ${docRef.id}")
//                }
//                .addOnFailureListener { e ->
//                    Log.e("Firestore", "Error adding dummy data", e)
//                }
//        }
//    }
}