package com.code4galaxy.splitvise.presentation.view.intent


import com.code4galaxy.splitvise.domain.Expense

// Intents (user actions)
sealed class ExpenseIntent {
    data class LoadExpenses(val groupId: String) : ExpenseIntent()
    data class AddExpense(val groupId: String, val expense: Expense) : ExpenseIntent()
    data class DeleteExpense(val groupId: String, val expenseId: String) : ExpenseIntent()
}
