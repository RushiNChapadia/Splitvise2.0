package com.code4galaxy.splitvise.domain.model



data class Expense(
    val id: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val paidBy: String = "",
    val splitAmong: List<String> = emptyList(),
    val groupId: String = "",
    val date: Long = 0L,
    // Optional semantic category (e.g., Food, Groceries, Fuel)
    val category: String? = null,
    // Optional place info
    val placeId: String? = null,
    val placeName: String? = null,

    // NEW: per-participant calculated share
    val shares: List<ParticipantShare> = emptyList()
)

