package com.code4galaxy.splitvise.presentation.util

internal fun getLanguageName(code: String): String {
    return when (code) {
        "en" -> "English"
        "hi" -> "Hindi"
        "es" -> "Spanish"
        "fr" -> "French"
        "it" -> "Italian"
        "pt" -> "Portuguese"
        else -> "Unknown"
    }
}
