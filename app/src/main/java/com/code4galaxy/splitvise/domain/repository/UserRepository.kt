package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun addUser(user: UserDto): ResultWrapper<Unit>
    suspend fun getUser(userId: String): ResultWrapper<UserDto>
    fun observeUser(userId: String): Flow<ResultWrapper<UserDto>>

    suspend fun updateUserDetails(userId: String, name: String, phone: String, profileImage: String)
    suspend fun searchUsersByEmail(query: String, limit: Int = 10): ResultWrapper<List<UserDto>>
}