package com.code4galaxy.splitvise.presentation.view.state
import com.code4galaxy.splitvise.domain.Friend

data class AddFriendState(
    val isLoading: Boolean = false,
    val expenses: List<Friend> = emptyList(),
    val error: String? = null

)

sealed class FriendUiEvent {
    data class ShowMessage(val message: String) : FriendUiEvent()
    object FriendAdded : FriendUiEvent()
}