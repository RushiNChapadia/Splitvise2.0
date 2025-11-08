package com.code4galaxy.splitvise.domain.usecase.friend

import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import javax.inject.Inject

class AddFriendUseCase @Inject constructor(
    private val repo: FriendsRepository
) {
    suspend operator fun invoke(friend: Friend): ResultWrapper<Unit> =
        repo.addFriend(friend)
}