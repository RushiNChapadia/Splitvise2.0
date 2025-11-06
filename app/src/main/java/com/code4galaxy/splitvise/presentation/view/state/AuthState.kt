package com.code4galaxy.splitvise.presentation.view.state

import com.google.firebase.auth.FirebaseUser

data class AuthState(
    val result: AuthResult = AuthResult.Idle,
    val user: FirebaseUser? = null
)