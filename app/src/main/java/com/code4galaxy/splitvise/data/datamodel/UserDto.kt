package com.code4galaxy.splitvise.data.datamodel

import com.code4galaxy.splitvise.domain.model.Friend

data class UserDto(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val profileImage: String = "",
    val isPremiumUser: Boolean = false,
    val phone: String = "",
    val totalOwe: Double = 0.0,
    val totalOwed: Double = 0.0,
    val friends: List<Friend>? = null
)
