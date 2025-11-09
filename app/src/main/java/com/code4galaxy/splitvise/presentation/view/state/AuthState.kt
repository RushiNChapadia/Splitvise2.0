package com.code4galaxy.splitvise.presentation.view.state

import com.code4galaxy.splitvise.data.datamodel.UserDto
import com.google.firebase.auth.FirebaseUser

data class AuthState(
    val result: AuthResult = AuthResult.Idle,
    val user: FirebaseUser? = null,
    val userData: UserDto? = null
)