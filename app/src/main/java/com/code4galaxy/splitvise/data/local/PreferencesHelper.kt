package com.code4galaxy.splitvise.data.local

import android.content.Context
import android.content.SharedPreferences

class PreferencesHelper(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("splitvise_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LANGUAGE = "key_language"
    }


    fun saveLanguage(language: String) {
        prefs.edit().putString(KEY_LANGUAGE, language).apply()
    }


    fun getLanguage(): String {
        return prefs.getString(KEY_LANGUAGE, "English (US)") ?: "English (US)"
    }
}
