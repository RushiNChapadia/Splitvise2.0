package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.domain.model.Friend

data class FriendViewState(
    val isLoading: Boolean = false,
    val friends: List<Friend> = emptyList(),
    val error: String? = null
)
