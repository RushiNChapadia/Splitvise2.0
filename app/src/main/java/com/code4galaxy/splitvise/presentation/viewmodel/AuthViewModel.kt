package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.domain.repository.UserRepository
import com.code4galaxy.splitvise.domain.usecase.UserPreferencesManager
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
import com.code4galaxy.splitvise.presentation.view.intent.AuthEvent
import com.code4galaxy.splitvise.presentation.view.state.AuthResult
import com.code4galaxy.splitvise.presentation.view.state.AuthResult.*
import com.code4galaxy.splitvise.presentation.view.state.AuthState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository,
    private val userPrefs: UserPreferencesManager
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state

    fun onEvent(event: AuthEvent) {
        when (event) {
            is AuthEvent.Login -> loginUser(event.email, event.password)
            is AuthEvent.Register -> registerUser(event.email, event.password, event.name)
            is AuthEvent.ForgotPassword -> forgotPassword(event.email)
            is AuthEvent.SendEmailVerification -> sendEmailVerification()
            is AuthEvent.Logout -> logoutUser()
            is AuthEvent.SignInWithGoogle -> signInWithGoogle(event.idToken)
        }
    }

    private fun signInWithGoogle(idToken: String) {
        _state.value = AuthState(result = AuthResult.Loading)
        viewModelScope.launch {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        _state.value = AuthState(
                            result = AuthResult.Success(user),
                            user = user
                        )

                        // Save session to DataStore
                        viewModelScope.launch {
                            user?.uid?.let { userPrefs.saveUserSession(it) }
                        }

                        // ✅ Add this block to register the user in Firestore if missing
                        viewModelScope.launch {
                            user?.let { firebaseUser ->
                                val userRepo = userRepository  // Make sure you injected UserRepository into this ViewModel
                                val result = userRepo.getUser(firebaseUser.uid)
                                if (result is ResultWrapper.Error) {
                                    val newUser = UserDto(
                                        userId = firebaseUser.uid,
                                        name = firebaseUser.displayName ?: "Unknown",
                                        email = firebaseUser.email ?: "",
                                        phone = firebaseUser.phoneNumber ?: "",
                                        isPremiumUser = false,
                                        profileImage = AvatarUtil.generateRandomAvatar(),
                                    )
                                    userRepo.addUser(newUser)
                                }
                            }
                        }
                    } else {
                        _state.value = AuthState(
                            result = AuthResult.Error(
                                task.exception?.message ?: "Google sign-in failed"
                            )
                        )
                    }
                }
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
                            // Fetch Firestore user profile
                            viewModelScope.launch {
                                when (val result = userRepository.getUser(currentUser.uid)) {
                                    is ResultWrapper.Success -> {
                                        _state.value = AuthState(
                                            result = Success(currentUser),
                                            user = currentUser,
                                            userData = result.data,
                                            // store Firestore data
                                        )
                                    }
                                    is ResultWrapper.Error -> {
                                        _state.value = AuthState(
                                            result = Error("Failed to load user data: ${result.throwable.message}"),
                                            user = currentUser
                                        )
                                    }

                                    ResultWrapper.Loading -> TODO()
                                }
                            }

                            viewModelScope.launch {
                                userPrefs.saveUserSession(currentUser.uid)
                            }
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
                            val userDto = UserDto(
                                userId = newUser.uid,
                                name = name,
                                email = newUser.email ?: "",
                                profileImage = AvatarUtil.generateRandomAvatar(),
                                isPremiumUser = false
                            )

                            // Call suspend addUser inside coroutine
                            viewModelScope.launch {
                                userRepository.addUser(userDto)
                            }
                        }
                        _state.value =
                            AuthState(result = AuthResult.Success(newUser), user = newUser)
                        viewModelScope.launch {
                            newUser?.uid?.let { userPrefs.saveUserSession(it) }
                        }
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
        viewModelScope.launch {
            userPrefs.clearUserSession()
        }
        _state.value = AuthState(result = AuthResult.Idle, user = null)
    }
}