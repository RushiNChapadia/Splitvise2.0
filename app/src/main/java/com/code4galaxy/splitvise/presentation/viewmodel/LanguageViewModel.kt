package com.code4galaxy.splitvise.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.usecase.UserPreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val preferences: UserPreferencesManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val selectedLanguage: StateFlow<String> =
        preferences.getLanguage()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "en")

    val uiState = combine(selectedLanguage, searchQuery) { selected, query ->
        LanguageUiState(selectedLanguage = selected, searchQuery = query)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LanguageUiState())

    fun onLanguageSelected(language: String) {
        viewModelScope.launch { preferences.setLanguage(language) }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }
}

data class LanguageUiState(
    val selectedLanguage: String = "en",
    val searchQuery: String = ""
)
