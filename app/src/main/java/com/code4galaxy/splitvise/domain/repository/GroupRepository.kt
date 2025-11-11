package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.data.datamodel.FriendDto
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.ResultWrapper

interface GroupRepository {
    suspend fun addGroup(groupDto: GroupDto): ResultWrapper<Unit>
    suspend fun getGroup(userId: String): ResultWrapper<List<GroupDto>>
    suspend fun deleteGroup(groupId: String): ResultWrapper<Unit>
    suspend fun getGroupById(groupId: String): ResultWrapper<GroupDto?>

    suspend fun getGroupMembers(groupId: String): List<UserDto>

    suspend fun getGroupMembersv1(groupId: String): List<UserDto>

    /*suspend fun updateGroup(groupDto: GroupDto): ResultWrapper<Unit>
    fun observeGroups(userId: String): Flow<ResultWrapper<List<GroupDto>>>
    suspend fun addMemberToGroup(groupId: String, member: UserDto): ResultWrapper<Unit>
    suspend fun removeMemberFromGroup(groupId: String, userId: String): ResultWrapper<Unit>*/
}