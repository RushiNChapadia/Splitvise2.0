package com.code4galaxy.splitvise.data.datamodel





data class ExpenseDto(
    var expenseId: String? = null,
    var title: String? = null,
    var amount: Double? = null,
    var paidBy: String? = null,
    var splitAmong: List<String>? = null,
    var date: Long? = null,
    var category: String? = null,
    var placeId: String? = null,
    var placeName: String? = null,
    var notes: String? = null,
    var groupId: String? = null,
    var shares: List<ParticipantShareDto>? = null
)




