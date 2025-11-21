//package com.code4galaxy.splitvise.presentation.view.feature.profile
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.ArrowBack
//import androidx.compose.material.icons.automirrored.filled.Chat
//import androidx.compose.material.icons.automirrored.filled.Logout
//import androidx.compose.material.icons.filled.ArrowForwardIos
//import androidx.compose.material.icons.filled.CurrencyExchange
//import androidx.compose.material.icons.filled.DarkMode
//import androidx.compose.material.icons.filled.Language
//import androidx.compose.material.icons.filled.Notifications
//import androidx.compose.material.icons.filled.Person
//import androidx.compose.material.icons.filled.Security
//import androidx.compose.material3.AlertDialog
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonDefaults
//import androidx.compose.material3.Card
//import androidx.compose.material3.CardDefaults
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.HorizontalDivider
//import androidx.compose.material3.Icon
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.ModalBottomSheet
//import androidx.compose.material3.OutlinedButton
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Switch
//import androidx.compose.material3.SwitchDefaults
//import androidx.compose.material3.Text
//import androidx.compose.material3.TextButton
//import androidx.compose.material3.TopAppBar
//import androidx.compose.material3.TopAppBarDefaults
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.rememberCoroutineScope
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.vector.ImageVector
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.dimensionResource
//import androidx.compose.ui.res.stringResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import com.code4galaxy.splitvise.R
//import com.code4galaxy.splitvise.data.local.PreferencesHelper
//import com.code4galaxy.splitvise.di.UserPrefsEntryPoint
//import com.code4galaxy.splitvise.domain.ResultWrapper
//import com.code4galaxy.splitvise.presentation.util.AvatarUtil
//import com.code4galaxy.splitvise.presentation.view.components.UserAvatar
//import com.code4galaxy.splitvise.presentation.view.intent.AuthEvent
//import com.code4galaxy.splitvise.presentation.view.state.AuthResult
//import com.code4galaxy.splitvise.presentation.viewmodel.AuthViewModel
//import com.code4galaxy.splitvise.presentation.viewmodel.ThemeViewModel
//import com.code4galaxy.splitvise.presentation.viewmodel.UserViewModel
//import dagger.hilt.android.EntryPointAccessors
//import kotlinx.coroutines.launch
//
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun ProfileScreen(
//    onEdit: () -> Unit,
//    onLogout: () -> Unit = {},
//    onBack: () -> Unit = {},
//    onOpenHelpSupport: () -> Unit = {},
//    onNotifications: () -> Unit = {},
//    onNavigateToLanguage: () -> Unit = {}
//) {
//    var showLogoutDialog by remember { mutableStateOf(false) }
//    var hasLoggedOut by remember { mutableStateOf(false) }
//    val authViewModel: AuthViewModel = hiltViewModel()
//    val state by authViewModel.state.collectAsStateWithLifecycle()
//    val userViewModel: UserViewModel = hiltViewModel()
//    val userState by userViewModel.userState.collectAsStateWithLifecycle()
//    val userFromAuth = state.userData
//    val userFromFlow = (userState as? ResultWrapper.Success)?.data
//    val displayUser = userFromAuth ?: userFromFlow
//    val avatarName = displayUser?.profileImage ?: ""
//    val themeVm: ThemeViewModel = hiltViewModel()
//    val mode by themeVm.themeMode.collectAsStateWithLifecycle()
//    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
//    val isChecked = when (mode) {
//        "dark" -> true
//        "light" -> false
//        else -> systemDark
//    }
//
//    val context = LocalContext.current
//    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
//    val versionName = packageInfo.versionName ?: "1.0.0"
//
//    val userPreferencesManager = remember {
//        EntryPointAccessors.fromApplication(
//            context.applicationContext,
//            UserPrefsEntryPoint::class.java
//        ).userPreferencesManager()
//    }
//    val coroutineScope = rememberCoroutineScope()
//    val currency by userPreferencesManager.getCurrency().collectAsState(initial = "USD")
//
//
//    val preferencesHelper = remember { PreferencesHelper(context) }
//    var language by remember { mutableStateOf(preferencesHelper.getLanguage()) }
//
//    LaunchedEffect(state.user?.uid) {
//        state.user?.uid?.let { uid ->
//            userViewModel.loadUser(uid)
//        }
//    }
//
//    // Handle logout state
//    LaunchedEffect(state.result, hasLoggedOut) {
//        if (hasLoggedOut && state.result is AuthResult.Idle && state.user == null) {
//            onLogout()
//        }
//    }
//
//    LaunchedEffect(Unit) {
//        language = preferencesHelper.getLanguage()
//    }
//
//    // --- Logout Dialog ---
//    if (showLogoutDialog) {
//        AlertDialog(
//            onDismissRequest = { showLogoutDialog = false },
//            containerColor = MaterialTheme.colorScheme.surface,
//            shape = RoundedCornerShape(20.dp),
//            icon = {
//                Icon(
//                    imageVector = Icons.AutoMirrored.Filled.Logout,
//                    contentDescription = null,
//                    tint = MaterialTheme.colorScheme.error,
//                    modifier = Modifier.size(32.dp)
//                )
//            },
//            title = {
//                Text(
//                    text = stringResource(R.string.logout),
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 20.sp,
//                    color = MaterialTheme.colorScheme.onSurface
//                )
//            },
//            text = {
//                Text(
//                    text = stringResource(R.string.are_you_sure_you_want_to_logout_from_your_account),
//                    fontSize = 16.sp,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant,
//                    lineHeight = 22.sp
//                )
//            },
//            confirmButton = {
//                Button(
//                    onClick = {
//                        showLogoutDialog = false
//                        hasLoggedOut = true
//                        authViewModel.onEvent(AuthEvent.Logout)
//                    },
//                    colors = ButtonDefaults.buttonColors(
//                        containerColor = MaterialTheme.colorScheme.error,
//                        contentColor = MaterialTheme.colorScheme.onError
//                    ),
//                    shape = RoundedCornerShape(12.dp),
//                    modifier = Modifier.height(48.dp)
//                ) {
//                    Text("Logout", fontWeight = FontWeight.Bold, fontSize = 16.sp)
//                }
//            },
//            dismissButton = {
//                OutlinedButton(
//                    onClick = { showLogoutDialog = false },
//                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
//                    shape = RoundedCornerShape(12.dp),
//                    modifier = Modifier.height(48.dp)
//                ) {
//                    Text("Cancel", fontWeight = FontWeight.Bold, fontSize = 16.sp)
//                }
//            }
//        )
//    }
//
//    // --- UI with Scaffold ---
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                navigationIcon = {
//                    IconButton(onBack) {
//                        Icon(
//                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
//                            contentDescription = "Back",
//                            tint = MaterialTheme.colorScheme.onPrimary
//                        )
//                    }
//                },
//                title = {
//                    Text(
//                        text = stringResource(R.string.profile_and_settings),
//                        color = MaterialTheme.colorScheme.onPrimary,
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.SemiBold
//                    )
//                },
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = MaterialTheme.colorScheme.primary
//                )
//            )
//        }
//    ) { padding ->
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .verticalScroll(rememberScrollState())
//                .background(MaterialTheme.colorScheme.background)
//                .padding(dimensionResource(R.dimen.dimen_16_dp))
//        ) {
//            // User Info
//            Column(
//                horizontalAlignment = Alignment.CenterHorizontally,
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                if (avatarName.isNotEmpty()) {
//                    val resId = AvatarUtil.getAvatarResId(avatarName, context)
//                    UserAvatar(resId, 64)
//                }
//                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))
//                Text(
//                    displayUser?.name ?: stringResource(R.string.loading),
//                    fontSize = 20.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = MaterialTheme.colorScheme.onBackground
//                )
//                Text(
//                    displayUser?.email ?: "",
//                    fontSize = 14.sp,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//                if (displayUser?.isPremiumUser == true) {
//                    Text(
//                        "⭐ Premium User",
//                        color = MaterialTheme.colorScheme.secondary,
//                        fontSize = 14.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))
//
//            // --- Account Settings ---
//            Card(
//                shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_16_dp)),
//                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Column(modifier = Modifier.padding(dimensionResource(R.dimen.dimen_16_dp))) {
//                    Text(
//                        stringResource(R.string.account_settings),
//                        color = MaterialTheme.colorScheme.onSurfaceVariant,
//                        fontSize = 12.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_8_dp)))
//
//                    SettingRow(Icons.Default.Person, "Edit Profile", onClick = onEdit)
//
//                    // Currency Row
//                    var showCurrencySheet by remember { mutableStateOf(false) }
//                    val currencies = listOf("INR", "USD", "JPY", "EUR")
//
//                    Row(
//                        verticalAlignment = Alignment.CenterVertically,
//                        horizontalArrangement = Arrangement.SpaceBetween,
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(vertical = 12.dp)
//                            .clickable { showCurrencySheet = true }
//                    ) {
//                        Row(verticalAlignment = Alignment.CenterVertically) {
//                            Icon(
//                                imageVector = Icons.Default.CurrencyExchange,
//                                contentDescription = null,
//                                tint = MaterialTheme.colorScheme.primary,
//                                modifier = Modifier.size(24.dp)
//                            )
//                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_16_dp)))
//                            Text(
//                                "Currency",
//                                color = MaterialTheme.colorScheme.onSurface,
//                                fontSize = 16.sp
//                            )
//                        }
//
//                        Row(verticalAlignment = Alignment.CenterVertically) {
//                            Text(
//                                currency,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant,
//                                fontSize = 16.sp
//                            )
//                            Icon(
//                                Icons.Default.ArrowForwardIos,
//                                contentDescription = null,
//                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
//                                modifier = Modifier.size(18.dp)
//                            )
//                        }
//                    }
//
//                    if (showCurrencySheet) {
//                        ModalBottomSheet(
//                            onDismissRequest = { showCurrencySheet = false },
//                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
//                            containerColor = MaterialTheme.colorScheme.surface
//                        ) {
//                            Column(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .padding(dimensionResource(R.dimen.dimen_16_dp)),
//                                horizontalAlignment = Alignment.CenterHorizontally
//                            ) {
//                                Text(
//                                    stringResource(R.string.select_currency),
//                                    fontSize = 18.sp,
//                                    fontWeight = FontWeight.Bold,
//                                    color = MaterialTheme.colorScheme.onSurface
//                                )
//                                Spacer(modifier = Modifier.height(8.dp))
//                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
//
//                                currencies.forEach { curr ->
//                                    Text(
//                                        text = curr,
//                                        fontSize = 16.sp,
//                                        color = if (currency == curr) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
//                                        modifier = Modifier
//                                            .fillMaxWidth()
//                                            .clickable {
//                                                coroutineScope.launch {
//                                                    userPreferencesManager.setCurrency(
//                                                        curr
//                                                    )
//                                                }
//                                                showCurrencySheet = false
//                                            }
//                                            .padding(vertical = 14.dp)
//                                    )
//                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
//                                }
//
//                                Spacer(modifier = Modifier.height(10.dp))
//                                TextButton(onClick = { showCurrencySheet = false }) {
//                                    Text(
//                                        stringResource(R.string.cancel),
//                                        color = MaterialTheme.colorScheme.onSurfaceVariant
//                                    )
//                                }
//                                Spacer(modifier = Modifier.height(10.dp))
//                            }
//                        }
//                    }
//
//                    SettingRow(Icons.Default.Security, stringResource(R.string.security))
//
//                    SettingRow(
//                        icon = Icons.AutoMirrored.Filled.Chat,
//                        text = stringResource(R.string.chat_support),
//                        onClick = { onOpenHelpSupport() }
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))
//
//            // --- Preferences ---
//            Card(
//                shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_16_dp)),
//                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Column(modifier = Modifier.padding(dimensionResource(R.dimen.dimen_16_dp))) {
//                    Text(
//                        stringResource(R.string.preferences),
//                        color = MaterialTheme.colorScheme.onSurfaceVariant,
//                        fontSize = 12.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                    Spacer(modifier = Modifier.height(8.dp))
//
//                    SettingRow(
//                        Icons.Default.Notifications,
//                        stringResource(R.string.notifications), onClick = { onNotifications() })
//
//                    SettingRow(Icons.Default.DarkMode, "Dark Mode") {
//                        Switch(
//                            checked = isChecked,
//                            onCheckedChange = { checked -> themeVm.setTheme(if (checked) "dark" else "light") },
//                            colors = SwitchDefaults.colors(
//                                checkedTrackColor = MaterialTheme.colorScheme.primary,
//                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
//                                uncheckedThumbColor = MaterialTheme.colorScheme.primary,
//                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
//                            )
//                        )
//                    }
//
//                    // Language Row
//                    Row(
//                        verticalAlignment = Alignment.CenterVertically,
//                        horizontalArrangement = Arrangement.SpaceBetween,
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(vertical = 12.dp)
//                            .clickable {
//                                onNavigateToLanguage()
//                                // refresh when returning
//                                language = preferencesHelper.getLanguage()
//                            }
//                    ) {
//                        Row(verticalAlignment = Alignment.CenterVertically) {
//                            Icon(
//                                Icons.Default.Language,
//                                contentDescription = null,
//                                tint = MaterialTheme.colorScheme.primary,
//                                modifier = Modifier.size(24.dp)
//                            )
//                            Spacer(modifier = Modifier.width(16.dp))
//                            Text(
//                                "Language",
//                                color = MaterialTheme.colorScheme.onSurface,
//                                fontSize = 16.sp
//                            )
//                        }
//
//                        Row(verticalAlignment = Alignment.CenterVertically) {
//                            Text(
//                                language,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant,
//                                fontSize = 15.sp
//                            )
//                            Icon(
//                                Icons.Default.ArrowForwardIos,
//                                contentDescription = null,
//                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
//                                modifier = Modifier.size(18.dp)
//                            )
//                        }
//                    }
//                }
//            }
//
//            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))
//
//            // --- Logout ---
//            Card(
//                shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_16_dp)),
//                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .clickable { showLogoutDialog = true }
//            ) {
//                Row(
//                    verticalAlignment = Alignment.CenterVertically,
//                    modifier = Modifier.padding(dimensionResource(R.dimen.dimen_16_dp))
//                ) {
//                    Icon(
//                        Icons.AutoMirrored.Filled.Logout,
//                        contentDescription = null,
//                        tint = MaterialTheme.colorScheme.error,
//                        modifier = Modifier.size(24.dp)
//                    )
//                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_16_dp)))
//                    Text(
//                        stringResource(R.string.logout),
//                        color = MaterialTheme.colorScheme.error,
//                        fontSize = 16.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))
//
//            Text(
//                text = "App Version v$versionName",
//                color = MaterialTheme.colorScheme.onSurfaceVariant,
//                fontSize = 14.sp,
//                modifier = Modifier.align(Alignment.CenterHorizontally)
//            )
//        }
//    }
//}
//
//@Composable
//fun SettingRow(
//    icon: ImageVector,
//    text: String,
//    onClick: (() -> Unit)? = null,
//    trailing: @Composable (() -> Unit)? = null
//) {
//    Row(
//        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.SpaceBetween,
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(vertical = 12.dp)
//            .clickable { onClick?.invoke() }
//    ) {
//        Row(verticalAlignment = Alignment.CenterVertically) {
//            Icon(
//                icon,
//                contentDescription = null,
//                tint = MaterialTheme.colorScheme.primary,
//                modifier = Modifier.size(24.dp)
//            )
//            Spacer(modifier = Modifier.width(16.dp))
//            Text(text = text, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
//        }
//        trailing?.invoke() ?: Icon(
//            Icons.Default.ArrowForwardIos,
//            contentDescription = null,
//            tint = MaterialTheme.colorScheme.onSurfaceVariant,
//            modifier = Modifier.size(18.dp)
//        )
//    }
//}







package com.code4galaxy.splitvise.presentation.view.feature.profile

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.local.PreferencesHelper
import com.code4galaxy.splitvise.di.UserPrefsEntryPoint
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
import com.code4galaxy.splitvise.presentation.util.BiometricHelper
import com.code4galaxy.splitvise.presentation.view.components.UserAvatar
import com.code4galaxy.splitvise.presentation.view.intent.AuthEvent
import com.code4galaxy.splitvise.presentation.view.state.AuthResult
import com.code4galaxy.splitvise.presentation.viewmodel.AuthViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.ThemeViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.UserViewModel
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.platform.LocalConfiguration
import com.code4galaxy.splitvise.data.local.SecurePrefs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onEdit: () -> Unit,
    onLogout: () -> Unit = {},
    onBack: () -> Unit = {},
    onOpenHelpSupport: () -> Unit = {},
    onNotifications: () -> Unit = {},
    onNavigateToLanguage: () -> Unit = {}
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var hasLoggedOut by remember { mutableStateOf(false) }
    var showSecuritySheet by remember { mutableStateOf(false) }
    val authViewModel: AuthViewModel = hiltViewModel()
    val state by authViewModel.state.collectAsStateWithLifecycle()
    val userViewModel: UserViewModel = hiltViewModel()
    val userState by userViewModel.userState.collectAsStateWithLifecycle()
    val userFromAuth = state.userData
    val userFromFlow = (userState as? ResultWrapper.Success)?.data
    val displayUser = userFromAuth ?: userFromFlow
    val avatarName = displayUser?.profileImage ?: ""
    val themeVm: ThemeViewModel = hiltViewModel()
    val mode by themeVm.themeMode.collectAsStateWithLifecycle()
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val isChecked = when (mode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }

    val context = LocalContext.current
    val securePrefs = SecurePrefs(context)
    var biometricEnabled by remember { mutableStateOf(securePrefs.isBiometricEnabled()) }
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
    val versionName = packageInfo.versionName ?: "1.0.0"

    val userPreferencesManager = remember {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            UserPrefsEntryPoint::class.java
        ).userPreferencesManager()
    }



    val coroutineScope = rememberCoroutineScope()
    val currency by userPreferencesManager.getCurrency().collectAsState(initial = "USD")


    val preferencesHelper = remember { PreferencesHelper(context) }
    var language by remember { mutableStateOf(preferencesHelper.getLanguage()) }

    LaunchedEffect(state.user?.uid) {
        state.user?.uid?.let { uid ->
            userViewModel.loadUser(uid)
        }
    }

    // Handle logout state
    LaunchedEffect(state.result, hasLoggedOut) {
        if (hasLoggedOut && state.result is AuthResult.Idle && state.user == null) {
            onLogout()
        }
    }

    LaunchedEffect(Unit) {
        language = preferencesHelper.getLanguage()
    }

    // --- Logout Dialog ---
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.logout),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.are_you_sure_you_want_to_logout_from_your_account),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        hasLoggedOut = true
                        authViewModel.onEvent(AuthEvent.Logout)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Logout", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showLogoutDialog = false },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        )
    }

    // --- UI with Scaffold ---
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.profile_and_settings),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.background)
                .padding(dimensionResource(R.dimen.dimen_16_dp))
        ) {
            // User Info
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (avatarName.isNotEmpty()) {
                    val resId = AvatarUtil.getAvatarResId(avatarName, context)
                    UserAvatar(resId, 64)
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))
                Text(
                    displayUser?.name ?: stringResource(R.string.loading),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    displayUser?.email ?: "",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (displayUser?.isPremiumUser == true) {
                    Text(
                        "⭐ Premium User",
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))

            // --- Account Settings ---
            Card(
                shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_16_dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.dimen_16_dp))) {
                    Text(
                        stringResource(R.string.account_settings),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_8_dp)))

                    SettingRow(Icons.Default.Person, "Edit Profile", onClick = onEdit)

                    // Currency Row
                    var showCurrencySheet by remember { mutableStateOf(false) }
                    val currencies = listOf("INR", "USD", "JPY", "EUR")

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .clickable { showCurrencySheet = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CurrencyExchange,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_16_dp)))
                            Text(
                                "Currency",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 16.sp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                currency,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 16.sp
                            )
                            Icon(
                                Icons.Default.ArrowForwardIos,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (showCurrencySheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showCurrencySheet = false },
                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.dimen_16_dp)),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    stringResource(R.string.select_currency),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                                currencies.forEach { curr ->
                                    Text(
                                        text = curr,
                                        fontSize = 16.sp,
                                        color = if (currency == curr) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                coroutineScope.launch {
                                                    userPreferencesManager.setCurrency(
                                                        curr
                                                    )
                                                }
                                                showCurrencySheet = false
                                            }
                                            .padding(vertical = 14.dp)
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                TextButton(onClick = { showCurrencySheet = false }) {
                                    Text(
                                        stringResource(R.string.cancel),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }


                    if (showSecuritySheet) {
                        val screenHeight = LocalConfiguration.current.screenHeightDp.dp
                        ModalBottomSheet(
                            onDismissRequest = { showSecuritySheet = false },
                            dragHandle = null,
                            containerColor = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = screenHeight * 0.82f)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                // Fingerprint Icon
                                Box(
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_fingerprint),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(60.dp)
                                    )
                                }

                                Spacer(Modifier.height(24.dp))

                                Text(
                                    "Secure Your Account with a Touch",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    "Fingerprint login provides a faster and more secure way to access your SplitBuddy account.",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(Modifier.height(32.dp))

                                // Enable now
                                Button(
                                    onClick ={  securePrefs.setBiometricEnabled(true)
                                        biometricEnabled = true
                                        Toast.makeText(context, "Biometric login enabled!", Toast.LENGTH_SHORT).show()
                                        showSecuritySheet = false},
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Enable Now", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                }

                                Spacer(Modifier.height(16.dp))


                                TextButton(onClick = { showSecuritySheet = false }) {
                                    Text(
                                        "Maybe Later",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Spacer(Modifier.height(20.dp))
                            }
                        }
                    }



//                    SettingRow(Icons.Default.Security, stringResource(R.string.security),  onClick = { showSecuritySheet = true })

                    SettingRow(
                        icon = Icons.Default.Security,
                        text = if (biometricEnabled) "Disable Biometric Login" else "Enable Biometric Login",
                        onClick = {
                            if (biometricEnabled) {
                                // Disable biometric immediately
                                securePrefs.setBiometricEnabled(false)
                                biometricEnabled = false
                                Toast.makeText(context, "Biometric login disabled", Toast.LENGTH_SHORT).show()
                            } else {
                                // Open bottom sheet to enable biometric
                                showSecuritySheet = true
                            }
                        }
                    )


                    SettingRow(
                        icon = Icons.AutoMirrored.Filled.Chat,
                        text = stringResource(R.string.chat_support),
                        onClick = { onOpenHelpSupport() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))

            // --- Preferences ---
            Card(
                shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_16_dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.dimen_16_dp))) {
                    Text(
                        stringResource(R.string.preferences),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    SettingRow(
                        Icons.Default.Notifications,
                        stringResource(R.string.notifications), onClick = { onNotifications() })

                    SettingRow(Icons.Default.DarkMode, "Dark Mode") {
                        Switch(
                            checked = isChecked,
                            onCheckedChange = { checked -> themeVm.setTheme(if (checked) "dark" else "light") },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                uncheckedThumbColor = MaterialTheme.colorScheme.primary,
                                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }

                    // Language Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .clickable {
                                onNavigateToLanguage()
                                // refresh when returning
                                language = preferencesHelper.getLanguage()
                            }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Language,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                "Language",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 16.sp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                language,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 15.sp
                            )
                            Icon(
                                Icons.Default.ArrowForwardIos,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))

            // --- Logout ---
            Card(
                shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_16_dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLogoutDialog = true }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(dimensionResource(R.dimen.dimen_16_dp))
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_16_dp)))
                    Text(
                        stringResource(R.string.logout),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))

            Text(
                text = "App Version v$versionName",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun SettingRow(
    icon: ImageVector,
    text: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .clickable { onClick?.invoke() }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = text, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
        }
        trailing?.invoke() ?: Icon(
            Icons.Default.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}
