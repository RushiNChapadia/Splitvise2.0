package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.domain.model.Expense

data class GroupDetailsUiState(
    val isLoading: Boolean = true,
    val expenses: List<Expense> = emptyList(),
    val balances: Map<String, Double> = emptyMap(),
    val error: String? = null
)