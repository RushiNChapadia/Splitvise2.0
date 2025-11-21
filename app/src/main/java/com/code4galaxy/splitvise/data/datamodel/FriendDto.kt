package com.code4galaxy.splitvise.data.datamodel

data class FriendDto(
    var id: String? = null,
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var profileImage: String = "",
    var oweAmount: Double = 0.0,
    var owedAmount: Double = 0.0,
    var userId: String = "",
    var createdAt: Long? = null,
    var userRef: String = "",
    var deleted: Boolean = false
)

