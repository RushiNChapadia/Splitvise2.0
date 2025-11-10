package com.code4galaxy.splitvise.domain.usecase.friend

import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import javax.inject.Inject

class SettleFriendUseCase @Inject constructor(
    private val repository: FriendsRepository
) {
    suspend operator fun invoke(friend: Friend): ResultWrapper<Unit> {
        val settledFriend = friend.copy(
            statusText = "Settled up",
            amount = 0.0
        )

        return repository.addFriend(settledFriend)
    }
}
