package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.ResultWrapper

interface FriendsRepository {
    suspend fun addFriend(friendId: String, friend: Friend): ResultWrapper<Unit>
}