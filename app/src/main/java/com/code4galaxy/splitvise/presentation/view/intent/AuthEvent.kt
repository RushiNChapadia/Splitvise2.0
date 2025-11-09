package com.code4galaxy.splitvise.presentation.view.intent

sealed class AuthEvent {
    data class Login(val email: String, val password: String) : AuthEvent()
    data class Register(val email: String, val password: String, val name: String) : AuthEvent()
    data class ForgotPassword(val email: String) : AuthEvent()
    data class SignInWithGoogle(val idToken: String) : AuthEvent()
    object SendEmailVerification : AuthEvent()
    object Logout : AuthEvent()
}