package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.domain.model.Friend

data class AddFriendState(
    val isLoading: Boolean = false,
    val friends: List<Friend> = emptyList(),
    val error: String? = null
)

sealed class FriendUiEvent {
    data class ShowMessage(val message: String) : FriendUiEvent()
    object FriendAdded : FriendUiEvent()
    object FriendsLoaded : FriendUiEvent()
}