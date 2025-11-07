package com.code4galaxy.splitvise.presentation.view.intent

import com.code4galaxy.splitvise.domain.Friend

sealed class AddFriendIntent {
    data class AddFriend(val friendId: String, val friend: Friend) : AddFriendIntent()
}
