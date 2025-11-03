package com.code4galaxy.splitvise.presentation.view.feature.friend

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.view.components.AppTextField


@Composable
fun AddFriendScreen(onSaved: () -> Unit) {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val (textAddFriend, nameField, emailField, btnSaveFriend, phoneField, messageField, btnImportsFriends) = createRefs()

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
            modifier = Modifier
                .constrainAs(nameField) {
                    top.linkTo(btnImportsFriends.bottom, margin = 20.dp)
                    start.linkTo(parent.start)
                }
        )

        EmailAddFriendInputField(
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
fun NameAddFriendInputField(modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    AppTextField(
        label = "Full Name",
        value = name,
        onValueChange = { name = it },
        placeholder = "e.g Jane Doe",
        leadingIcon = R.drawable.ic_person,
        modifier = modifier
    )
}

@Composable
fun EmailAddFriendInputField(modifier: Modifier = Modifier) {
    var email by remember { mutableStateOf("") }
    AppTextField(
        label = "Email Address",
        value = email,
        onValueChange = { email = it },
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
