package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.usecase.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: UserPreferencesManager
) : ViewModel() {

    val theme = prefs.getTheme().stateIn(viewModelScope, SharingStarted.Lazily, "system")
    val language = prefs.getLanguage().stateIn(viewModelScope, SharingStarted.Lazily, "en")
    val currency = prefs.getCurrency().stateIn(viewModelScope, SharingStarted.Lazily, "USD")

    fun updateTheme(mode: String) = viewModelScope.launch {
        prefs.setTheme(mode)
    }

    fun updateLanguage(lang: String) = viewModelScope.launch {
        prefs.setLanguage(lang)
    }

    fun updateCurrency(curr: String) = viewModelScope.launch {
        prefs.setCurrency(curr)
    }

    fun logout() = viewModelScope.launch {
        prefs.clearUserSession()
    }
}
