package com.code4galaxy.splitvise.presentation.view.feature.friend

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewModelScope
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.presentation.view.components.AppTextField
import com.code4galaxy.splitvise.presentation.view.components.MessageBanner
import com.code4galaxy.splitvise.presentation.view.intent.AddFriendIntent
import com.code4galaxy.splitvise.presentation.view.state.AddFriendState
import com.code4galaxy.splitvise.presentation.view.state.FriendUiEvent
import com.code4galaxy.splitvise.presentation.viewmodel.FriendViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.view.theme.DarkGray
import com.code4galaxy.splitvise.presentation.view.theme.Gray
import com.code4galaxy.splitvise.presentation.view.theme.White

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFriendScreen(
    viewModel: FriendViewModel = hiltViewModel(),
    onFriendAdded: () -> Unit,
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    var bannerMessage by remember { mutableStateOf<String?>(null) }

    val pickContact = rememberContactPicker { contact ->
        viewModel.onNameChange(contact.name)
        viewModel.onEmailChange(contact.email)
        viewModel.onPhoneChange(contact.phone)
    }

    val coroutineScope = rememberCoroutineScope()

    var friendAdded by remember { mutableStateOf(false) }

    LaunchedEffect(friendAdded) {
        if (friendAdded) {
            onFriendAdded()
            friendAdded = false
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                FriendUiEvent.FriendAdded -> {
                    friendAdded = true
                    viewModel.clearForm()
                }
                is FriendUiEvent.ShowMessage -> bannerMessage = event.message
                FriendUiEvent.FriendsLoaded -> Unit
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = context.getString(R.string.add_a_friend),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Left,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) {
        AddFriendContent(
            state = state,
            bannerMessage = bannerMessage,
            onNameChange = {
                bannerMessage = null
                viewModel.onNameChange(it)
            },
            onEmailChange = {
                bannerMessage = null
                viewModel.onEmailChange(it)
                coroutineScope.launch {
                    viewModel.intents.send(AddFriendIntent.SearchEmail(it))
                }
            },
            onSuggestionClick = { suggestion ->
                bannerMessage = null
                viewModel.onNameChange(suggestion.name)
                viewModel.setEmailWithoutSearch(suggestion.email)
                viewModel.clearSuggestions()
            },
            onPhoneChange = {
                bannerMessage = null
                viewModel.onPhoneChange(it) },
            onSaveClick = {
                if (state.name.isBlank() || state.email.isBlank()) {
                    bannerMessage = context.getString(R.string.fill_name_email)
                } else {
                    val currentUser = FirebaseAuth.getInstance().currentUser
                    val userId = currentUser?.uid ?: ""
                    coroutineScope.launch {
                        val newFriend = Friend(
                            name = state.name,
                            email = state.email,
                            phone = state.phone,
                            userId = userId
                        )

                        viewModel.viewModelScope.launch {
                            viewModel.intents.send(AddFriendIntent.AddFriend(newFriend))
                        }

                    }
                }
            },
            onImportClick = {
                bannerMessage = null
                pickContact()
            }
        )
    }
}

@SuppressLint("LocalContextResourcesRead")
@Composable
fun AddFriendContent(
    state: AddFriendState,
    bannerMessage: String? = null,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onSuggestionClick: (EmailSuggestion) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onImportClick: () -> Unit
) {

    var isDropdownExpanded by remember { mutableStateOf(state.emailSuggestions.isNotEmpty()) }
    val context = LocalContext.current
    val density = LocalDensity.current
    val margin30Dp = with(density) {
        context.resources.getDimension(R.dimen.dimen_30_dp).toDp()
    }
    val margin20Dp = with(density) {
        context.resources.getDimension(R.dimen.dimen_20_dp).toDp()
    }
    val margin10Dp = with(density) {
        context.resources.getDimension(R.dimen.dimen_10_dp).toDp()
    }
    val margin8Dp = with(density) {
        context.resources.getDimension(R.dimen.dimen_8_dp).toDp()
    }

    val margin4Dp = with(density) {
        context.resources.getDimension(R.dimen.dimen_4_dp).toDp()
    }
    val margin16Dp = with(density) {
        context.resources.getDimension(R.dimen.dimen_16_dp).toDp()
    }

    LaunchedEffect(state.emailSuggestions) {
        if (state.emailSuggestions.isNotEmpty()) {
            isDropdownExpanded = true
        }
    }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(dimensionResource(R.dimen.dimen_16_dp))
    ) {
        val (title, importBtn, nameField, emailField, suggestionBox, banner, phoneField, saveBtn) = createRefs()

        TextAddFriend(
            modifier = Modifier.constrainAs(title) {
                top.linkTo(parent.top)
                centerHorizontallyTo(parent)
            }
        )

        ImportFriendsButton(
            onClick = onImportClick,
            modifier = Modifier.constrainAs(importBtn) {
                top.linkTo(title.bottom, margin30Dp)
                centerHorizontallyTo(parent)
            }
        )

        NameAddFriendInputField(
            name = state.name,
            onNameChange = onNameChange,
            modifier = Modifier.constrainAs(nameField) {
                top.linkTo(importBtn.bottom,margin20Dp)
                start.linkTo(parent.start)
            }
        )

        EmailAddFriendInputField(
            email = state.email,
            onEmailChange = onEmailChange,
            modifier = Modifier.constrainAs(emailField) {
                top.linkTo(nameField.bottom, margin10Dp)
                start.linkTo(nameField.start)
            }
        )

        if (!bannerMessage.isNullOrEmpty()) {
            MessageBanner(
                message = bannerMessage,
                icon = Icons.Filled.ErrorOutline,
                iconTint = MaterialTheme.colorScheme.error,
                textColor = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.constrainAs(banner) {
                    top.linkTo(emailField.bottom, margin = margin8Dp)
                    start.linkTo(emailField.start)
                    end.linkTo(emailField.end)
                    width = Dimension.fillToConstraints
                }
            )
        }

        if (isDropdownExpanded) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .constrainAs(suggestionBox) {
                        top.linkTo(emailField.bottom,margin4Dp)
                        start.linkTo(parent.start)
                    },
                shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_8_dp)),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(dimensionResource(R.dimen.dimen_4_dp))
            ) {
                Column {
                    state.emailSuggestions.forEach { suggestion ->
                        DropdownMenuItem(
                            text = {
                                Column (modifier = Modifier.padding(vertical = dimensionResource(R.dimen.dimen_4_dp))){
                                    Text(suggestion.name, fontWeight = FontWeight.Bold,  color = Gray)
                                    Text(suggestion.email, fontSize = 12.sp, color = DarkGray)
                                }
                            },
                            onClick = {
                                onSuggestionClick(suggestion)
                                isDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }



        if (false) {
            PhoneAddFriendInputField(
                value = state.phone,
                onValueChange = onPhoneChange,
                modifier = Modifier.constrainAs(phoneField) {
                    top.linkTo(
                        if (!bannerMessage.isNullOrEmpty()) banner.bottom else emailField.bottom,
                        margin = (margin20Dp)
                    )
                    start.linkTo(emailField.start)
                }
            )
        }

        SaveFriendButton(
            modifier = Modifier.constrainAs(saveBtn) {
                bottom.linkTo(parent.bottom,margin16Dp)
                centerHorizontallyTo(parent)
            },
            onClick = onSaveClick
        )

        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.dimen_48_dp))
                    .constrainAs(createRef()) {
                        centerHorizontallyTo(parent)
                        centerVerticallyTo(parent)
                    }
            )
        }
    }
}

