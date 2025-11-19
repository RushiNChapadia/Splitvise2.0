package com.code4galaxy.splitvise.presentation.view.feature.editprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.domain.ResultWrapper
import com.code4galaxy.splitvise.presentation.util.AvatarUtil
import com.code4galaxy.splitvise.presentation.view.components.UserAvatar
import com.code4galaxy.splitvise.presentation.viewmodel.UserViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit
) {
    val userViewModel: UserViewModel = hiltViewModel()
    val userState by userViewModel.userState.collectAsState()

    val scope = rememberCoroutineScope()

    // Trigger load of current user once
    LaunchedEffect(Unit) {
        userViewModel.loadCurrentUser()
    }

    // Extract user from ResultWrapper
    val user = when (userState) {
        is ResultWrapper.Success -> (userState as ResultWrapper.Success).data
        else -> null
    }

    var name by remember { mutableStateOf("") }

    // We'll store code + local parts separately, and combine on save.
    // Default to +1 if we can't parse an existing value.
    var selectedCode by remember { mutableStateOf("+1") }
    var localNumber by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf("") }
    var originalAvatar by remember { mutableStateOf("") }

    var isSaving by remember { mutableStateOf(false) }

    // When user loaded, pre-fill fields (runs only when user changes)
    LaunchedEffect(user) {
        if (user != null) {
            name = user.name
            val parts = splitPhone(user.phone ?: "")
            selectedCode = parts.code
            localNumber = parts.local
            selectedAvatar = user.profileImage ?: ""
            originalAvatar = user.profileImage ?: ""
        }
    }
    val colors = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.edit_profile),
                    color = colors.onPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Left,
                )

                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                isSaving = true
                                val fullPhone = buildFullPhone(selectedCode, localNumber)
                                userViewModel.updateUser(name.trim(), fullPhone, profileImage = selectedAvatar)
                                isSaving = false
                                onBack()
                            }
                        },
                        enabled = !isSaving
                    ) {
                        Icon(
                            Icons.Filled.Save,
                            contentDescription = "Save",
                            tint = colors.onPrimary

                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (userState is ResultWrapper.Loading && user == null) {
                Text(stringResource(R.string.loading_profile), fontSize = 16.sp, color = colors.onSurface)
            } else {
                Spacer(modifier = Modifier.height(20.dp))

                // Name
                OutlinedTextField(
                    value = name,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = colors.surfaceVariant,
                        unfocusedContainerColor = colors.surfaceVariant,
                        focusedIndicatorColor = colors.primary,
                        unfocusedIndicatorColor = colors.outline,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface,
                        cursorColor = colors.primary
                    ),
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Phone row: Country code picker + local number
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    CountryCodePicker(
                        selected = selectedCode,
                        onSelect = { selectedCode = it },
                        modifier = Modifier.width(140.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = localNumber,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = colors.surfaceVariant,
                            unfocusedContainerColor = colors.surfaceVariant,
                            focusedIndicatorColor = colors.primary,
                            unfocusedIndicatorColor = colors.outline,
                            focusedTextColor = colors.onSurface,
                            unfocusedTextColor = colors.onSurface,
                            cursorColor = colors.primary
                        ),
                        onValueChange = { localNumber = it.filter { ch -> ch.isDigit() } },
                        label = { Text(stringResource(R.string.phone_number)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Avatar Selection Section
                Text(
                    text = stringResource(R.string.select_avatar),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(12.dp))

                AvatarGrid(
                    selectedAvatar = selectedAvatar,
                    onAvatarSelected = { selectedAvatar = it }
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        scope.launch {
                            isSaving = true
                            val fullPhone = buildFullPhone(selectedCode, localNumber)
                            userViewModel.updateUser(name.trim(), fullPhone, profileImage = selectedAvatar)
                            isSaving = false
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    enabled = !isSaving && name.isNotBlank()
                    //enabled = !isSaving && name.isNotBlank() && localNumber.isNotBlank() && selectedAvatar != originalAvatar
                ) {
                    Text(
                        if (isSaving) stringResource(R.string.saving) else stringResource(R.string.save_changes),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarGrid(
    selectedAvatar: String,
    onAvatarSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val avatarNames = (1..23).map { "avatar_$it" }

    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(avatarNames) { avatarName ->
            val avatarRes = AvatarUtil.getAvatarResId(avatarName, context)
            val isSelected = selectedAvatar == avatarName

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (isSelected) 3.dp else 0.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = CircleShape
                    )
                    .clickable { onAvatarSelected(avatarName) },
                contentAlignment = Alignment.Center
            ) {
                UserAvatar(avatarRes, 56)
            }
        }
    }
}

/* -------------------------- Helpers & Picker -------------------------- */

private data class PhoneParts(val code: String, val local: String)

/** Split E.164-style phone into country code + local (digits). Defaults to +1 if unknown. */
private fun splitPhone(phone: String): PhoneParts {
    if (phone.startsWith("+") && phone.length > 1) {
        val digits = phone.drop(1)
        // prefer longer country codes first
        val known = COUNTRY_CODES.map { it.code.drop(1) }.sortedByDescending { it.length }
        val match = known.firstOrNull { digits.startsWith(it) }
        if (match != null) {
            val local = digits.removePrefix(match)
            return PhoneParts(code = "+$match", local = local.filter { it.isDigit() })
        }
        return PhoneParts("+1", digits.filter { it.isDigit() })
    }
    return PhoneParts("+1", phone.filter { it.isDigit() })
}

/** Combine code + local digits to E.164 string (returns "" if local is blank). */
private fun buildFullPhone(code: String, local: String): String {
    val cleanCode = if (code.startsWith("+")) code else "+$code"
    val cleanLocal = local.filter { it.isDigit() }
    return if (cleanLocal.isBlank()) "" else "$cleanCode$cleanLocal"
}

data class CountryCode(val name: String, val code: String, val flag: String)

private val COUNTRY_CODES = listOf(
    CountryCode("Argentina", "+54", "🇦🇷"),
    CountryCode("Australia", "+61", "🇦🇺"),
    CountryCode("Austria", "+43", "🇦🇹"),
    CountryCode("Bangladesh", "+880", "🇧🇩"),
    CountryCode("Belgium", "+32", "🇧🇪"),
    CountryCode("Brazil", "+55", "🇧🇷"),
    CountryCode("Canada", "+1", "🇨🇦"),
    CountryCode("Chile", "+56", "🇨🇱"),
    CountryCode("China", "+86", "🇨🇳"),
    CountryCode("Colombia", "+57", "🇨🇴"),
    CountryCode("Czech Republic", "+420", "🇨🇿"),
    CountryCode("Denmark", "+45", "🇩🇰"),
    CountryCode("Egypt", "+20", "🇪🇬"),
    CountryCode("Finland", "+358", "🇫🇮"),
    CountryCode("France", "+33", "🇫🇷"),
    CountryCode("Germany", "+49", "🇩🇪"),
    CountryCode("Greece", "+30", "🇬🇷"),
    CountryCode("Hong Kong", "+852", "🇭🇰"),
    CountryCode("Hungary", "+36", "🇭🇺"),
    CountryCode("India", "+91", "🇮🇳"),
    CountryCode("Indonesia", "+62", "🇮🇩"),
    CountryCode("Ireland", "+353", "🇮🇪"),
    CountryCode("Israel", "+972", "🇮🇱"),
    CountryCode("Italy", "+39", "🇮🇹"),
    CountryCode("Japan", "+81", "🇯🇵"),
    CountryCode("Kenya", "+254", "🇰🇪"),
    CountryCode("Luxembourg", "+352", "🇱🇺"),
    CountryCode("Malaysia", "+60", "🇲🇾"),
    CountryCode("Mexico", "+52", "🇲🇽"),
    CountryCode("Morocco", "+212", "🇲🇦"),
    CountryCode("Nepal", "+977", "🇳🇵"),
    CountryCode("Netherlands", "+31", "🇳🇱"),
    CountryCode("New Zealand", "+64", "🇳🇿"),
    CountryCode("Nigeria", "+234", "🇳🇬"),
    CountryCode("Norway", "+47", "🇳🇴"),
    CountryCode("Pakistan", "+92", "🇵🇰"),
    CountryCode("Peru", "+51", "🇵🇪"),
    CountryCode("Philippines", "+63", "🇵🇭"),
    CountryCode("Poland", "+48", "🇵🇱"),
    CountryCode("Portugal", "+351", "🇵🇹"),
    CountryCode("Qatar", "+974", "🇶🇦"),
    CountryCode("Romania", "+40", "🇷🇴"),
    CountryCode("Russia", "+7", "🇷🇺"),
    CountryCode("Saudi Arabia", "+966", "🇸🇦"),
    CountryCode("Singapore", "+65", "🇸🇬"),
    CountryCode("South Africa", "+27", "🇿🇦"),
    CountryCode("South Korea", "+82", "🇰🇷"),
    CountryCode("Spain", "+34", "🇪🇸"),
    CountryCode("Sri Lanka", "+94", "🇱🇰"),
    CountryCode("Sweden", "+46", "🇸🇪"),
    CountryCode("Switzerland", "+41", "🇨🇭"),
    CountryCode("Taiwan", "+886", "🇹🇼"),
    CountryCode("Thailand", "+66", "🇹🇭"),
    CountryCode("Turkey", "+90", "🇹🇷"),
    CountryCode("United Arab Emirates", "+971", "🇦🇪"),
    CountryCode("United Kingdom", "+44", "🇬🇧"),
    CountryCode("United States", "+1", "🇺🇸"),
    CountryCode("Vietnam", "+84", "🇻🇳")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CountryCodePicker(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text("Code") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceVariant,
                unfocusedContainerColor = colors.surfaceVariant,
                focusedIndicatorColor = colors.primary,
                unfocusedIndicatorColor = colors.outline,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface
            ),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            COUNTRY_CODES.forEach { cc ->
                DropdownMenuItem(
                    text = { Text("${cc.flag}  ${cc.name}  (${cc.code})", color = colors.onSurface) },
                    onClick = {
                        onSelect(cc.code)
                        expanded = false
                    }
                )
            }
        }
    }
}