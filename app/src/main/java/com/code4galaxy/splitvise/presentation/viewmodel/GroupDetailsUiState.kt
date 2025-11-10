package com.code4galaxy.splitvise.presentation.viewmodel


import com.code4galaxy.splitvise.domain.Expense

data class GroupDetailsUiState(
    val isLoading: Boolean = true,
    val expenses: List<Expense> = emptyList(),
    val balances: Map<String, Double> = emptyMap(),
    val error: String? = null
)
