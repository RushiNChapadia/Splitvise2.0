package com.code4galaxy.splitvise.data.repository

import android.util.Log
import com.code4galaxy.splitvise.data.datamodel.Activities
import com.code4galaxy.splitvise.data.datamodel.ExpenseDto
import com.code4galaxy.splitvise.data.mapper.toDomain
import com.code4galaxy.splitvise.data.mapper.toDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Expense
import com.code4galaxy.splitvise.domain.repository.ExpenseRepository
import com.code4galaxy.splitvise.domain.usecase.UserPreferencesManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreExpenseRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val activityRepo: FirestoreActivityRepository,
    private val userPrefs: UserPreferencesManager
) : ExpenseRepository {

    // ----- Helpers -----

    private fun expensesCollection(groupId: String) =
        firestore.collection("groups")
            .document(groupId)
            .collection("expenses")

    // ----- Observe expenses for a group -----

    override fun observeExpenses(groupId: String): Flow<ResultWrapper<List<Expense>>> =
        callbackFlow {
            trySend(ResultWrapper.Loading)

            val registration: ListenerRegistration = expensesCollection(groupId)
                .orderBy("date", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(ResultWrapper.Error(error))
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val list: List<Expense> = snapshot.documents.mapNotNull { doc ->
                            try {
                                val dto = doc.toObject(ExpenseDto::class.java)
                                dto?.expenseId = doc.id
                                dto?.toDomain()
                            } catch (e: Exception) {
                                null
                            }
                        }
                        trySend(ResultWrapper.Success(list))
                    } else {
                        trySend(ResultWrapper.Success(emptyList()))
                    }
                }

            awaitClose { registration.remove() }
        }

    // ----- Add expense -----

    override suspend fun addExpense(
        groupId: String,
        expense: Expense
    ): ResultWrapper<Unit> {
        return try {
            // Convert domain -> DTO (shares already computed in ViewModel)
            val dto = expense.toDto()
            val docRef = expensesCollection(groupId).document()

            dto.expenseId = docRef.id
            if (dto.date == null) {
                dto.date = System.currentTimeMillis()
            }

            // Just store the DTO with its shares
            docRef.set(dto).await()

            // Get group name for activity log
            val groupSnapshot = firestore.collection("groups")
                .document(groupId)
                .get()
                .await()

            val groupName = groupSnapshot.getString("groupName")

            // Fire and forget activity
            addActivityForExpense(groupName, dto)

            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    // ----- Activity logging -----

    private suspend fun addActivityForExpense(
        groupName: String?,
        expenseDto: ExpenseDto
    ) {
        try {
            val currency = userPrefs.getCurrency().first()
            val currentUserId = userPrefs.getUserId().first() ?: "NONE"
            Log.d("expense","$expenseDto")

            val currentUserName = firestore.collection("users")
                .document(currentUserId!!)
                .get()
                .await()
                .getString("name")

            // Add the activity to the people who are involved in shares
            // And In activity screen check if the paidByUserId == userId then it means it was added by you.
            expenseDto.shares?.forEach{
                if (it.amountOwed?.toInt() != 0){
                    val activity = Activities(
                        type = "ADD_EXPENSE",
//                message = "You added expense '${expenseDto.title}' of $currency ${expenseDto.amount}",
                        paidByUserId = currentUserId?:"",
                        paidBy = currentUserName?:"",
                        amount = expenseDto.amount?:0.0,
                        userId = it.userId?:"",
                        groupId = groupName ?: "",
                        createdAt = System.currentTimeMillis()
                    )
                    activityRepo.addActivity(it.userId!!, activity)
                }
            }
//            val activity = Activities(
//                type = "ADD_EXPENSE",
////                message = "You added expense '${expenseDto.title}' of $currency ${expenseDto.amount}",
//                userId = currentUserId,
//                groupId = groupName ?: "",
//                createdAt = System.currentTimeMillis()
//            )
//
//            activityRepo.addActivity(currentUserId, activity)
        } catch (_: Exception) {
            // Swallow – activity failures shouldn't break addExpense
        }
    }

    // ----- (Optional) member balances – currently unused -----

    private suspend fun updateMemberBalances(groupId: String, expense: Expense) {
        val groupRef = firestore.collection("groups").document(groupId)
        val membersCollection = groupRef.collection("members")

        val payer = expense.paidBy
        val amountPerPerson = if (expense.splitAmong.isNotEmpty()) {
            expense.amount / expense.splitAmong.size
        } else {
            0.0
        }

        expense.splitAmong.forEach { memberName ->
            val memberQuery = membersCollection
                .whereEqualTo("friends.name", memberName)
                .get()
                .await()

            if (!memberQuery.isEmpty) {
                val doc = memberQuery.documents.first()
                val currentOwe = doc.getDouble("friends.totalOwe") ?: 0.0
                val currentOwed = doc.getDouble("friends.totalOwed") ?: 0.0

                val (newOwe, newOwed) = if (memberName != payer) {
                    (currentOwe + amountPerPerson) to currentOwed
                } else {
                    currentOwe to (currentOwed + amountPerPerson * (expense.splitAmong.size - 1))
                }

                doc.reference.update(
                    mapOf(
                        "friends.totalOwe" to newOwe,
                        "friends.totalOwed" to newOwed
                    )
                ).await()
            }
        }
    }

    // ----- Delete expense -----

    override suspend fun deleteExpense(
        groupId: String,
        expenseId: String
    ): ResultWrapper<Unit> {
        return try {
            expensesCollection(groupId).document(expenseId).delete().await()
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    // ----- Simple list of expenses for a group (no ResultWrapper) -----

    override fun getExpensesByGroup(groupId: String): Flow<List<Expense>> = callbackFlow {
        val listener = firestore.collection("groups")
            .document(groupId)
            .collection("expenses")
            .addSnapshotListener { snapshot, _ ->
                val expenses: List<Expense> =
                    snapshot?.documents?.mapNotNull { doc ->
                        try {
                            val dto = doc.toObject(ExpenseDto::class.java)
                            dto?.expenseId = doc.id
                            dto?.toDomain()
                        } catch (e: Exception) {
                            null
                        }
                    } ?: emptyList()

                trySend(expenses)
            }

        awaitClose { listener.remove() }
    }

    // ----- All expenses for a user across groups -----

    override suspend fun getAllUserExpenses(userId: String): ResultWrapper<List<Expense>> {
        return try {
            // Get all groups user is in
            val groupsSnapshot = firestore.collection("groups")
                .whereArrayContains("memberIds", userId)
                .get()
                .await()

            val allExpenses = mutableListOf<Expense>()

            // For each group, fetch its expenses, map DTO -> domain
            groupsSnapshot.documents.forEach { groupDoc ->
                val groupId = groupDoc.id
                val expensesSnapshot = expensesCollection(groupId).get().await()

                expensesSnapshot.documents.mapNotNullTo(allExpenses) { doc ->
                    try {
                        val dto = doc.toObject(ExpenseDto::class.java)
                        dto?.expenseId = doc.id
                        dto?.toDomain()
                    } catch (e: Exception) {
                        null
                    }
                }
            }

            ResultWrapper.Success(allExpenses)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }
}
