package com.code4galaxy.splitvise.data.repository


import com.code4galaxy.splitvise.data.datamodel.ExpenseDto
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.data.mapper.toDomain
import com.code4galaxy.splitvise.data.mapper.toDto
import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.ExpenseRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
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
        trySend(ResultWrapper.Loading) // initial
        val registration: ListenerRegistration = expensesCollection(groupId)
            .orderBy("date")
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
            // convert to DTO and add
            val dto = expense.toDto()
            // Use collection add to generate id, then set createdAt and id fields
            val docRef = expensesCollection(groupId).document() // create new doc with id
            dto.expenseId = docRef.id
            // Ensure createdAt is present
            if (dto.date == null) dto.date = System.currentTimeMillis()
            docRef.set(dto).await()
            ResultWrapper.Success(Unit)
        } catch (e: Exception) {
            ResultWrapper.Error(e)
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

}
