package com.code4galaxy.splitvise.presentation.view.intent

sealed class ChatEvent {
    object LoadQuestions : ChatEvent()
    data class SendQuestion(val key: String, val text: String) : ChatEvent()
    object ClearError : ChatEvent()
}
