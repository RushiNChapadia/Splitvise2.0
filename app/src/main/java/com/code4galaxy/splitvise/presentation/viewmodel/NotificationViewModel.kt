package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.repository.SaveUserTokenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val saveUserTokenUseCase: SaveUserTokenUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationState())
    val state: StateFlow<NotificationState> = _state

    fun onEvent(intent: NotificationIntent) {
        when (intent) {
            is NotificationIntent.SaveToken -> saveToken(intent.userId, intent.token)
        }
    }

    private fun saveToken(userId: String, token: String) {
        viewModelScope.launch {
            try {
                saveUserTokenUseCase(userId, token)
                _state.value = _state.value.copy(isTokenSaved = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
}
