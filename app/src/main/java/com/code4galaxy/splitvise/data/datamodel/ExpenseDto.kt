package com.code4galaxy.splitvise.data.datamodel

data class ExpenseDto(
    var id: String? = null,
    var title: String? = null,
    var description: String? = null,
    var paidBy: String? = null,
    var amount: Double? = null,
    var category: String? = null,
    var createdAt: Long? = null
)