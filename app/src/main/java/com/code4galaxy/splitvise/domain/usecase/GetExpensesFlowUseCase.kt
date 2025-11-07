package com.code4galaxy.splitvise.domain.usecase

import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.ExpenseRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetExpensesFlowUseCase @Inject constructor(
    private val repo: ExpenseRepository
) {
    operator fun invoke(groupId: String): Flow<ResultWrapper<List<Expense>>> =
        repo.observeExpenses(groupId)
}

class AddExpenseUseCase @Inject constructor(
    private val repo: ExpenseRepository
) {
    suspend operator fun invoke(groupId: String, expense: Expense): ResultWrapper<Unit> =
        repo.addExpense(groupId, expense)
}

class DeleteExpenseUseCase @Inject constructor(
    private val repo: ExpenseRepository
) {
    suspend operator fun invoke(groupId: String, expenseId: String): ResultWrapper<Unit> =
        repo.deleteExpense(groupId, expenseId)
}
