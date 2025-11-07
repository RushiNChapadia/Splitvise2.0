package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.repository.UserRepository
import com.code4galaxy.splitvise.presentation.view.intent.AuthEvent
import com.code4galaxy.splitvise.presentation.view.state.AuthResult
import com.code4galaxy.splitvise.presentation.view.state.AuthState
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository
)  : ViewModel() {


    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state

    fun onEvent(event: AuthEvent) {
        when (event) {
            is AuthEvent.Login -> loginUser(event.email, event.password)
            is AuthEvent.Register -> registerUser(event.email, event.password, event.name)
            is AuthEvent.ForgotPassword -> forgotPassword(event.email)
            is AuthEvent.SendEmailVerification -> sendEmailVerification()
            is AuthEvent.Logout -> logoutUser()
        }
    }

    private fun loginUser(email: String, password: String) {
        _state.value = AuthState(result = AuthResult.Loading)
        viewModelScope.launch {
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val currentUser = auth.currentUser
                        if (currentUser != null && currentUser.isEmailVerified) {
                            _state.value = AuthState(
                                result = AuthResult.Success(currentUser),
                                user = currentUser
                            )
                        } else {
                            _state.value =
                                AuthState(result = AuthResult.Error("Please verify your email first"))
                        }
                    } else {
                        _state.value = AuthState(
                            result = AuthResult.Error(
                                task.exception?.message ?: "Login failed"
                            )
                        )
                    }
                }
        }
    }

    private fun registerUser(email: String, password: String, name: String) {
        _state.value = AuthState(result = AuthResult.Loading)

        viewModelScope.launch {
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val newUser = auth.currentUser
                        sendEmailVerification()

                        //  Create Firestore user document
                        if (newUser != null) {
                            val userDto = com.code4galaxy.splitvise.data.datamodel.UserDto(
                                userId = newUser.uid,
                                name = name, // from signup form
                                email = newUser.email ?: "",
                                profileImage = "", // empty for now
                                isPremiumUser = false
                            )

                            // Call suspend addUser inside coroutine
                            viewModelScope.launch {
                                userRepository.addUser(userDto)
                            }
                        }

                        _state.value = AuthState(
                            result = AuthResult.Success(newUser),
                            user = newUser
                        )
                    } else {
                        _state.value = AuthState(
                            result = AuthResult.Error(
                                task.exception?.message ?: "Registration failed"
                            )
                        )
                    }
                }
        }
    }

    private fun forgotPassword(email: String) {
        _state.value = AuthState(result = AuthResult.Loading)
        viewModelScope.launch {
            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        _state.value = AuthState(result = AuthResult.Success(null))
                    } else {
                        _state.value = AuthState(
                            result = AuthResult.Error(
                                task.exception?.message ?: "Failed to send reset email"
                            )
                        )
                    }
                }
        }
    }

    private fun sendEmailVerification() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            _state.value = AuthState(result = AuthResult.Loading)
            viewModelScope.launch {
                currentUser.sendEmailVerification()
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            _state.value = AuthState(result = AuthResult.Success(currentUser))
                        } else {
                            _state.value = AuthState(
                                result = AuthResult.Error(
                                    task.exception?.message ?: "Email verification failed"
                                )
                            )
                        }
                    }
            }
        } else {
            _state.value = AuthState(result = AuthResult.Error("No user logged in"))
        }
    }

    private fun logoutUser() {
        auth.signOut()
        _state.value = AuthState(result = AuthResult.Idle, user = null)
    }
}