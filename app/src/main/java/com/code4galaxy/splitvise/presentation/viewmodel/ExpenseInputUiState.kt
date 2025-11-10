package com.code4galaxy.splitvise.presentation.viewmodel

data class ExpenseInputUiModel(
    val title: String = "",
    val amount: Double = 0.0,
    val paidBy: String = "",
    val selectedPeople: List<String> = emptyList(),
    val groupId: String = "",
    val date: Long = System.currentTimeMillis()
)
