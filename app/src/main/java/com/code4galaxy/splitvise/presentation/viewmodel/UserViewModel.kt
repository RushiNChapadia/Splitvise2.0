package com.code4galaxy.splitvise.presentation.viewmodel

import android.util.Log
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _userState = MutableStateFlow<ResultWrapper<UserDto>>(ResultWrapper.Loading)
    val userState: StateFlow<ResultWrapper<UserDto>> = _userState

    private val auth = FirebaseAuth.getInstance()

    private val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    init { loadUser(userId) }
    fun loadUser(userId: String){
        viewModelScope.launch {
            userRepository.observeUser(userId).collectLatest {
                _userState.value = it
                Log.d("UserViewModel", "User state: $it")
            }
        }
    }

    fun addUser(user: UserDto) {
        viewModelScope.launch {
            userRepository.addUser(user) // ignore ResultWrapper for now
        }
    }

    fun loadCurrentUser() {
        val currentUser = auth.currentUser ?: return
        viewModelScope.launch {
            val result = userRepository.getUser(currentUser.uid)
            _userState.value = result
        }
    }

    fun updateUser(name: String, phone: String, profileImage: String) {
        val currentUser = auth.currentUser ?: return
        viewModelScope.launch {
            userRepository.updateUserDetails(currentUser.uid, name, phone, profileImage)
        }
    }
}