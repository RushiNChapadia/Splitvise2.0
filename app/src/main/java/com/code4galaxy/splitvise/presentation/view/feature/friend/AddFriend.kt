package com.code4galaxy.splitvise.presentation.view.feature.friend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun AddFriend() {
    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val (textAddFriend, nameField, emailField, btnSaveFriend, phoneField, btnImportsFriends) = createRefs()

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
        fontSize = 30.sp,
        color = Color.Black,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(top = 30.dp)
    )
}

@Composable
fun ImportFriendsButton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(55.dp)
            .width(280.dp)
            .background(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                shape = RoundedCornerShape(50)
            )
            .clickable {},
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_contacts),
                contentDescription = "Contacts Icon",
                modifier = Modifier
                    .size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Import from Contacts",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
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
fun SaveFriendButton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(55.dp)
            .width(280.dp)
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(50)
            )
            .clickable {},
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Save Friend",
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddFriendPreview() {
    AddFriend()
}
