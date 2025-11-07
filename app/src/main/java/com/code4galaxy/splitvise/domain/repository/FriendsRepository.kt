package com.code4galaxy.splitvise.domain.repository

import com.code4galaxy.splitvise.domain.Friend
import com.code4galaxy.splitvise.domain.ResultWrapper

interface FriendsRepository {
    suspend fun addFriend(friendId: String, friend: Friend): ResultWrapper<Unit>
}