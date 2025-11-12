package com.code4galaxy.splitvise.presentation.view.feature.friend

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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

@Composable
fun AddFriendScreen(
    viewModel: FriendViewModel = hiltViewModel(),
    onFriendAdded: () -> Unit,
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
            pickContact() }
    )
}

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

    LaunchedEffect(state.emailSuggestions) {
        if (state.emailSuggestions.isNotEmpty()) {
            isDropdownExpanded = true
        }
    }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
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
                top.linkTo(title.bottom, margin = 20.dp)
                centerHorizontallyTo(parent)
            }
        )

        NameAddFriendInputField(
            name = state.name,
            onNameChange = onNameChange,
            modifier = Modifier.constrainAs(nameField) {
                top.linkTo(importBtn.bottom, margin = 20.dp)
                start.linkTo(parent.start)
            }
        )

        EmailAddFriendInputField(
            email = state.email,
            onEmailChange = onEmailChange,
            modifier = Modifier.constrainAs(emailField) {
                top.linkTo(nameField.bottom, margin = 10.dp)
                start.linkTo(nameField.start)
            }
        )

        if (!bannerMessage.isNullOrEmpty()) {
            MessageBanner(
                message = bannerMessage,
                icon = Icons.Filled.ErrorOutline,
                iconTint = Color.Red,
                textColor = Color.Black ,
                modifier = Modifier.constrainAs(banner) {
                    top.linkTo(emailField.bottom, margin = 8.dp)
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
                        top.linkTo(emailField.bottom, margin = 4.dp)
                        start.linkTo(parent.start)
                    },
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column {
                    state.emailSuggestions.forEach { suggestion ->
                        DropdownMenuItem(
                            text = {
                                Column (modifier = Modifier.padding(vertical = 4.dp)){
                                    Text(suggestion.name, fontWeight = FontWeight.Bold,  color = Color.Gray)
                                    Text(suggestion.email, fontSize = 12.sp, color = Color.DarkGray)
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
                        margin = 20.dp
                    )
                    start.linkTo(emailField.start)
                }
            )
        }

        SaveFriendButton(
            modifier = Modifier.constrainAs(saveBtn) {
                bottom.linkTo(parent.bottom, margin = 16.dp)
                centerHorizontallyTo(parent)
            },
            onClick = onSaveClick
        )

        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(48.dp)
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
        modifier = modifier.padding(top = 30.dp)
    )
}

@Composable
fun ImportFriendsButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(55.dp)
            .width(280.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF00E676).copy(alpha = 0.3f),
            contentColor = Color.Black
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.ic_contacts),
                contentDescription = "Contacts Icon",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = LocalContext.current.getString(R.string.import_from_contacts),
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
            .padding(bottom = 30.dp)
            .height(55.dp)
            .width(280.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF00E676),
            contentColor = Color.Black
        ),
        contentPadding = PaddingValues(0.dp)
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
