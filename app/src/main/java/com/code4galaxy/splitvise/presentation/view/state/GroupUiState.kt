package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.data.datamodel.GroupDto

sealed class GroupUiState {
    data object Idle : GroupUiState()
    data object Loading : GroupUiState()
    data class Success(val groups: List<GroupDto>) : GroupUiState()
    data class Error(val message: String) : GroupUiState()
}

data class GroupScreenState(
    val groupsState: GroupUiState = GroupUiState.Idle,
    val isAddingGroup: Boolean = false,
    val isDeletingGroup: Boolean = false,
    val showAddDialog: Boolean = false
)