@Composable
fun TextAddFriend(modifier: Modifier) {
    val context = LocalContext.current
    Text(
        text = context.getString(R.string.add_a_friend),
        fontSize = 28.sp,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(top = dimensionResource(R.dimen.dimen_32_dp))
    )
}

@Composable
fun ImportFriendsButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(dimensionResource(R.dimen.dimen_56_dp))
            .width(dimensionResource(R.dimen.dimen_280_dp)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_14_dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.dimen_16_dp))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.ic_contacts),
                contentDescription = "Contacts Icon",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(dimensionResource(R.dimen.dimen_24_dp))
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_8_dp)))
            Text(
                text = LocalContext.current.getString(R.string.import_from_contacts),
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun NameAddFriendInputField(
    name: String,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    AppTextField(
        label = context.getString(R.string.full_name),
        value = name,
        onValueChange = onNameChange,
        placeholder = context.getString(R.string.full_name_placeholder),
        leadingIcon = R.drawable.ic_person,
        modifier = modifier
    )
}

@Composable
fun EmailAddFriendInputField(
    email: String,
    onEmailChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    AppTextField(
        label = context.getString(R.string.email_address),
        value = email,
        onValueChange = onEmailChange,
        placeholder = context.getString(R.string.email_placeholder),
        leadingIcon = R.drawable.ic_mail,
        modifier = modifier
    )
}
@Composable
fun PhoneAddFriendInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    AppTextField(
        label = context.getString(R.string.phone_number_optional),
        value = value,
        onValueChange = onValueChange,
        placeholder = context.getString(R.string.phone_placeholder),
        leadingIcon = R.drawable.ic_phone,
        modifier = modifier
    )
}

@Composable
fun SaveFriendButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    val context = LocalContext.current
    Button(
        onClick = onClick,
        modifier = modifier
            .padding(bottom = dimensionResource(R.dimen.dimen_30_dp))
            .height(dimensionResource(R.dimen.dimen_56_dp))
            .width(dimensionResource(R.dimen.dimen_280_dp)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_14_dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Text(
            text = context.getString(R.string.save_friend),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddFriendScreenPreview() {
    AddFriendContent(
        state = AddFriendState(
            name = "Jane Doe",
            email = "jane.doe@example.com",
            phone = "+1 555 123-4567"
        ),
        bannerMessage = "",
        onNameChange = {},
        onEmailChange = {},
        onPhoneChange = {},
        onSaveClick = {},
        onImportClick = {},
        onSuggestionClick = {},
    )
}
