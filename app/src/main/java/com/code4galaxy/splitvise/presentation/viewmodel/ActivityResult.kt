package com.code4galaxy.splitvise.presentation.viewmodel

import com.code4galaxy.splitvise.presentation.view.state.AuthResult
import com.google.firebase.auth.FirebaseUser

sealed class ActivityResult {
    object Idle:  ActivityResult()
    object Loading : ActivityResult()
    data class Success(val user: FirebaseUser?) : ActivityResult()
    data class Error(val message: String) : ActivityResult()
}