package com.code4galaxy.splitvise.data.repository

import com.code4galaxy.splitvise.data.datamodel.ExpenseDto
import com.code4galaxy.splitvise.data.datamodel.ParticipantShareDto
import com.code4galaxy.splitvise.data.mapper.toDomain
import com.code4galaxy.splitvise.data.mapper.toDto
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.ExpenseRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreExpenseRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : ExpenseRepository {

    private fun expensesCollection(groupId: String) =
        firestore.collection("groups").document(groupId).collection("expenses")

    override fun observeExpenses(groupId: String): Flow<ResultWrapper<List<Expense>>> = callbackFlow {
        trySend(ResultWrapper.Loading)

        val registration: ListenerRegistration = expensesCollection(groupId)
            // Fetch most recent first
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(ResultWrapper.Error(error))
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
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

    override suspend fun addExpense(groupId: String, expense: Expense): ResultWrapper<Unit> {
        return try {
            val dto = expense.toDto()
            val docRef = expensesCollection(groupId).document()

            dto.expenseId = docRef.id
            if (dto.date == null) dto.date = System.currentTimeMillis()

            // ensure shares list built from UID-based splitAmong
            dto.shares = expense.splitAmong.map { userId ->
                ParticipantShareDto(
                    userId = userId,
                    amountOwed = expense.amount / expense.splitAmong.size,
                    status = if (userId == expense.paidBy) "SETTLED" else "PENDING"
                )
            }

            docRef.set(dto).await()
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }

    private suspend fun updateMemberBalances(groupId: String, expense: Expense) {
        val groupRef = firestore.collection("groups").document(groupId)
        val membersCollection = groupRef.collection("members")

        val payer = expense.paidBy
        val amountPerPerson = expense.amount / expense.splitAmong.size

        expense.splitAmong.forEach { memberName ->
            val memberQuery = membersCollection
                .whereEqualTo("friends.name", memberName)
                .get()
                .await()

            if (!memberQuery.isEmpty) {
                val doc = memberQuery.documents.first()
                val currentOwe = doc.getDouble("friends.totalOwe") ?: 0.0
                val currentOwed = doc.getDouble("friends.totalOwed") ?: 0.0

                val (newOwe, newOwed) = when {
                    memberName != payer -> (currentOwe + amountPerPerson) to currentOwed
                    else -> currentOwe to (currentOwed + (amountPerPerson * (expense.splitAmong.size - 1)))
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


    override suspend fun deleteExpense(groupId: String, expenseId: String): ResultWrapper<Unit> {
        return try {
            expensesCollection(groupId).document(expenseId).delete().await()
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
        }
    }


    override fun getExpensesByGroup(groupId: String): Flow<List<Expense>> = callbackFlow {
        val listener = firestore.collection("groups")
            .document(groupId)
            .collection("expenses")
            .addSnapshotListener { snapshot, _ ->
                val expenses = snapshot?.documents?.mapNotNull { it.toObject(Expense::class.java) } ?: emptyList()
                trySend(expenses)
            }
        awaitClose { listener.remove() }
    }
}
