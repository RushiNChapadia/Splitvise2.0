package com.code4galaxy.splitvise.data.datamodel

import com.code4galaxy.splitvise.domain.Friend

data class UserDto(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val profileImage: String = "",
    val isPremiumUser: Boolean = false
)
