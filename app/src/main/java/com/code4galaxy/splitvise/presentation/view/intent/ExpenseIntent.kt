package com.code4galaxy.splitvise.presentation.view.intent


import com.code4galaxy.splitvise.domain.Expense
import com.code4galaxy.splitvise.presentation.viewmodel.ExpenseInputUiModel

// Intents (user actions)
sealed class ExpenseIntent {
    data class LoadExpenses(val groupId: String) : ExpenseIntent()
    data class AddExpense(val expenseInput: ExpenseInputUiModel) : ExpenseIntent()
    data class DeleteExpense(val groupId: String, val expenseId: String) : ExpenseIntent()
}