package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.usecase.friend.AddFriendUseCase
import com.code4galaxy.splitvise.domain.usecase.friend.GetFriendsUseCase
import com.code4galaxy.splitvise.presentation.view.intent.AddFriendIntent
import com.code4galaxy.splitvise.presentation.view.state.AddFriendState
import com.code4galaxy.splitvise.presentation.view.state.FriendUiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FriendViewModel @Inject constructor(
    private val addFriendUseCase: AddFriendUseCase,
    private val getFriendsUseCase: GetFriendsUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(AddFriendState())
    val state: StateFlow<AddFriendState> = _state

    private val _events = Channel<FriendUiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val intents = Channel<AddFriendIntent>(Channel.UNLIMITED)

    init {
        processIntents()
    }

    private fun processIntents() {
        viewModelScope.launch {
            for (intent in intents) {
                when (intent) {
                    is AddFriendIntent.AddFriend -> {
                        handleAddFriend(intent.friend)
                    }
                    is AddFriendIntent.LoadFriends -> {
                        handleLoadFriends(intent.userId)
                    }
                }
            }
        }
    }

    private fun handleAddFriend(friend: Friend) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val res = addFriendUseCase(friend)) {
                is ResultWrapper.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _events.send(FriendUiEvent.FriendAdded)
                    _events.send(FriendUiEvent.ShowMessage("Friend added"))
                }

                is ResultWrapper.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = res.throwable.message ?: "Error adding"
                        )
                    }
                    _events.send(FriendUiEvent.ShowMessage(res.throwable.message ?: "Error"))
                }

                else -> {
                    _state.update { it.copy(isLoading = false) }
                }
            }
        }
    }

//    private fun handleLoadFriends(userId: String) {
//        viewModelScope.launch {
//            _state.update { it.copy(isLoading = true, error = null) }
//            when (val res = getFriendsUseCase(userId)) {
//                is ResultWrapper.Success -> {
//                    _state.update {
//                        it.copy(
//                            isLoading = false,
//                            friends = res.data
//                        )
//                    }
//                    _events.send(FriendUiEvent.FriendsLoaded)
//                }
//
//                is ResultWrapper.Error -> {
//                    _state.update {
//                        it.copy(
//                            isLoading = false,
//                            error = res.throwable.message ?: "Error loading friends"
//                        )
//                    }
//                    _events.send(FriendUiEvent.ShowMessage(res.throwable.message ?: "Error"))
//                }
//
//                else -> {
//                    _state.update { it.copy(isLoading = false) }
//                }
//            }
//        }
//    }

    private fun handleLoadFriends(userId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            when (val res = getFriendsUseCase(userId)) {
                is ResultWrapper.Success -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            friends = res.data
                        )
                    }
                    _events.send(FriendUiEvent.FriendsLoaded)
                }

                is ResultWrapper.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = res.throwable.message ?: "Error loading friends"
                        )
                    }
                    _events.send(FriendUiEvent.ShowMessage(res.throwable.message ?: "Error"))
                }

                is ResultWrapper.Loading -> {
                    _state.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun settleFriend(friend: Friend) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val settledFriend = friend.copy(
                statusText = "Settled up",
                amount = 0.0
            )


            when (val result = addFriendUseCase(settledFriend)) {
                is ResultWrapper.Success -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            friends = it.friends.map { f ->
                                if (f.id == friend.id)
                                    f.copy(amount = 0.0, statusText = "Settled up")
                                else f
                            }
                        )
                    }
                    _events.send(FriendUiEvent.ShowMessage("Friend settled successfully"))
                }

                is ResultWrapper.Error -> {
                    _state.update { it.copy(isLoading = false, error = result.throwable.message) }
                    _events.send(FriendUiEvent.ShowMessage("Error: ${result.throwable.message}"))
                }

                else -> _state.update { it.copy(isLoading = false) }
            }
        }
    }



}
