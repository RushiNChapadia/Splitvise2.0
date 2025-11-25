package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.model.GroupChatMessage
import com.code4galaxy.splitvise.domain.repository.GroupChatRepository
import com.code4galaxy.splitvise.domain.usecase.chat.SendGroupMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupChatViewModel @Inject constructor(
    private val sendMessageUseCase: SendGroupMessageUseCase,
    private val chatRepository: GroupChatRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<GroupChatMessage>>(emptyList())
    val messages: StateFlow<List<GroupChatMessage>> = _messages

    private val _messageText = MutableStateFlow("")
    val messageText: StateFlow<String> = _messageText

    fun onMessageTextChanged(text: String) {
        _messageText.value = text
    }

    fun listenToGroupMessages(groupId: String) {
        viewModelScope.launch {
            chatRepository.listenToMessages(groupId).collect { list ->
                _messages.value = list
            }
        }
    }

    fun sendGroupMessage(groupId: String, senderId: String) {
        val text = _messageText.value.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            sendMessageUseCase(groupId, senderId, text)
            _messageText.value = ""
        }
    }
}
