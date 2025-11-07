package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.UserRepository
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

    fun loadUser(userId: String){
        viewModelScope.launch {
            userRepository.observeUser(userId).collectLatest {
                _userState.value = it
            }
        }
    }

    fun addUser(user: UserDto) {
        viewModelScope.launch {
            userRepository.addUser(user) // ignore ResultWrapper for now
        }
    }
}