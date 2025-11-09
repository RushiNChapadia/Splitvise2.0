package com.code4galaxy.splitvise.presentation.view.state

import com.google.firebase.auth.FirebaseUser

sealed class ActivityResult {
    object Idle : ActivityResult()
    object Loading : ActivityResult()
    data class Success(val message: String? = null) : ActivityResult()
    data class Error(val message: String) : ActivityResult()
}
