package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.presentation.view.feature.friend.EmailSuggestion

data class AddFriendState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val friends: List<Friend> = emptyList(),
    val emailSuggestions: List<EmailSuggestion> = emptyList()
)

sealed class FriendUiEvent {
    data class ShowMessage(val message: String) : FriendUiEvent()
    object FriendAdded : FriendUiEvent()
    object FriendsLoaded : FriendUiEvent()
}