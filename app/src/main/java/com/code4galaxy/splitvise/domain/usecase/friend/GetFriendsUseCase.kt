package com.code4galaxy.splitvise.domain.usecase.friend

import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import javax.inject.Inject

class GetFriendsUseCase @Inject constructor(
    private val repository: FriendsRepository
) {
    suspend operator fun invoke(userId: String): ResultWrapper<List<Friend>> {
        return repository.getFriends(userId)
    }
}