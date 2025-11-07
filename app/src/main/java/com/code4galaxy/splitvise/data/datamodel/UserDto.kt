package com.code4galaxy.splitvise.data.datamodel

import com.code4galaxy.splitvise.domain.Friend

data class UserDto(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImage: String = "",
    val totalOwe: Double = 0.0,
    val totalOwed: Double = 0.0,
    val friends: List<Friend> = emptyList() // friend userIds
)
