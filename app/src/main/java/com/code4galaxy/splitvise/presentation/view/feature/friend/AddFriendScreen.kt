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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.view.components.AppTextField
import com.code4galaxy.splitvise.presentation.view.intent.AddFriendIntent
import com.code4galaxy.splitvise.presentation.view.state.AddFriendResult
import com.code4galaxy.splitvise.presentation.viewmodel.AddFriendViewModel


@Composable
fun AddFriendScreen(
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val addFriendViewModel: AddFriendViewModel = viewModel()
    val state by addFriendViewModel.state.collectAsState()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }


    LaunchedEffect(state.result) {
        when (val result = state.result) {
            is AddFriendResult.Success -> {
                Toast.makeText(context, "Friend added successfully!", Toast.LENGTH_SHORT).show()
                onSaved()
            }
            is AddFriendResult.Error -> {
                Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
            }
            AddFriendResult.Loading -> {

            }
            else -> Unit
        }
    }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {val (textAddFriend, nameField, emailField, btnSaveFriend, phoneField, messageField, btnImportsFriends) = createRefs()

        TextAddFriend(
            modifier = Modifier.constrainAs(textAddFriend) {
                top.linkTo(parent.top)
                centerHorizontallyTo(parent)
            }
        )

        ImportFriendsButton(
            modifier = Modifier.constrainAs(btnImportsFriends) {
                top.linkTo(textAddFriend.bottom, margin = 20.dp)
                centerHorizontallyTo(parent)
            }
        )

        NameAddFriendInputField(
            name = name,
            onNameChange = { name = it },
            modifier = Modifier
                .constrainAs(nameField) {
                    top.linkTo(btnImportsFriends.bottom, margin = 20.dp)
                    start.linkTo(parent.start)
                }
        )

        EmailAddFriendInputField(
            email = email,
            onEmailChange = { email = it },
            modifier = Modifier.constrainAs(emailField) {
                top.linkTo(nameField.bottom, margin = 10.dp)
                start.linkTo(nameField.start)
            }
        )

        PhoneAddFriendInputField (modifier = Modifier.constrainAs(phoneField) {
                top.linkTo(emailField.bottom, margin = 20.dp)
                start.linkTo(emailField.start)
            }
        )

        MessageAddFriends (modifier = Modifier.constrainAs(messageField) {
            top.linkTo(phoneField.bottom, margin = 20.dp)
            start.linkTo(phoneField.start)
        }
        )

        SaveFriendButton(
            modifier = Modifier.constrainAs(btnSaveFriend) {
                bottom.linkTo(parent.bottom, margin = 16.dp)
                centerHorizontallyTo(parent)
            },
            onClick = {
                if (name.isNotEmpty() && email.isNotEmpty()) {
                    addFriendViewModel.onEvent(AddFriendIntent.AddFriend(name, email, phone.takeIf { it.isNotEmpty() }))
                } else {
                    Toast.makeText(context, "Please fill name and email", Toast.LENGTH_SHORT).show()
                }
            }

        )
    }
}

@Composable
fun TextAddFriend(modifier: Modifier) {
    Text(
        "Add a friend",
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_contacts),
                contentDescription = "Contacts Icon",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Import from Contacts",
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
fun NameAddFriendInputField(name: String, onNameChange: (String) -> Unit, modifier: Modifier = Modifier) {
    AppTextField(
        label = "Full Name",
        value = name,
        onValueChange = onNameChange,
        placeholder = "e.g Jane Doe",
        leadingIcon = R.drawable.ic_person,
        modifier = modifier
    )
}

@Composable
fun EmailAddFriendInputField(email: String, onEmailChange: (String) -> Unit, modifier: Modifier = Modifier) {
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
fun PhoneAddFriendInputField(modifier: Modifier = Modifier) {
    var phone by remember { mutableStateOf("") }
    AppTextField(
        label = "Phone Number (Optional)",
        value = phone,
        onValueChange = { phone = it },
        placeholder = "+1(555)123-456",
        leadingIcon = R.drawable.ic_phone,
        modifier = modifier
    )
}


@Composable
fun MessageAddFriends(modifier: Modifier = Modifier) {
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Check mark",
                tint = Color(0xFF00E676),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Jane Doe has been added to your friends list",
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
    AddFriendScreen(
        onSaved = {}
    )
}
