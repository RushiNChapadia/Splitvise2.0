package com.code4galaxy.splitvise.presentation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.Friend
import com.code4galaxy.splitvise.presentation.view.feature.friend.*
import com.code4galaxy.splitvise.presentation.view.intent.AddFriendEvent
import com.code4galaxy.splitvise.presentation.view.state.AddFriendResult
import com.code4galaxy.splitvise.presentation.view.state.AddFriendState
import com.code4galaxy.splitvise.presentation.view.theme.GreenOwed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AddFriendViewModel : ViewModel() {

    private val _state = MutableStateFlow(AddFriendState())
    val state: StateFlow<AddFriendState> = _state

    fun onEvent(event: AddFriendEvent) {
        when (event) {
            is AddFriendEvent.AddFriend -> addFriend(event.name, event.email, event.phone)
            is AddFriendEvent.ImportFromContacts -> importFromContacts()
//            is AddFriendEvent.ClearMessage -> clearMessage()
        }
    }

    private fun addFriend(name: String, email: String, phone: String?) {
        _state.value = AddFriendState(result = AddFriendResult.Loading)
        viewModelScope.launch {
            try {
               val newFriend = Friend(
                   imageUrl = name,
                   name = name,
                   statusText = "",
                   amount = "",
                   statusColor = GreenOwed
               )

//                val userRef = firestore.collection("friends").document(userId)
//                userRef.set(newFriend)
//                    .addOnSuccessListener {
                        _state.value = AddFriendState(
                            result = AddFriendResult.Success,
                            friend = newFriend)
//                    }
//                    .addOnFailureListener {
//                        _state.value = AddFriendState(
//                            result = AddFriendResult.Error("Failed to add friend")
//                        )
//                    }



            } catch (e: Exception) {
                _state.value = AddFriendState(
                    result = AddFriendResult.Error(e.message ?: "Failed to add friend")
                )
            }
        }
    }

    private fun importFromContacts() {
        viewModelScope.launch {
            _state.value = AddFriendState(result = AddFriendResult.Loading)
            try {
                // Simulate import success
                _state.value = AddFriendState(
                    result = AddFriendResult.Success,
                )
            } catch (e: Exception) {
                _state.value = AddFriendState(
                    result = AddFriendResult.Error(e.message ?: "Failed to import contacts")
                )
            }
        }
    }

}
