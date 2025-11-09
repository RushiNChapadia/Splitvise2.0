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
class ThemeViewModel @Inject constructor(
    private val prefs: UserPreferencesManager
) : ViewModel() {

    // values: "light" | "dark" | "system"  (defaults to "system" in your manager)
    val themeMode = prefs.getTheme()
        .stateIn(viewModelScope, SharingStarted.Eagerly, "system")

    fun setTheme(mode: String) { // pass "light" | "dark" | "system"
        viewModelScope.launch { prefs.setTheme(mode) }
    }
}