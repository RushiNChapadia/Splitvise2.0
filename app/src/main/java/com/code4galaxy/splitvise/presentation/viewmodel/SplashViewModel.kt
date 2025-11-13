package com.code4galaxy.splitvise.presentation.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.usecase.UserPreferencesManager
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userPrefs: UserPreferencesManager
) : ViewModel() {

    private val _isUserLoggedIn = MutableStateFlow<Boolean?>(null)
    val isUserLoggedIn: StateFlow<Boolean?> = _isUserLoggedIn
    private val _isOnboardingCompleted = MutableStateFlow<Boolean?>(null)
    val isOnboardingCompleted: StateFlow<Boolean?> = _isOnboardingCompleted


    init {
        checkUserSession()
        checkOnboarding()
    }

    private fun checkUserSession() {
        viewModelScope.launch {
            val firebaseUser = auth.currentUser
            val datastoreLoggedIn = userPrefs.isLoggedIn().first()

            _isUserLoggedIn.value = firebaseUser != null && datastoreLoggedIn
        }
    }

    private fun checkOnboarding() {
        viewModelScope.launch {
            _isOnboardingCompleted.value = userPrefs.isOnboardingCompleted().first()
        }
    }
}
