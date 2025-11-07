package com.code4galaxy.splitvise.data.datamodel

data class UserDto(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val profileImage: String = "",
    val isPremiumUser: Boolean = false
)
