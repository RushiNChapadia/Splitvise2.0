package com.code4galaxy.splitvise.domain.model

data class BalanceBreakdown(
    val groupId: String,
    val groupName: String,
    val amount: Double
)

data class UserBalanceDetail(
    val userId: String,
    val totalBalance: Double,
    val breakdowns: List<BalanceBreakdown>
)