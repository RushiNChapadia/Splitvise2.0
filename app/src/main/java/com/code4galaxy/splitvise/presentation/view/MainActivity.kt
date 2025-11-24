package com.code4galaxy.splitvise.presentation.view

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code4galaxy.splitvise.di.dataStore
import com.code4galaxy.splitvise.domain.usecase.UserPreferencesManager
import com.code4galaxy.splitvise.presentation.SetStatusBarColor
import com.code4galaxy.splitvise.presentation.view.feature.language.LocaleUtils
import com.code4galaxy.splitvise.presentation.view.navigation.SplitBuddyNavHost
import com.code4galaxy.splitvise.presentation.view.theme.SplitViseTheme
import com.code4galaxy.splitvise.presentation.viewmodel.ThemeViewModel
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
 

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    @Inject
    lateinit var userPrefs: UserPreferencesManager


    /*  override fun attachBaseContext(newBase: Context) {
          // Temporarily apply stored locale before anything renders
          val prefFlow = runBlocking { userPrefs.getLanguage().first() }
          val localeContext = LocaleUtils.setLocale(newBase, prefFlow)
          super.attachBaseContext(localeContext)
      }*/

    override fun attachBaseContext(newBase: Context) {
        val lang = runBlocking {
            newBase.dataStore.data.first()[UserPreferencesManager.KEY_LANGUAGE] ?: "en"
        }
        val newContext = LocaleUtils.setLocale(newBase, lang)
        super.attachBaseContext(newContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeVm: ThemeViewModel = hiltViewModel()
            val mode by themeVm.themeMode.collectAsStateWithLifecycle()  // "light" | "dark" | "system"

            val dark = when (mode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            SplitViseTheme(darkTheme = dark) {

                SetStatusBarColor(
                    color = MaterialTheme.colorScheme.background
                )

                SplitBuddyNavHost(activity = this)
            }
        }
    }

    

    fun getFCM() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.getResult()
            }
        }
    }
}