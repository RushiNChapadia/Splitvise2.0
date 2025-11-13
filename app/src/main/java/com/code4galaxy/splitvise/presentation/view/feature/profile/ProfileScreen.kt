//package com.code4galaxy.splitvise.presentation.view.feature.profile
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.ArrowBack
//import androidx.compose.material.icons.automirrored.filled.Chat
//import androidx.compose.material.icons.automirrored.filled.Logout
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.vector.ImageVector
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.stringResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import com.code4galaxy.splitvise.di.UserPrefsEntryPoint
//import com.code4galaxy.splitvise.domain.ResultWrapper
//import com.code4galaxy.splitvise.presentation.view.intent.AuthEvent
//import com.code4galaxy.splitvise.presentation.view.state.AuthResult
//import com.code4galaxy.splitvise.presentation.viewmodel.AuthViewModel
//import com.code4galaxy.splitvise.presentation.viewmodel.ThemeViewModel
//import com.code4galaxy.splitvise.presentation.viewmodel.UserViewModel
//import dagger.hilt.android.EntryPointAccessors
//import kotlinx.coroutines.launch
//import com.code4galaxy.splitvise.R
//import com.code4galaxy.splitvise.data.local.PreferencesHelper
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun ProfileScreen(
//    onEdit: () -> Unit,
//    onLogout: () -> Unit = {},
//    onBack: () -> Unit = {},
//    onOpenHelpSupport: () -> Unit = {},
//    onNotifications: () -> Unit ={},
//    onNavigateToLanguage: () -> Unit = {}
//)
//{
//    var darkModeEnabled by remember { mutableStateOf(false) }
//    var showLogoutDialog by remember { mutableStateOf(false) }
//    var hasLoggedOut by remember { mutableStateOf(false) }
//    val authViewModel: AuthViewModel = hiltViewModel()
//    val state by authViewModel.state.collectAsStateWithLifecycle()
//
//    val userViewModel: UserViewModel = hiltViewModel()
//    val userState by userViewModel.userState.collectAsStateWithLifecycle()
//    val userData = state.userData
//
//
//    LaunchedEffect(state.user?.uid) {
//        state.user?.uid?.let { uid ->
//            userViewModel.loadUser(uid)
//        }
//    }
//    val userFromAuth = state.userData
//    val userFromFlow = (userState as? ResultWrapper.Success)?.data
//    val displayUser = userFromAuth ?: userFromFlow
//
//    // Handle logout state - only trigger when we explicitly logged out
//    LaunchedEffect(state.result, hasLoggedOut) {
//        if (hasLoggedOut && state.result is AuthResult.Idle && state.user == null) {
//            onLogout()
//        }
//    }
//
//    val themeVm: ThemeViewModel = hiltViewModel()
//    val mode by themeVm.themeMode.collectAsStateWithLifecycle()   // "light"|"dark"|"system"
//    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
//
//    // how the switch should appear
//    val isChecked = when (mode) {
//        "dark" -> true
//        "light" -> false
//        else -> systemDark // reflect device theme for "system"
//    }
//
//    val context = LocalContext.current
//    val userPreferencesManager = remember {
//        EntryPointAccessors.fromApplication(
//            context.applicationContext,
//            UserPrefsEntryPoint::class.java
//        ).userPreferencesManager()
//    }
//    val coroutineScope = rememberCoroutineScope()
//    val currency by userPreferencesManager.getCurrency().collectAsState(initial = "USD")
//
//    // Logout Confirmation Dialog
//    if (showLogoutDialog) {
//        AlertDialog(
//            onDismissRequest = { showLogoutDialog = false },
//            containerColor = Color.White,
//            shape = RoundedCornerShape(20.dp),
//            icon = {
//                Icon(
//                    imageVector = Icons.AutoMirrored.Filled.Logout,
//                    contentDescription = null,
//                    tint = Color(0xFFE53935),
//                    modifier = Modifier.size(32.dp)
//                )
//            },
//            title = {
//                Text(
//                    text = "Logout",
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 20.sp,
//                    color = Color.Black
//                )
//            },
//            text = {
//                Text(
//                    text = "Are you sure you want to logout from your account?",
//                    fontSize = 16.sp,
//                    color = Color.Gray,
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
//                        containerColor = Color(0xFFE53935),
//                        contentColor = Color.White
//                    ),
//                    shape = RoundedCornerShape(12.dp),
//                    modifier = Modifier.height(48.dp)
//                ) {
//                    Text(
//                        text = "Logout",
//                        fontWeight = FontWeight.Bold,
//                        fontSize = 16.sp
//                    )
//                }
//            },
//            dismissButton = {
//                OutlinedButton(
//                    onClick = { showLogoutDialog = false },
//                    colors = ButtonDefaults.outlinedButtonColors(
//                        contentColor = Color(0xFF4CAF50)
//                    ),
//                    shape = RoundedCornerShape(12.dp),
//                    modifier = Modifier.height(48.dp)
//                ) {
//                    Text(
//                        text = "Cancel",
//                        fontWeight = FontWeight.Bold,
//                        fontSize = 16.sp
//                    )
//                }
//            }
//        )
//    }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .verticalScroll(rememberScrollState())
//            .background(Color(0xFFF6F7F8))
//            .padding(20.dp)
//    ) {
//        // Header
//        Row(
//            verticalAlignment = Alignment.CenterVertically,
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            IconButton(onClick = onBack) {
//                Icon(
//                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
//                    contentDescription = "Back",
//                    tint = Color.Black
//                )
//            }
//            Spacer(modifier = Modifier.weight(1f))
//            Text(
//                text = stringResource(R.string.profile_and_settings),
//                color = Color.Black,
//                fontSize = 18.sp,
//                fontWeight = FontWeight.Bold
//            )
//            Spacer(modifier = Modifier.weight(1f))
//        }
//
//        Spacer(modifier = Modifier.height(40.dp))
//
//        // UserDto info
//        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
//            Text(text = displayUser?.name ?: "Loading...", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
//            Text(text = displayUser?.email ?: "", fontSize = 14.sp, color = Color.Gray)
//            if (displayUser?.isPremiumUser == true) {
//                Text("⭐ Premium User", color = Color(0xFFFFD700), fontSize = 14.sp, fontWeight = FontWeight.Bold)
//            }
//        }
//
//        Spacer(modifier = Modifier.height(40.dp))
//
//        // Account settings
//        Card(
//            shape = RoundedCornerShape(16.dp),
//            colors = CardDefaults.cardColors(containerColor = Color.White),
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Column(modifier = Modifier.padding(16.dp)) {
//                Text(
//                    text = "ACCOUNT SETTINGS",
//                    color = Color.Gray,
//                    fontSize = 12.sp,
//                    fontWeight = FontWeight.Bold
//                )
//                Spacer(modifier = Modifier.height(8.dp))
//
//                SettingRow(Icons.Default.Person, "Edit Profile", onClick = onEdit)
//
//
//                // Currency Selector
//                // Currency Selector - using Bottom Sheet
//                var showCurrencySheet by remember { mutableStateOf(false) }
//                val currencies = listOf("INR", "USD", "JPY", "EUR")
//
//                Row(
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.SpaceBetween,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(vertical = 12.dp)
//                        .clickable { showCurrencySheet = true }
//                ) {
//                    Row(verticalAlignment = Alignment.CenterVertically) {
//                        Icon(
//                            imageVector = Icons.Default.CurrencyExchange,
//                            contentDescription = null,
//                            tint = Color(0xFF4CAF50),
//                            modifier = Modifier.size(24.dp)
//                        )
//                        Spacer(modifier = Modifier.width(16.dp))
//                        Text(text = "Currency", color = Color.Black, fontSize = 16.sp)
//                    }
//
//                    Row(verticalAlignment = Alignment.CenterVertically) {
//                        Text(currency, color = Color.Gray, fontSize = 16.sp)
//                        Icon(
//                            imageVector = Icons.Default.ArrowForwardIos,
//                            contentDescription = null,
//                            tint = Color.Gray,
//                            modifier = Modifier.size(18.dp)
//                        )
//                    }
//                }
//
//                // Bottom Sheet Content
//                if (showCurrencySheet) {
//                    ModalBottomSheet(
//                        onDismissRequest = { showCurrencySheet = false },
//                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
//                        containerColor = Color.White
//                    ) {
//                        Column(
//                            modifier = Modifier
//                                .fillMaxWidth()
//                                .padding(16.dp),
//                            horizontalAlignment = Alignment.CenterHorizontally
//                        ) {
//                            Text(
//                                text = "Select Currency",
//                                fontSize = 18.sp,
//                                fontWeight = FontWeight.Bold,
//                                color = Color.Black
//                            )
//                            Spacer(modifier = Modifier.height(8.dp))
//                            Divider()
//
//                            currencies.forEach { curr ->
//                                Text(
//                                    text = curr,
//                                    fontSize = 16.sp,
//                                    color = if (currency == curr) Color(0xFF4CAF50) else Color.Black,
//                                    modifier = Modifier
//                                        .fillMaxWidth()
//                                        .clickable {
//                                            coroutineScope.launch {
//                                                userPreferencesManager.setCurrency(curr)
//                                            }
//                                            showCurrencySheet = false
//                                        }
//                                        .padding(vertical = 14.dp)
//                                )
//                                Divider()
//                            }
//
//                            Spacer(modifier = Modifier.height(10.dp))
//                            TextButton(onClick = { showCurrencySheet = false }) {
//                                Text("Cancel", color = Color.Gray)
//                            }
//                            Spacer(modifier = Modifier.height(10.dp))
//                        }
//                    }
//                }
//
//
//                SettingRow(Icons.Default.Security, "Security")
//
//                SettingRow(
//                    icon = Icons.AutoMirrored.Filled.Chat,
//                    text = stringResource(R.string.chat_support),
//                    onClick = { onOpenHelpSupport() }
//                )
//            }
//        }
//
//        Spacer(modifier = Modifier.height(20.dp))
//
//        // Preferences
////        Card(
////            shape = RoundedCornerShape(16.dp),
////            colors = CardDefaults.cardColors(containerColor = Color.White),
////            modifier = Modifier.fillMaxWidth()
////        ) {
////            Column(modifier = Modifier.padding(16.dp)) {
////                Text(
////                    text = "PREFERENCES",
////                    color = Color.Gray,
////                    fontSize = 12.sp,
////                    fontWeight = FontWeight.Bold
////                )
////                Spacer(modifier = Modifier.height(8.dp))
////
////                SettingRow(Icons.Default.Notifications, "Notifications", { onNotifications() })
////                SettingRow(Icons.Default.DarkMode, "Dark Mode") {
////                    Switch(
////                        checked = isChecked,
////                        onCheckedChange = { checked ->
////                            // simple toggle between light and dark (you can add a 'Follow system' row separately)
////                            themeVm.setTheme(if (checked) "dark" else "light")
////                        },
////                        colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF4CAF50))
////                    )
////                }
////            }
////        }
////
////        Spacer(modifier = Modifier.height(20.dp))
//
//        // 🧩 Preferences Card
//        Card(
//            shape = RoundedCornerShape(16.dp),
//            colors = CardDefaults.cardColors(containerColor = Color.White),
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Column(modifier = Modifier.padding(16.dp)) {
//                Text(
//                    text = "PREFERENCES",
//                    color = Color.Gray,
//                    fontSize = 12.sp,
//                    fontWeight = FontWeight.Bold
//                )
//                Spacer(modifier = Modifier.height(8.dp))
//
//                // 🔔 Notifications Row
//                SettingRow(
//                    icon = Icons.Default.Notifications,
//                    text = "Notifications",
//                    onClick = { onNotifications() }
//                )
//
//                // 🌙 Dark Mode Row
//                SettingRow(
//                    icon = Icons.Default.DarkMode,
//                    text = "Dark Mode"
//                ) {
//                    Switch(
//                        checked = isChecked,
//                        onCheckedChange = { checked ->
//                            themeVm.setTheme(if (checked) "dark" else "light")
//                        },
//                        colors = SwitchDefaults.colors(
//                            checkedTrackColor = Color(0xFF4CAF50)
//                        )
//                    )
//                }
//
//                // 🌍 Language Selector Row
//                Row(
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.SpaceBetween,
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(vertical = 12.dp)
//                        .clickable { onNavigateToLanguage() } // ✅ Navigate to LanguageScreen
//                ) {
//                    Row(verticalAlignment = Alignment.CenterVertically) {
//                        Icon(
//                            imageVector = Icons.Default.Language,
//                            contentDescription = null,
//                            tint = Color(0xFF4CAF50),
//                            modifier = Modifier.size(24.dp)
//                        )
//                        Spacer(modifier = Modifier.width(16.dp))
//                        Text(
//                            text = "Language",
//                            color = Color.Black,
//                            fontSize = 16.sp
//                        )
//                    }
//
//                    Row(verticalAlignment = Alignment.CenterVertically) {
//                        Text(
//                            text = "English (US)", // ✅ will later come dynamically from SharedPreferences
//                            color = Color.Gray,
//                            fontSize = 15.sp
//                        )
//                        Icon(
//                            imageVector = Icons.Default.ArrowForwardIos,
//                            contentDescription = null,
//                            tint = Color.Gray,
//                            modifier = Modifier.size(18.dp)
//                        )
//                    }
//                }
//            }
//        }
//
//
//        // Logout
//        Card(
//            shape = RoundedCornerShape(16.dp),
//            colors = CardDefaults.cardColors(containerColor = Color.White),
//            modifier = Modifier
//                .fillMaxWidth()
//                .clickable {
//                    showLogoutDialog = true
//                }
//        ) {
//            Row(
//                verticalAlignment = Alignment.CenterVertically,
//                modifier = Modifier.padding(16.dp)
//            ) {
//                Icon(
//                    imageVector = Icons.AutoMirrored.Filled.Logout,
//                    contentDescription = null,
//                    tint = Color(0xFFE53935),
//                    modifier = Modifier.size(24.dp)
//                )
//                Spacer(modifier = Modifier.width(16.dp))
//                Text(
//                    text = "Logout",
//                    color = Color(0xFFE53935),
//                    fontSize = 16.sp,
//                    fontWeight = FontWeight.Bold
//                )
//            }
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
//                imageVector = icon,
//                contentDescription = null,
//                tint = Color(0xFF4CAF50),
//                modifier = Modifier.size(24.dp)
//            )
//            Spacer(modifier = Modifier.width(16.dp))
//            Text(text = text, color = Color.Black, fontSize = 16.sp)
//        }
//        trailing?.invoke() ?: Icon(
//            imageVector = Icons.Default.ArrowForwardIos,
//            contentDescription = null,
//            tint = Color.Gray,
//            modifier = Modifier.size(18.dp)
//        )
//    }
//}
//
//////@Preview(showBackground = true, showSystemUi = true)
//////@Composable
//////fun ProfileScreenPreview() {
//////    ProfileScreen {}
//////}


package com.code4galaxy.splitvise.presentation.view.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.data.local.PreferencesHelper
import com.code4galaxy.splitvise.di.UserPrefsEntryPoint
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.view.intent.AuthEvent
import com.code4galaxy.splitvise.presentation.view.state.AuthResult
import com.code4galaxy.splitvise.presentation.viewmodel.AuthViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.ThemeViewModel
import com.code4galaxy.splitvise.presentation.viewmodel.UserViewModel
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.launch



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
    var darkModeEnabled by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var hasLoggedOut by remember { mutableStateOf(false) }

    val authViewModel: AuthViewModel = hiltViewModel()
    val state by authViewModel.state.collectAsStateWithLifecycle()

    val userViewModel: UserViewModel = hiltViewModel()
    val userState by userViewModel.userState.collectAsStateWithLifecycle()

    LaunchedEffect(state.user?.uid) {
        state.user?.uid?.let { uid ->
            userViewModel.loadUser(uid)
        }
    }

    val userFromAuth = state.userData
    val userFromFlow = (userState as? ResultWrapper.Success)?.data
    val displayUser = userFromAuth ?: userFromFlow


    // Handle logout state
    LaunchedEffect(state.result, hasLoggedOut) {
        if (hasLoggedOut && state.result is AuthResult.Idle && state.user == null) {
            onLogout()
        }
    }

    val themeVm: ThemeViewModel = hiltViewModel()
    val mode by themeVm.themeMode.collectAsStateWithLifecycle()
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()

    val isChecked = when (mode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }

    val context = LocalContext.current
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


    LaunchedEffect(Unit) {
        language = preferencesHelper.getLanguage()
    }

    // --- Logout Dialog ---
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = Color(0xFFE53935),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Logout",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.Black
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to logout from your account?",
                    fontSize = 16.sp,
                    color = Color.Gray,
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
                        containerColor = Color(0xFFE53935),
                        contentColor = Color.White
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
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        )
    }

    // --- UI ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF6F7F8))
            .padding(20.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.profile_and_settings),
                color = Color.Black,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(40.dp))

        // User Info
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(displayUser?.name ?: "Loading...", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(displayUser?.email ?: "", fontSize = 14.sp, color = Color.Gray)
            if (displayUser?.isPremiumUser == true) {
                Text("⭐ Premium User", color = Color(0xFFFFD700), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // --- Account Settings ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("ACCOUNT SETTINGS", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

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
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Currency", color = Color.Black, fontSize = 16.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(currency, color = Color.Gray, fontSize = 16.sp)
                        Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }

                if (showCurrencySheet) {
                    ModalBottomSheet(
                        onDismissRequest = { showCurrencySheet = false },
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                        containerColor = Color.White
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Select Currency", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider()

                            currencies.forEach { curr ->
                                Text(
                                    text = curr,
                                    fontSize = 16.sp,
                                    color = if (currency == curr) Color(0xFF4CAF50) else Color.Black,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            coroutineScope.launch { userPreferencesManager.setCurrency(curr) }
                                            showCurrencySheet = false
                                        }
                                        .padding(vertical = 14.dp)
                                )
                                Divider()
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            TextButton(onClick = { showCurrencySheet = false }) { Text("Cancel", color = Color.Gray) }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }

                SettingRow(Icons.Default.Security, "Security")

                SettingRow(
                    icon = Icons.AutoMirrored.Filled.Chat,
                    text = stringResource(R.string.chat_support),
                    onClick = { onOpenHelpSupport() }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- Preferences ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("PREFERENCES", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                SettingRow(Icons.Default.Notifications, "Notifications", onClick = { onNotifications() })

                SettingRow(Icons.Default.DarkMode, "Dark Mode") {
                    Switch(
                        checked = isChecked,
                        onCheckedChange = { checked -> themeVm.setTheme(if (checked) "dark" else "light") },
                        colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF4CAF50))
                    )
                }

                // 🌍 Language Row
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
                        Icon(Icons.Default.Language, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Language", color = Color.Black, fontSize = 16.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(language, color = Color.Gray, fontSize = 15.sp)
                        Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- Logout ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth().clickable { showLogoutDialog = true }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color(0xFFE53935), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text("Logout", color = Color(0xFFE53935), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "App Version v$versionName",
            color = Color.Gray,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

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
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).clickable { onClick?.invoke() }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = text, color = Color.Black, fontSize = 16.sp)
        }
        trailing?.invoke() ?: Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
    }
}
