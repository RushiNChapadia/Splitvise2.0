package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.UserRepository
import com.code4galaxy.splitvise.domain.usecase.friend.AddFriendUseCase
import com.code4galaxy.splitvise.domain.usecase.friend.DeleteFriendUseCase
import com.code4galaxy.splitvise.domain.usecase.friend.GetFriendsUseCase
import com.code4galaxy.splitvise.presentation.view.feature.friend.EmailSuggestion
import com.code4galaxy.splitvise.presentation.view.intent.AddFriendIntent
import com.code4galaxy.splitvise.presentation.view.state.AddFriendState
import com.code4galaxy.splitvise.presentation.view.state.FriendUiEvent
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class FriendViewModel @Inject constructor(
    private val addFriendUseCase: AddFriendUseCase,
    private val deleteFriendUseCase: DeleteFriendUseCase,
    private val getFriendsUseCase: GetFriendsUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _avatarMap = mutableStateMapOf<String, String>()
    val avatarMap: Map<String, String> get() = _avatarMap

    private val firestore = FirebaseFirestore.getInstance()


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
                    is AddFriendIntent.SearchEmail -> handleSearchEmail(intent.query)
                }
            }
        }
    }

    fun deleteFriend(currentUserId: String, friendId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            when (val res = deleteFriendUseCase(currentUserId, friendId)) {
                is ResultWrapper.Success -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            friends = it.friends
                                .filter { f -> f.userRef != friendId }
                               )
                    }
                    _events.send(FriendUiEvent.ShowMessage("Friend deleted"))
                }

                is ResultWrapper.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = res.throwable.message
                        )
                    }
                    _events.send(FriendUiEvent.ShowMessage(res.throwable.message ?: "Error deleting"))
                }

                else -> {
                    _state.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    private fun handleSearchEmail(query: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _state.update { it.copy(emailSuggestions = emptyList()) }
                return@launch
            }

            try {
                when (val res = userRepository.searchUsersByEmail(query, limit = 5)) {
                    is ResultWrapper.Success -> {
                        val suggestions = res.data.map { user ->
                            EmailSuggestion(name = user.name, email = user.email)
                        }
                        _state.update { it.copy(emailSuggestions = suggestions) }
                    }

                    is ResultWrapper.Error -> {
                        _state.update { it.copy(emailSuggestions = emptyList()) }
                    }

                    else -> Unit
                }
            } catch (e: Exception) {
                _state.update { it.copy(emailSuggestions = emptyList()) }
            }
        }
    }

    fun clearSuggestions() {
        _state.update { it.copy(emailSuggestions = emptyList()) }
    }

    fun onNameChange(newName: String) {
        _state.update { it.copy(name = newName) }
    }

    fun onEmailChange(newEmail: String) {
        _state.update { it.copy(email = newEmail) }
        viewModelScope.launch {
            intents.send(AddFriendIntent.SearchEmail(newEmail))
        }
    }

    fun setEmailWithoutSearch(newEmail: String) {
        _state.update { it.copy(email = newEmail) }
    }

    fun onPhoneChange(newPhone: String) {
        _state.update { it.copy(phone = newPhone) }
    }

    fun clearForm() {
        _state.update { it.copy(name = "", email = "", phone = "") }
    }

    private fun handleAddFriend(friend: Friend) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            when (val res = addFriendUseCase(friend)) {
                is ResultWrapper.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _events.send(FriendUiEvent.FriendAdded)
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

    private fun handleLoadFriends(userId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            when (val res = getFriendsUseCase(userId)) {
                is ResultWrapper.Success -> {

                    val friends = res.data

                    _state.update {
                        it.copy(
                            isLoading = false,
                            friends = friends
                        )
                    }
                    loadAvatarFromUsers(friends)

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

    private fun loadAvatarFromUsers(friends: List<Friend>) {
        viewModelScope.launch {
            friends.forEach { friend ->

                var avatarName: String? = null

                // 1Try from users collection via friend.userRef (friend's UID)
                if (friend.userRef.isNotBlank()) {
                    try {
                        val userDoc = firestore
                            .collection("users")
                            .document(friend.userRef)
                            .get()
                            .await()

                        if (userDoc.exists()) {
                            avatarName = userDoc.getString("profileImage")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                }

                // Fallback: use profileImage that may be stored on the friend doc itself
                if (avatarName.isNullOrBlank() && friend.imageUrl.isNotBlank()) {
                    avatarName = friend.imageUrl
                }

                //  Only store if not blank if user dto has no profileImage, keep it empty
                if (!avatarName.isNullOrBlank()) {
                    _avatarMap[friend.id] = avatarName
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
