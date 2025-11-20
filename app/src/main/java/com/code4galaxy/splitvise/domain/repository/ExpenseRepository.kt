package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeExpenses(groupId: String): Flow<ResultWrapper<List<Expense>>>
    suspend fun addExpense(groupId: String, expense: Expense): ResultWrapper<Unit>
    suspend fun deleteExpense(groupId: String, expenseId: String): ResultWrapper<Unit>

    fun getExpensesByGroup(groupId: String): Flow<List<Expense>>
    suspend fun getAllUserExpenses(userId: String): ResultWrapper<List<Expense>>

}