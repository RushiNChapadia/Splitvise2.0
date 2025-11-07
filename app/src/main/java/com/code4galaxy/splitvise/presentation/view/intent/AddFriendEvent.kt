package com.code4galaxy.splitvise.presentation.view.intent

sealed class AddFriendEvent {
    data class AddFriend(
        val name: String,
        val email: String,
        val phone: String? = null
    ) : AddFriendEvent()

    object ImportFromContacts : AddFriendEvent()
}