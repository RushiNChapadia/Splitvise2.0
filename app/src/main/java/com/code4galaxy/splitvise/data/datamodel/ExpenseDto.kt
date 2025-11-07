package com.code4galaxy.splitvise.data.datamodel

import com.code4galaxy.splitvise.domain.Expense

//class ExpenseDto(
//    var id: String? = null,
//    var title: String? = null,
//    var description: String? = null,
//    var paidBy: String? = null,
//    var amount: Double? = null,
//    var category: String? = null,
//    var createdAt: Long? = null
//)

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

val dummyExpenses = listOf(
    Expense(
        expenseId = "1",
        title = "Dinner",
        amount = 60.0,
        paidBy = "You",
        splitAmong = listOf("You", "Alex", "Sarah"),
        notes = "Dinner at BBQ",
        groupId = "GoaTrip"
    ),
    Expense(
        expenseId = "2",
        title = "Cab Ride",
        amount = 30.0,
        paidBy = "Alex",
        splitAmong = listOf("You", "Alex"),
        notes = "Airport pickup",
        groupId = "GoaTrip"
    )
)