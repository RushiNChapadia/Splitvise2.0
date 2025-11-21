package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.ResultWrapper

interface FriendsRepository {
    suspend fun addFriend(friend: Friend): ResultWrapper<Unit>
    suspend fun getFriends(userId: String): ResultWrapper<List<Friend>>
    suspend fun deleteFriend(userId: String, friendId: String): ResultWrapper<Unit>
}