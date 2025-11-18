package com.code4galaxy.splitvise.presentation.view.feature.register

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code4galaxy.splitvise.presentation.view.components.PasswordTextField
import com.code4galaxy.splitvise.presentation.view.intent.AuthEvent
import com.code4galaxy.splitvise.presentation.view.state.AuthResult
import com.code4galaxy.splitvise.presentation.viewmodel.AuthViewModel
import com.code4galaxy.splitvise.R

@SuppressLint("LocalContextResourcesRead")
@Composable
fun SignupScreen(
    onSignupComplete: () -> Unit,
    onLoginClick: () -> Unit,
    onTermsClick: () -> Unit
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val state by authViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val density = LocalDensity.current
    val margin10Dp = with(density) {
        context.resources.getDimension(R.dimen.dimen_10_dp).toDp()
    }
    val margin20Dp = with(density) {
        context.resources.getDimension(R.dimen.dimen_20_dp).toDp()
    }
    val margin36Dp = with(density) {
        context.resources.getDimension(R.dimen.dimen_36_dp).toDp()
    }

    LaunchedEffect(state.result) {
        when (val result = state.result) {
            is AuthResult.Success -> {
                Toast.makeText(
                    context,
                    context.getString(R.string.signup_success_toast),
                    Toast.LENGTH_SHORT
                ).show()
                onSignupComplete()
            }

            is AuthResult.Error -> {
                Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
            }

            AuthResult.Loading -> Unit
            else -> Unit
        }
    }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(dimensionResource(R.dimen.dimen_16_dp))
    ) {
        val (confirmPasswordField, btnSignUp, tvAccount) = createRefs()
        val (tvBySigningUp, textGetStarted) = createRefs()
        val (textRegisterDescription, nameField, emailField, passwordField) = createRefs()

        TextRegisterGetStarted(
            modifier = Modifier.constrainAs(textGetStarted) {
                top.linkTo(parent.top, margin36Dp)
                start.linkTo(parent.start)
            }
        )

        TextRegisterDescription(
            modifier = Modifier.constrainAs(textRegisterDescription) {
                top.linkTo(textGetStarted.bottom, )
                start.linkTo(parent.start)
            }
        )

        NameRegisterInputField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.constrainAs(nameField) {
                top.linkTo(textRegisterDescription.bottom,margin20Dp)
                start.linkTo(parent.start)
            }
        )

        EmailRegisterInputField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.constrainAs(emailField) {
                top.linkTo(nameField.bottom, margin10Dp)
                start.linkTo(parent.start)
            }
        )

        PasswordRegisterInputField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.constrainAs(passwordField) {
                top.linkTo(emailField.bottom, margin10Dp)
                start.linkTo(parent.start)
            }
        )

        ConfirmRegisterPasswordInputField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            modifier = Modifier.constrainAs(confirmPasswordField) {
                top.linkTo(passwordField.bottom,margin20Dp)
                start.linkTo(parent.start)
            }
        )

        SignUpRegisterButton(
            onClick = {
                if (password == confirmPassword && email.isNotEmpty() && name.isNotEmpty()) {
                    authViewModel.onEvent(AuthEvent.Register(email, password, name))
                } else {
                    Toast.makeText(
                        context,
                        context.getString(R.string.signup_error_fill_fields),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier.constrainAs(btnSignUp) {
                top.linkTo(confirmPasswordField.bottom, margin20Dp)
                centerHorizontallyTo(parent)
            }
        )

        TvRegisterAlreadyHaveAccount(
            onLoginClick = onLoginClick,
            modifier = Modifier.constrainAs(tvAccount) {
                top.linkTo(btnSignUp.bottom, margin20Dp)
                centerHorizontallyTo(parent)
            }
        )

        TvRegisterBySigningUp(
            modifier = Modifier.constrainAs(tvBySigningUp) {
                top.linkTo(tvAccount.bottom, margin10Dp)
                centerHorizontallyTo(parent)
            },
            onTermsClick = onTermsClick
        )

        if (state.result is AuthResult.Loading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.dimen_48_dp))
                    .constrainAs(createRef()) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    }
            )
        }
    }
}

@Composable
fun TextRegisterGetStarted(modifier: Modifier) {
    Text(
        text = stringResource(R.string.signup_get_started),
        fontSize = 28.sp,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(dimensionResource(R.dimen.dimen_10_dp))
    )
}

@Composable
fun TextRegisterDescription(modifier: Modifier) {
    Text(
        text = stringResource(R.string.signup_description),
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .padding(vertical = dimensionResource(R.dimen.dimen_4_dp))
            .padding(horizontal = dimensionResource(R.dimen.dimen_8_dp))
    )
}

@Composable
fun NameRegisterInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.signup_full_name_label),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_person),
                    contentDescription = stringResource(R.string.content_desc_person_icon),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            placeholder = {
                Text(stringResource(R.string.signup_full_name_placeholder), color = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor =  MaterialTheme.colorScheme.surface,
                focusedIndicatorColor =  MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun EmailRegisterInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.signup_email_label),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.MailOutline,
                    contentDescription = stringResource(R.string.content_desc_email_icon),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            placeholder = {
                Text(stringResource(R.string.signup_email_placeholder), color = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PasswordRegisterInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.signup_password_label),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        PasswordTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = stringResource(R.string.signup_password_placeholder),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ConfirmRegisterPasswordInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.signup_confirm_password_label),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        PasswordTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = stringResource(R.string.signup_confirm_password_placeholder),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SignUpRegisterButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(dimensionResource(R.dimen.dimen_56_dp))
            .fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_14_dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Text(
            text = stringResource(R.string.signup_button_text),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TvRegisterAlreadyHaveAccount(modifier: Modifier = Modifier, onLoginClick: () -> Unit = {}) {
    Row(modifier = modifier.wrapContentWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.signup_already_have_account), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Text(
            " ${stringResource(R.string.signup_login_link)}",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onLoginClick() }
        )
    }
}

@Composable
fun TvRegisterBySigningUp(modifier: Modifier = Modifier, onTermsClick: () -> Unit = {}) {
    Row(modifier = modifier.wrapContentWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.signup_terms_prefix), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            stringResource(R.string.signup_terms_link),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable { onTermsClick() }
                .padding(4.dp, 0.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SignupScreenPreview() {
    SignupScreen(onSignupComplete = {}, onLoginClick = {}, onTermsClick = {})
}