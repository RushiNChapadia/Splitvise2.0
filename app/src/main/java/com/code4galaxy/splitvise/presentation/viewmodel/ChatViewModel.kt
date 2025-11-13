package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.model.ChatMessage
import com.code4galaxy.splitvise.domain.usecase.GetChatResponseUseCase
import com.code4galaxy.splitvise.presentation.view.intent.ChatEvent
import com.code4galaxy.splitvise.presentation.view.state.ChatState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val useCase: GetChatResponseUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state

    fun onEvent(event: ChatEvent) {
        when (event) {
            ChatEvent.LoadQuestions -> loadQuestions()
            is ChatEvent.SendQuestion -> sendMessage(event.key, event.text)
            ChatEvent.ClearError -> _state.value = _state.value.copy(error = null)
        }
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val questions = useCase.getAllQuestions()
            if (questions != null) {
                _state.value = _state.value.copy(isLoading = false, questions = questions)
            } else {
                _state.value = _state.value.copy(isLoading = false, error = "Failed to load questions")
            }
        }
    }

    private fun sendMessage(key: String, text: String) {
        viewModelScope.launch {
            val updatedMessages = _state.value.messages.toMutableList()
            updatedMessages.add(ChatMessage(id = key, message = text, isUser = true))
            _state.value = _state.value.copy(messages = updatedMessages, isLoading = true)

            val response = useCase.getResponse(key)
            if (response != null) {
                updatedMessages.add(ChatMessage(id = "bot_$key", message = response, isUser = false))
                _state.value = _state.value.copy(messages = updatedMessages, isLoading = false)
            } else {
                _state.value = _state.value.copy(isLoading = false, error = "No response found")
            }
        }
    }
}
