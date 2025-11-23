package com.code4galaxy.splitvise.presentation.view.feature.language

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.viewmodel.LanguageViewModel
import kotlinx.coroutines.launch

// Language mapping
val languageMap = mapOf(
    "en" to "English (US)",
    "hi" to "हिन्दी (Hindi)",
    "es" to "Español"
)

val suggestedLanguages = listOf("en", "es")
val allLanguages = listOf("hi")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageScreen(
    onBack: () -> Unit = {},
    viewModel: LanguageViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    //val coroutineScope = rememberCoroutineScope()
    val activity = context as Activity

    var lastAppliedCode by rememberSaveable { mutableStateOf<String?>(null) }

    val filteredSuggested = suggestedLanguages.filter {
        languageMap[it]?.contains(uiState.searchQuery, ignoreCase = true) == true
    }
    val filteredAll = allLanguages.filter {
        languageMap[it]?.contains(uiState.searchQuery, ignoreCase = true) == true
    }

    LaunchedEffect(uiState.selectedLanguage) {
        val code = uiState.selectedLanguage ?: return@LaunchedEffect
        if (lastAppliedCode != code) {
            lastAppliedCode = code
            LocaleUtils.setLocale(context, code)
            activity.recreate()
            Toast.makeText(
                context,
                "Language saved: ${languageMap[code] ?: code}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.language),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Left
                    )
                },
                navigationIcon = {
                    IconButton(onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.group_details_back),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = dimensionResource(R.dimen.dimen_16_dp))
        ) {
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = dimensionResource(R.dimen.dimen_10_dp))
                        .clip(RoundedCornerShape(dimensionResource(R.dimen.dimen_12_dp))),
                    placeholder = {
                        Text(
                            stringResource(R.string.search_language),
                            color = Color.Gray
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_24_dp)))

                if (filteredSuggested.isNotEmpty()) {
                    Text(
                        stringResource(R.string.suggested_languages),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = dimensionResource(R.dimen.dimen_12_dp))
                    )
                }
            }
            items(suggestedLanguages.filter {
                languageMap[it]?.contains(uiState.searchQuery, ignoreCase = true) == true
            }) { code ->
                LanguageCard(
                    languageCode = code,
                    languageName = languageMap[code] ?: code,
                    isSelected = uiState.selectedLanguage == code,
                    onSelect = {
                        // ⛔️ Do NOT recreate here.
                        // ✅ Only update VM state. Make sure this immediately sets selectedLanguage in state.
                        viewModel.onLanguageSelected(code)
                    }
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_8_dp)))
            }


//            items(filteredSuggested) { code ->
//                LanguageCard(
//                    languageCode = code,
//                    languageName = languageMap[code] ?: code,
//                    isSelected = uiState.selectedLanguage == code,
//                    onSelect = {
//                        coroutineScope.launch {
//                            viewModel.onLanguageSelected(code)
//                            LocaleUtils.setLocale(context, code)
//                            activity.recreate()   // 🔥 IMPORTANT FIX
//                            Toast.makeText(
//                                context,
//                                "Language saved: ${languageMap[code]}",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                        }
//                    }
//                )
//                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_8_dp)))
//            }

            item {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))
                if (filteredAll.isNotEmpty()) {
                    Text(
                        stringResource(R.string.all_languages),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = dimensionResource(R.dimen.dimen_12_dp))
                    )
                }
            }
            items(allLanguages.filter {
                languageMap[it]?.contains(uiState.searchQuery, ignoreCase = true) == true
            }) { code ->
                LanguageCard(
                    languageCode = code,
                    languageName = languageMap[code] ?: code,
                    isSelected = uiState.selectedLanguage == code,
                    onSelect = { viewModel.onLanguageSelected(code) }
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_8_dp)))
            }
//            items(filteredAll) { code ->
//                LanguageCard(
//                    languageCode = code,
//                    languageName = languageMap[code] ?: code,
//                    isSelected = uiState.selectedLanguage == code,
//                    onSelect = {
//                        coroutineScope.launch {
//                            viewModel.onLanguageSelected(code)
//                            LocaleUtils.setLocale(context, code)
//                            activity.recreate()   // 🔥 IMPORTANT FIX
//                            Toast.makeText(
//                                context,
//                                "Language saved: ${languageMap[code]}",
//                                Toast.LENGTH_SHORT
//                            ).show()
//                            onBack()
//                        }
//                    }
//                )
//                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_8_dp)))
//            }
        }
    }
}

@Composable
fun LanguageCard(
    languageCode: String,
    languageName: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_25_dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.dimen_2_dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.dimen_10_dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.dimen_8_dp))
                    .clip(CircleShape)
                    .background(Color(0xFFE8E8E8)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = languageCode.uppercase(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_16_dp)))

            Text(
                text = languageName,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )

            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary,
                    unselectedColor = Color.LightGray
                )
            )
        }
    }
}