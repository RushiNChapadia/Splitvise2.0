package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.data.datamodel.Friend

data class AddFriendState(
    val result: AddFriendResult = AddFriendResult.Idle,
    val friend: Friend? = null
)