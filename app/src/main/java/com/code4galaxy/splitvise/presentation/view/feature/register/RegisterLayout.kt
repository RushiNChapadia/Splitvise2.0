package com.code4galaxy.splitvise.presentation.view.feature.register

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
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.view.components.AppTextField

@Composable
fun Register() {
   ConstraintLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                val (textCreateAccount,textGetStarted, textRegisterDescription, nameField, emailField, passwordField)  = createRefs()
                val (confirmPasswordField, btnSignUp, btnLogin, tvAccount, tvBySigningUp) = createRefs()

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
                       start.linkTo(textRegisterDescription.start)
                   }
               )

               NameRegisterInputField(
                   modifier = Modifier
                       .constrainAs(nameField) {
                           top.linkTo(textRegisterDescription.bottom, margin = 20.dp)
                           start.linkTo(textRegisterDescription.start)
                       }
               )


                EmailRegisterInputField(
                    modifier = Modifier.constrainAs(emailField) {
                        top.linkTo(nameField.bottom, margin = 10.dp)
                        start.linkTo(nameField.start)
                    }
                )

                PasswordRegisterInputField(
                    modifier = Modifier.constrainAs(passwordField) {
                        top.linkTo(emailField.bottom, margin = 10.dp)
                        start.linkTo(emailField.start)
                    }
                )

                ConfirmRegisterPasswordInputField(
                    modifier = Modifier.constrainAs(confirmPasswordField) {
                        top.linkTo(passwordField.bottom, margin = 10.dp)
                        start.linkTo(passwordField.start)
                    }
                )

                SignUpRegisterButton(
                    modifier = Modifier.constrainAs(btnSignUp) {
                        top.linkTo(confirmPasswordField.bottom, margin = 20.dp)
                        centerHorizontallyTo(parent)
                    }
                )


               TvRegisterAlreadyHaveAccount(
                   modifier = Modifier.constrainAs(tvAccount) {
                       top.linkTo(btnSignUp.bottom, margin = 20.dp)
                       centerHorizontallyTo(parent)
                   }
               )


                 TvRegisterBySigningUp(
                    modifier = Modifier.constrainAs(tvBySigningUp) {
                        top.linkTo(tvAccount.bottom,  margin = 16.dp)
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
        color = Color.Black,
        modifier = modifier.padding(top = 8.dp)
    )
}

@Composable
fun NameRegisterInputField(modifier: Modifier = Modifier) {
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
fun EmailRegisterInputField(modifier: Modifier = Modifier) {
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
fun PasswordRegisterInputField(modifier: Modifier = Modifier) {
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
fun ConfirmRegisterPasswordInputField(modifier: Modifier = Modifier) {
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
fun SignUpRegisterButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(55.dp)
            .width(280.dp),
        shape = RoundedCornerShape(50),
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
            color = Color.Black,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        )

        Text(
            text = "Login",
            color = Color(0xFF2196F3),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(start = 5.dp)
                .clickable { onLoginClick() }
        )
    }
}

@Composable
fun LoginRegisterScreenButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    TextButton(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
        onClick = onClick) {
        Text(
            text = "Login",
            color = Color(0xFF2196F3),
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
            fontSize = 14.sp,
            color = Color.Black
        )

        Text(
            text = "Terms & Conditions",
            fontSize = 14.sp,
            color = Color.Black,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable { onTermsClick() }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterPreview() {
    Register()
}


