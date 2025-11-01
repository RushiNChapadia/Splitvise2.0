package com.code4galaxy.splitvise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.code4galaxy.splitvise.components.AppTextField

class RegisterLayout : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RegisterScreen()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreen() {
   ConstraintLayout(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                val (textCreateAccount,textGetStarted, textRegisterDescription, nameField, emailField, passwordField)  = createRefs()
                val (confirmPasswordField, btnSignUp, tvAccount, tvBySigningUp) = createRefs()

               TextCreateAccount(
                   modifier = Modifier.constrainAs(textCreateAccount) {
                       top.linkTo(parent.top)
                       centerHorizontallyTo(parent)
                   }
               )


               TextGetStarted(
                   modifier = Modifier.constrainAs(textGetStarted) {
                       top.linkTo(textCreateAccount.bottom, margin = 5.dp)
                       start.linkTo(parent.start)
                   }
                )

               TextRegisterDescription(
                   modifier = Modifier.constrainAs(textRegisterDescription) {
                       top.linkTo(textGetStarted.bottom, margin = 5.dp)
                       start.linkTo(textRegisterDescription.start)
                   }
               )

       NameInputField(
           modifier = Modifier
               .constrainAs(nameField) {
                   top.linkTo(textRegisterDescription.bottom, margin = 20.dp)
                   start.linkTo(textRegisterDescription.start)
               }
       )


                EmailInputField(
                    modifier = Modifier.constrainAs(emailField) {
                        top.linkTo(nameField.bottom, margin = 10.dp)
                        start.linkTo(nameField.start)
                    }
                )

                PasswordInputField(
                    modifier = Modifier.constrainAs(passwordField) {
                        top.linkTo(emailField.bottom, margin = 10.dp)
                        start.linkTo(emailField.start)
                    }
                )

                ConfirmPasswordInputField(
                    modifier = Modifier.constrainAs(confirmPasswordField) {
                        top.linkTo(passwordField.bottom, margin = 10.dp)
                        start.linkTo(passwordField.start)
                    }
                )

                SignUpButton(
                    modifier = Modifier.constrainAs(btnSignUp) {
                        top.linkTo(confirmPasswordField.bottom, margin = 20.dp)
                        centerHorizontallyTo(parent)
                    }
                )

                TvAlreadyHaveAccount(
                    modifier = Modifier.constrainAs(tvAccount) {
                        top.linkTo(btnSignUp.bottom, margin = 10.dp)
                        centerHorizontallyTo(parent)
                    }
                )

                TvBySigningUp(
                    modifier = Modifier.constrainAs(tvBySigningUp) {
                        top.linkTo(tvAccount.bottom, margin = 10.dp)
                        centerHorizontallyTo(parent)
                    }
                )
            }
        }

@Composable
fun TextCreateAccount(modifier: Modifier) {
    Text(
        "Create Account",
        fontSize = 18.sp,
        color = Color.Black,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(top = 10.dp)
    )
}

@Composable
fun TextGetStarted(modifier: Modifier) {
    Text(
        "Let's Get Started",
        fontSize = 30.sp,
        color = Color.Black,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(top = 30.dp)
    )
}

@Composable
fun TextRegisterDescription(modifier: Modifier) {
    Text(
        text = "Create an account to start splitting expenses\nwith your friends.",
        fontSize = 14.sp,
        color = Color.Black,
        modifier = modifier.padding(top = 8.dp)
    )
}

@Composable
fun NameInputField(modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    AppTextField(
        label = "Full Name",
        value = name,
        onValueChange = { name = it },
        placeholder = "Enter your full name",
        leadingIcon = R.drawable.ic_person,
        modifier = modifier
    )
}


@Composable
fun EmailInputField(modifier: Modifier = Modifier) {
    var email by remember { mutableStateOf("") }
    AppTextField(
        label = "Email",
        value = email,
        onValueChange = { email = it },
        placeholder = "Enter your email",
        leadingIcon = R.drawable.ic_mail,
        modifier = modifier
    )
}

@Composable
fun PasswordInputField(modifier: Modifier = Modifier) {
    var password by remember { mutableStateOf("") }
    AppTextField(
        label = "Password",
        value = password,
        onValueChange = { password = it },
        placeholder = "Enter your password",
        leadingIcon = R.drawable.ic_lock,
        modifier = modifier,
        isPassword = true
    )
}

@Composable
fun ConfirmPasswordInputField(modifier: Modifier = Modifier) {
    var confirmPassword by remember { mutableStateOf("") }
    AppTextField(
        label = "Confirm password",
        value = confirmPassword,
        onValueChange = { confirmPassword = it },
        placeholder = "Confirm your password",
        leadingIcon = R.drawable.ic_lock,
        modifier = modifier,
        isPassword = true
    )
}


@Composable
fun SignUpButton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(55.dp)
            .width(280.dp)
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(50)
            )
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Create account",
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TvAlreadyHaveAccount(modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            append("Already have an account? ")
            withStyle(
                style = SpanStyle(
                    color = Color(0xFF2196F3),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append("Login")
            }
        },
        modifier = modifier.padding(top = 20.dp),
        color = Color.Black,
        fontSize = 20.sp
    )
}

@Composable
fun TvBySigningUp(modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            append("By signing up you agree to our ")
            withStyle(
                style = SpanStyle(
                    color = Color.Black,
                    textDecoration = TextDecoration.Underline,
                )
            ) {
                append("Terms & Conditions")
            }
        },
        fontSize = 14.sp,
        color = Color.Black,
        modifier = modifier.padding(top = 5.dp)
    )
}


