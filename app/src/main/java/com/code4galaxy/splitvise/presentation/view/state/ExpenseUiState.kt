package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.domain.model.Expense

data class ExpenseUiState(
    val isLoading: Boolean = false,
    val expenses: List<Expense> = emptyList(),
    val balances: Map<String, Double> = emptyMap(),
    val error: String? = null
)

sealed class ExpenseUiEvent {
    data class ShowMessage(val message: String) : ExpenseUiEvent()
    object ExpenseAdded : ExpenseUiEvent()
    object ExpenseDeleted : ExpenseUiEvent()
}