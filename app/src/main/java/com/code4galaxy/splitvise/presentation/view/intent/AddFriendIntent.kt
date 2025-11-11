package com.code4galaxy.splitvise.presentation.view.intent

import com.code4galaxy.splitvise.domain.model.Friend

sealed class AddFriendIntent {
    data class AddFriend(val friend: Friend) : AddFriendIntent()
    data class LoadFriends(val userId: String) : AddFriendIntent()

    data class SearchEmail(val query: String) : AddFriendIntent()
}
