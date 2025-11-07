package com.code4galaxy.splitvise.data.datamodel

data class FriendDto(
    var id: String = "",
    var name: String = "",
    var email: String = "",
    var profileImage: String = "",
    var oweAmount: Double = 0.0,
    var owedAmount: Double = 0.0,
    var createdAt: Long? = null
)