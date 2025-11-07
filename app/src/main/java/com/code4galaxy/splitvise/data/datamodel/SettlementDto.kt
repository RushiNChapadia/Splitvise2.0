package com.code4galaxy.splitvise.data.datamodel

data class SettlementDto(
    var id: String? = null,
    var fromUserId: String? = null,
    var toUserId: String? = null,
    var amount: Double? = null,
    var groupId: String? = null,
    var createdAt: Long? = null,
    var status: String? = "completed"
)
