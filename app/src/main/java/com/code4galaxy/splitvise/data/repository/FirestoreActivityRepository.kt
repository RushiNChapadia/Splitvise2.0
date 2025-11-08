package com.code4galaxy.splitvise.data.repository

import android.util.Log
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.viewmodel.Activities
import com.code4galaxy.splitvise.domain.repository.ActivityRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class FirestoreActivityRepository @Inject constructor
    (
    private val firestore: FirebaseFirestore
) : ActivityRepository {
    private fun activitiesCollection(userId: String) =
        firestore.collection("activities").document(userId).collection("activity")

    override fun observeUserActivities(userId: String): Flow<ResultWrapper<List<Activities>>> =
        callbackFlow {
            trySend(ResultWrapper.Loading) // initial
            val db = FirebaseFirestore.getInstance()
            val registration = db.collection("activities")
                .whereEqualTo("userId", userId)
                .orderBy("createdBy")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) { //if error
                        trySend(ResultWrapper.Error(error))
                        return@addSnapshotListener
                    }
                    val activities = snapshot?.documents?.mapNotNull { doc ->
                        doc.toObject(Activities::class.java)?.copy(activityId = doc.id)
                    } ?: emptyList()
                    trySend(ResultWrapper.Success(activities))
                }
        }

    override fun addActivity(userId: String): ResultWrapper<Unit> {
        return try {
            val db = FirebaseFirestore.getInstance()
            val activity = Activities(
                activityId = "A001",
                type = "ADD_EXPENSE",
                message = "You added a new expense",
                userId = "U123",
                groupId = "G001"
            )
            db.collection("activities")
                .document(activity.userId) // get the user document
                .set(activity)  // add the activity data into db
                .addOnSuccessListener { docRef ->
                    Log.d("Firestore", "Added activity into DB")
                }
                .addOnFailureListener { e ->
                    Log.e("Firestore", "Error adding document", e)
                }

        } catch (e: Exception) {
            ResultWrapper.Error(e)
        } as ResultWrapper<Unit>
    }
}