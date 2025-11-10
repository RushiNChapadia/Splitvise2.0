package com.code4galaxy.splitvise.data.datamodel

import com.code4galaxy.splitvise.domain.Expense



data class ExpenseDto(
    var expenseId: String? = null,
    var title: String? = null,
    var amount: Double? = null,
    var paidBy: String? = null,
    var splitAmong: List<String>? = null,
    var date: Long? = null,
    var notes: String? = null,
    var groupId: String? = null,
    var shares: List<ParticipantShareDto>? = null
)

data class ParticipantShareDto(
    var userId: String? = null,
    var amountOwed: Double? = null,
    var status: String? = null
)


