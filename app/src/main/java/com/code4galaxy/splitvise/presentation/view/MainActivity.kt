package com.code4galaxy.splitvise.presentation.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.code4galaxy.splitvise.presentation.view.feature.expense.SettleUpScreen
import com.code4galaxy.splitvise.presentation.view.navigation.SplitBuddyNavHost
import com.code4galaxy.splitvise.presentation.view.theme.SplitViseTheme
import dagger.hilt.EntryPoint
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SplitViseTheme {

                SplitBuddyNavHost()
            }
        }
    }
}