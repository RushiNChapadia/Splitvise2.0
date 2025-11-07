package com.code4galaxy.splitvise.presentation.view.state

sealed class AddFriendResult {
    object Idle : AddFriendResult()
    object Loading : AddFriendResult()
    object Success : AddFriendResult()
    data class Error(val message: String) : AddFriendResult()
}