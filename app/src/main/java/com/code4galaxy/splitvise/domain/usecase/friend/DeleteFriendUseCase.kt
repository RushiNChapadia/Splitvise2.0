package com.code4galaxy.splitvise.domain.usecase.friend

import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.FriendsRepository
import com.code4galaxy.splitvise.domain.usecase.expense.GetUserBalancesUseCase
import javax.inject.Inject

class DeleteFriendUseCase @Inject constructor(
    private val friendsRepository: FriendsRepository,
    private val getUserBalancesUseCase: GetUserBalancesUseCase
) {

    suspend operator fun invoke(
        currentUserId: String,
        friendId: String
    ): ResultWrapper<Unit> {

        when (val balancesResult = getUserBalancesUseCase(currentUserId)) {
            is ResultWrapper.Success -> {

                val balances = balancesResult.data
                val balanceWithFriend = balances[friendId] ?: 0.0

                if (balanceWithFriend != 0.0) {
                    return ResultWrapper.Error(
                        Exception("Settle your balance with this friend before deleting.")
                    )
                }
            }
            is ResultWrapper.Error -> {
                return ResultWrapper.Error(
                    Exception("Unable to check balance before deleting friend")
                )
            }
            else -> {
                return ResultWrapper.Error(Exception("Unknown balance check error"))
            }
        }

        return friendsRepository.deleteFriend(currentUserId, friendId)
    }
}
