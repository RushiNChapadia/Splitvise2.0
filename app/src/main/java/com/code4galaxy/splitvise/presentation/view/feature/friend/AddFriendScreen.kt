package com.code4galaxy.splitvise.presentation.view.feature.friend
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.domain.model.Friend
import com.code4galaxy.splitvise.presentation.view.components.AppTextField
import com.code4galaxy.splitvise.presentation.view.intent.AddFriendIntent
import com.code4galaxy.splitvise.presentation.view.state.AddFriendState
import com.code4galaxy.splitvise.presentation.view.state.FriendUiEvent
import com.code4galaxy.splitvise.presentation.viewmodel.FriendViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.util.UUID
import com.code4galaxy.splitvise.R

@Composable
fun AddFriendScreen(
    viewModel: FriendViewModel = hiltViewModel(),
    onFriendAdded: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current


    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }


    // Added The link to Contact Picker
    // 👇 Add this here
    val pickContact = rememberContactPicker { contact ->
        name = contact.name
        email = contact.email
        phone = contact.phone
    }


    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is FriendUiEvent.ShowMessage ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                FriendUiEvent.FriendAdded ->
                    onFriendAdded()

                FriendUiEvent.FriendsLoaded -> {}
            }
        }
    }

    AddFriendContent(
        state = state,
        name = name,
        email = email,
        phone = phone,
        onNameChange = { name = it },
        onEmailChange = { email = it },
        onPhoneChange = { phone = it },
        onSaveClick = {
            if (name.isBlank() || email.isBlank()) {
                Toast.makeText(context, "Please fill name and email", Toast.LENGTH_SHORT).show()
            } else {
                val currentUser = FirebaseAuth.getInstance().currentUser
                val userId = currentUser?.uid ?: ""
                coroutineScope.launch {
                    val friendId = UUID.randomUUID().toString()
                    val newFriend = Friend(
//                        id = friendId,
                        name = name,
                        email = email,
                        phone = phone,
                        userId = userId
                    )
                    viewModel.intents.send(AddFriendIntent.AddFriend(newFriend))
                }
            }
        },
        onImportClick = {
            pickContact()
        }
    )
}

@Composable
fun AddFriendContent(
    state: AddFriendState,
    name: String,
    email: String,
    phone: String,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onImportClick: () -> Unit
) {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val (title, importBtn, nameField, emailField, phoneField, message, saveBtn) = createRefs()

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
            name = name,
            onNameChange = onNameChange,
            modifier = Modifier.constrainAs(nameField) {
                top.linkTo(importBtn.bottom, margin = 20.dp)
                start.linkTo(parent.start)
            }
        )

        EmailAddFriendInputField(
            email = email,
            onEmailChange = onEmailChange,
            modifier = Modifier.constrainAs(emailField) {
                top.linkTo(nameField.bottom, margin = 10.dp)
                start.linkTo(nameField.start)
            }
        )

        PhoneAddFriendInputField(
            value = phone,
            onValueChange = onPhoneChange,
            modifier = Modifier.constrainAs(phoneField) {
                top.linkTo(emailField.bottom, margin = 20.dp)
                start.linkTo(emailField.start)
            }
        )

//        if (state.successMessage != null) {
//            MessageAddFriends(
//                modifier = Modifier.constrainAs(message) {
//                    top.linkTo(phoneField.bottom, margin = 20.dp)
//                    start.linkTo(phoneField.start)
//                },
//                message = "Success!"
//            )
//        }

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
    Text(
        text = "Add a friend",
        fontSize = 28.sp,
        color = Color.Black,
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
            Text(text = "Import from Contacts", fontSize = 16.sp)
        }
    }
}

@Composable
fun NameAddFriendInputField(
    name: String,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AppTextField(
        label = "Full Name",
        value = name,
        onValueChange = onNameChange,
        placeholder = "e.g. Jane Doe",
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
    AppTextField(
        label = "Email Address",
        value = email,
        onValueChange = onEmailChange,
        placeholder = "jane.doe@example.com",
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
    AppTextField(
        label = "Phone Number (Optional)",
        value = value,
        onValueChange = onValueChange,
        placeholder = "+1 (555) 123-4567",
        leadingIcon = R.drawable.ic_phone,
        modifier = modifier
    )
}

@Composable
fun MessageAddFriends(modifier: Modifier = Modifier, message: String) {
    Box(
        modifier = modifier
            .height(55.dp)
            .fillMaxWidth()
            .background(
                color = Color(0xFF00E676).copy(alpha = 0.1f),
                shape = RoundedCornerShape(14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Check mark",
                tint = Color(0xFF00E676),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun SaveFriendButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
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
            text = "Save Friend",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddFriendScreenPreview() {
    AddFriendContent(
        state = AddFriendState(),
        name = "Jane Doe",
        email = "jane.doe@example.com",
        phone = "+1 555 123-4567",
        onNameChange = {},
        onEmailChange = {},
        onPhoneChange = {},
        onSaveClick = {},
        onImportClick = {}
    )
}