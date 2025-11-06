package com.code4galaxy.splitvise.presentation.view.feature.register

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.viewmodel.compose.viewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.view.components.PasswordTextField
import com.code4galaxy.splitvise.presentation.viewmodel.AuthViewModel

@Composable
fun SignupScreen(onSignupComplete: () -> Unit, onLoginClick: () -> Unit) {
    val authViewModel: AuthViewModel = viewModel()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val (confirmPasswordField, btnSignUp, tvAccount) = createRefs()
        val (tvBySigningUp, textCreateAccount, textGetStarted) = createRefs()
        val (textRegisterDescription, nameField, emailField, passwordField) = createRefs()

        TextRegisterCreateAccount(
            modifier = Modifier.constrainAs(textCreateAccount) {
                top.linkTo(parent.top)
                centerHorizontallyTo(parent)
            }
        )


        TextRegisterGetStarted(
            modifier = Modifier.constrainAs(textGetStarted) {
                top.linkTo(textCreateAccount.bottom, margin = 5.dp)
                start.linkTo(parent.start)
            }
        )

        TextRegisterDescription(
            modifier = Modifier.constrainAs(textRegisterDescription) {
                top.linkTo(textGetStarted.bottom, margin = 5.dp)
                start.linkTo(parent.start)
            }
        )

        NameRegisterInputField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier
                .constrainAs(nameField) {
                    top.linkTo(textRegisterDescription.bottom, margin = 20.dp)
                    start.linkTo(parent.start)
                }
        )


        EmailRegisterInputField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.constrainAs(emailField) {
                top.linkTo(nameField.bottom, margin = 10.dp)
                start.linkTo(parent.start)
            }
        )

        PasswordRegisterInputField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.constrainAs(passwordField) {
                top.linkTo(emailField.bottom, margin = 10.dp)
                start.linkTo(parent.start)
            }
        )

        ConfirmRegisterPasswordInputField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            modifier = Modifier.constrainAs(confirmPasswordField) {
                top.linkTo(passwordField.bottom, margin = 10.dp)
                start.linkTo(parent.start)
            }
        )

        SignUpRegisterButton(
            onClick = {
                if (password == confirmPassword && email.isNotEmpty() && name.isNotEmpty()) {
                    authViewModel.registerUser(email, password, name)
                    onSignupComplete()
                }
            },
            modifier = Modifier.constrainAs(btnSignUp) {
                top.linkTo(confirmPasswordField.bottom, margin = 20.dp)
                centerHorizontallyTo(parent)
            }
        )


        TvRegisterAlreadyHaveAccount(
            onLoginClick = onLoginClick,
            modifier = Modifier.constrainAs(tvAccount) {
                top.linkTo(btnSignUp.bottom, margin = 20.dp)
                centerHorizontallyTo(parent)
            }
        )


        TvRegisterBySigningUp(
            modifier = Modifier.constrainAs(tvBySigningUp) {
                top.linkTo(tvAccount.bottom, margin = 16.dp)
                centerHorizontallyTo(parent)
            }
        )
    }
}

@Composable
fun TextRegisterCreateAccount(modifier: Modifier) {
    Text(
        "Create Account",
        fontSize = 18.sp,
        color = Color.Black,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(top = 10.dp)
    )
}

@Composable
fun TextRegisterGetStarted(modifier: Modifier) {
    Text(
        "Let's Get Started",
        fontSize = 28.sp,
        color = Color.Black,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(top = 30.dp)
    )
}

@Composable
fun TextRegisterDescription(modifier: Modifier) {
    Text(
        text = "Create an account to start splitting expenses\nwith your friends.",
        fontSize = 16.sp,
        color = Color(0xFF4B9965),
        modifier = modifier.padding(top = 8.dp)
    )
}

@Composable
fun NameRegisterInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Full Name",
            color = Color.Black,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_person),
                    contentDescription = "person icon",
                    tint = Color(0xFF4B9965)
                )
            },
            placeholder = { Text("Enter your full name", color = Color.Gray) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5),
                focusedIndicatorColor = Color(0xFF00E676),
                unfocusedIndicatorColor = Color(0xFFE0E0E0),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            ),
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
        )
    }
}


@Composable
fun EmailRegisterInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Email",
            color = Color.Black,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.MailOutline,
                    contentDescription = "email icon",
                    tint = Color(0xFF4B9965)
                )
            },
            placeholder = { Text("Enter your email", color = Color.Gray) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5),
                focusedIndicatorColor = Color(0xFF00E676),
                unfocusedIndicatorColor = Color(0xFFE0E0E0),
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            ),
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
        )
    }
}

@Composable
fun PasswordRegisterInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Password",
            color = Color.Black,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        PasswordTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = "Enter your password",
            modifier = Modifier.padding(top = 8.dp)
                .fillMaxWidth()
        )
    }
}

@Composable
fun ConfirmRegisterPasswordInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Confirm password",
            color = Color.Black,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        PasswordTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = "Confirm your password",
            modifier = Modifier.padding(top = 8.dp)
                .fillMaxWidth()
        )
    }
}


@Composable
fun SignUpRegisterButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(55.dp)
            .width(280.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF00E676),
            contentColor = Color.Black
        )
    ) {
        Text(
            text = "Create account",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TvRegisterAlreadyHaveAccount(modifier: Modifier = Modifier, onLoginClick: () -> Unit = {}) {
    Row(
        modifier = modifier.wrapContentWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Already have an account?",
            color = Color(0xFF4B9965),
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )

        Text(
            text = " Login",
            color = Color(0xFF00C853),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable {
                Log.d("SignUpScreen", "OnClick login")
                onLoginClick()
            }
        )
    }
}

@Composable
fun LoginRegisterScreenButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    TextButton(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
        onClick = onClick
    ) {
        Text(
            text = "Login",
            color = Color(0xFF00C853),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TvRegisterBySigningUp(modifier: Modifier = Modifier, onTermsClick: () -> Unit = {}) {
    Row(
        modifier = modifier.wrapContentWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "By signing up you agree to our ",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Text(
            text = "Terms & Conditions",
            fontSize = 12.sp,
            color = Color(0xFF00C853),
            textDecoration = TextDecoration.Underline,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable { onTermsClick() }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SignupScreenPreview() {
    SignupScreen(onSignupComplete = {}, onLoginClick = {})
}