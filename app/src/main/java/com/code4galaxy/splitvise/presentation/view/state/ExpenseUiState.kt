package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.domain.Expense

data class ExpenseUiState(
    val isLoading: Boolean = false,
    val expenses: List<Expense> = emptyList(),
    val error: String? = null
)

sealed class ExpenseUiEvent {
    data class ShowMessage(val message: String) : ExpenseUiEvent()
    object ExpenseAdded : ExpenseUiEvent()
}