package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.GroupDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.usecase.chat.SendGroupMessageUseCase
import com.code4galaxy.splitvise.domain.usecase.group.*
import com.code4galaxy.splitvise.presentation.view.intent.GroupIntent
import com.code4galaxy.splitvise.presentation.view.state.GroupScreenState
import com.code4galaxy.splitvise.presentation.view.state.GroupUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupViewModel @Inject constructor(
    private val addGroupUseCase: AddGroupUseCase,
    private val getGroupsUseCase: GetGroupsUseCase,
    private val deleteGroupUseCase: DeleteGroupUseCase,
    private val getGroupByIdUseCase: GetGroupByIdUseCase,
    private val sendMessageUseCase: SendGroupMessageUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GroupScreenState())
    val state: StateFlow<GroupScreenState> = _state.asStateFlow()

    fun handleIntent(intent: GroupIntent) {
        when (intent) {
            is GroupIntent.LoadGroups -> loadGroups(intent.userId)
            is GroupIntent.AddGroup -> addGroup(intent.groupDto)
            is GroupIntent.DeleteGroup -> deleteGroup(intent.groupId)
            is GroupIntent.GetGroupById -> getGroupById(intent.groupId)
            is GroupIntent.ShowAddDialog -> _state.update { it.copy(showAddDialog = true) }
            is GroupIntent.HideAddDialog -> _state.update { it.copy(showAddDialog = false) }
        }
    }

    private fun loadGroups(userId: String) {
        viewModelScope.launch {
            _state.update { it.copy(groupsState = GroupUiState.Loading) }

            when (val result = getGroupsUseCase(userId)) {
                is ResultWrapper.Success -> {
                    _state.update {
                        it.copy(groupsState = GroupUiState.Success(result.data))
                    }
                }
                is ResultWrapper.Error -> {
                    _state.update {
                        it.copy(
                            groupsState = GroupUiState.Error(
                                result.throwable.message ?: "Failed to load groups"
                            )
                        )
                    }
                }
                is ResultWrapper.Loading -> {
                    _state.update { it.copy(groupsState = GroupUiState.Loading) }
                }
            }
        }
    }

    fun sendMessage(groupId: String, userId: String, text: String) {
        viewModelScope.launch {
            sendMessageUseCase(
                groupId = groupId,
                senderId = userId,
                text = "my text"
            )
        }
    }
    private fun addGroup(groupDto: GroupDto) {
        viewModelScope.launch {
            _state.update { it.copy(isAddingGroup = true) }

            when (val result = addGroupUseCase(groupDto)) {
                is ResultWrapper.Success -> {
                    _state.update {
                        it.copy(
                            isAddingGroup = false,
                            showAddDialog = false
                        )
                    }
                    // Reload groups after adding
                    loadGroups(groupDto.createdBy)
                }
                is ResultWrapper.Error -> {
                    _state.update {
                        it.copy(
                            isAddingGroup = false,
                            groupsState = GroupUiState.Error(
                                result.throwable.message ?: "Failed to add group"
                            )
                        )
                    }
                }
                is ResultWrapper.Loading -> {
                    _state.update { it.copy(isAddingGroup = true) }
                }
            }
        }
    }

    private fun deleteGroup(groupId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isDeletingGroup = true) }

            when (val result = deleteGroupUseCase(groupId)) {
                is ResultWrapper.Success -> {
                    _state.update { it.copy(isDeletingGroup = false) }
                    // Remove deleted group from current list
                    val currentState = _state.value.groupsState
                    if (currentState is GroupUiState.Success) {
                        val updatedGroups = currentState.groups.filter { it.groupId != groupId }
                        _state.update {
                            it.copy(groupsState = GroupUiState.Success(updatedGroups))
                        }
                    }
                }
                is ResultWrapper.Error -> {
                    _state.update {
                        it.copy(
                            isDeletingGroup = false,
                            groupsState = GroupUiState.Error(
                                result.throwable.message ?: "Failed to delete group"
                            )
                        )
                    }
                }
                is ResultWrapper.Loading -> {
                    _state.update { it.copy(isDeletingGroup = true) }
                }
            }
        }
    }

    private fun getGroupById(groupId: String) {
        viewModelScope.launch {
            _state.update { it.copy(groupsState = GroupUiState.Loading) }

            when (val result = getGroupByIdUseCase(groupId)) {
                is ResultWrapper.Success -> {
                    val group = result.data
                    if (group != null) {
                        _state.update {
                            it.copy(groupsState = GroupUiState.Success(listOf(group)))
                        }
                    } else {
                        _state.update {
                            it.copy(groupsState = GroupUiState.Error("Group not found"))
                        }
                    }
                }
                is ResultWrapper.Error -> {
                    _state.update {
                        it.copy(
                            groupsState = GroupUiState.Error(
                                result.throwable.message ?: "Failed to get group"
                            )
                        )
                    }
                }
                is ResultWrapper.Loading -> {
                    _state.update { it.copy(groupsState = GroupUiState.Loading) }
                }
            }
        }
    }
}