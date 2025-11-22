package com.code4galaxy.splitvise.data.datamodel

data class SettlementDto(
    var id: String? = null,
    var fromUserId: String? = null,
    var toUserId: String? = null,
    var amount: Double? = null,
    var note: String? = null,
    var groupId: String? = null,
    var groups: List<String>? = null,
    var type: String? = "friend",
    var status: String? = "completed",
    var createdAt: Long? = null
)