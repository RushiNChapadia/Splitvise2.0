package com.code4galaxy.splitvise.domain.usecase

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    companion object {
        val KEY_USER_ID = stringPreferencesKey("user_id")
        val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val KEY_THEME = stringPreferencesKey("theme_mode") // light / dark / system
        val KEY_LANGUAGE = stringPreferencesKey("language") // e.g. en, hi, fr
        val KEY_CURRENCY = stringPreferencesKey("currency") // e.g. USD, INR
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("is_onboarding_completed")
        val KEY_BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    }

    suspend fun saveUserSession(userId: String) {
        dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = userId
            prefs[KEY_IS_LOGGED_IN] = true
        }
    }

    suspend fun clearUserSession() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    fun isLoggedIn(): Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[KEY_IS_LOGGED_IN] ?: false }

    fun getUserId(): Flow<String?> =
        dataStore.data.map { prefs -> prefs[KEY_USER_ID] }

    suspend fun setTheme(theme: String) {
        dataStore.edit { prefs -> prefs[KEY_THEME] = theme }
    }

    fun getTheme(): Flow<String> =
        dataStore.data.map { prefs -> prefs[KEY_THEME] ?: "system" }

    suspend fun setLanguage(language: String) {
        dataStore.edit { prefs -> prefs[KEY_LANGUAGE] = language }
    }

    fun getLanguage(): Flow<String> =
        dataStore.data.map { prefs -> prefs[KEY_LANGUAGE] ?: "en" }

    suspend fun setCurrency(currency: String) {
        dataStore.edit { prefs -> prefs[KEY_CURRENCY] = currency }
    }

    fun getCurrency(): Flow<String> =
        dataStore.data.map { prefs -> prefs[KEY_CURRENCY] ?: "USD" }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    fun isOnboardingCompleted(): Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[KEY_ONBOARDING_COMPLETED] ?: false }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_BIOMETRIC_ENABLED] = enabled
        }
    }

    //TODO: need to connect the UI with logic
    fun isBiometricEnabled(): Flow<Boolean> =
        dataStore.data.map { prefs ->
            prefs[KEY_BIOMETRIC_ENABLED] ?: false
        }
}
