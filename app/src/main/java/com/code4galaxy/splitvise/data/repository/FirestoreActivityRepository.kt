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

    private fun activitiesCollection(userId: String) =
        firestore.collection("activities").document(userId)

    override suspend fun observeUserActivities(userId: String): Flow<ResultWrapper<List<Activities>>> =
        callbackFlow {
            trySend(ResultWrapper.Loading)

            // Listen to main activities collection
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

            // Listen for friends added
            val friendsListener = firestore.collection("friends")
                .whereEqualTo("userId", userId) // Problem
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    snapshot?.documentChanges?.forEach { change ->
                        if (change.type == DocumentChange.Type.ADDED) {
                            val friendName = change.document.getString("name") ?: return@forEach
                            val activity = Activities(
                                type = "FRIEND_ADDED",
                                message = "You added $friendName as a friend",
                                userId = userId,
                                createdAt = System.currentTimeMillis()
                            )
                            Log.d("friend listener data", activity.toString())
                            CoroutineScope(Dispatchers.IO).launch {
                                addActivity(userId, activity)
                            }
                        }
                    }
                }

            // Listen for groups created
            val groupsListener = firestore.collection("groups")
                .whereEqualTo("groupId", "073718f2-572e-48d0-9bd4-0a86affd1b86") // Matching criteria
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    snapshot?.documentChanges?.forEach { change ->
                        if (change.type == DocumentChange.Type.ADDED) {
                            val groupName = change.document.getString("groupName") ?: return@forEach
                            val groupId = change.document.id
                            val activity = Activities(
                                type = "GROUP_CREATED",
                                message = "You created the group $groupName",
                                userId = userId,
                                groupId = groupId,
                                createdAt = System.currentTimeMillis()
                            )
                            CoroutineScope(Dispatchers.IO).launch {
                                addActivity(userId, activity)
                            }
                        }
                    }
                }

            // Listen for settlements
            val settlementsListener = firestore.collection("settlements")
                .whereEqualTo("fromUserId", userId) // Matching criteria
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    snapshot?.documentChanges?.forEach { change ->
                        if (change.type == DocumentChange.Type.ADDED) {
                            val amount = change.document.getDouble("amount") ?: 0.0
                            val description = change.document.getString("description") ?: ""
                            val groupId = change.document.getString("groupId") ?: ""
                            val activity = Activities(
                                type = "ADD_EXPENSE",
                                message = "You added an expense of ₹$amount for $description",
                                userId = userId,
                                groupId = groupId,
                                createdAt = System.currentTimeMillis()
                            )
                            CoroutineScope(Dispatchers.IO).launch {
                                addActivity(userId, activity)
                            }
                        }
                    }
                }

//            Listen for expenses
            // --- Listen to Expenses collection ---
            val expensesListener = firestore.collection("expenses")
                .whereEqualTo("paidBy", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("FirestoreRepo", "Error fetching expenses", error)
                        return@addSnapshotListener
                    }

                    snapshot?.documentChanges?.forEach { change ->
                        val expense = change.document.toObject(ExpenseDto::class.java)

                        val activity = Activities(
                            type = "ADD_EXPENSE",
                            message = "You added an expense '${expense.title}' of ₹${expense.amount}",
                            userId = expense.paidBy!!,
                            groupId = expense.,
                            createdAt = System.currentTimeMillis()
                        )

                        CoroutineScope(Dispatchers.IO).launch {
                            addActivity(expense.paidBy!!, activity)
                        }
                    }
                }
            awaitClose {
                activitiesListener.remove()
                friendsListener.remove()
                groupsListener.remove()
                settlementsListener.remove()
                expensesListener.remove()
            }
        }

    override suspend fun addActivity(userId: String, activity: Activities): ResultWrapper<Unit> {
        return try {
            val ref = firestore.collection("activities").document()
            activity.activityId = ref.id
            ref.set(activity).await()
            ResultWrapper.Success(Unit) // return Success
        } catch (e: Exception) {
            ResultWrapper.Error(e) // return Error
        }
    }
}
