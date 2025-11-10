package com.code4galaxy.splitvise.data.datamodel


data class GroupDto(
    val groupId: String = "",
    val groupName: String = "",
    val createdBy: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val members: List<UserDto> = emptyList(),
    val memberIds: List<String> = emptyList(),
    val totalBalance: Double = 0.0,
    val groupImage: String = ""
)