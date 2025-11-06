package com.code4galaxy.splitvise.presentation.view.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension

@Composable
fun ForgotPasswordScreen(
    onBackToLogin: () -> Unit
) {
  /*  var email by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
*/
    val context = LocalContext.current

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp)
    ) {
        val (title, desc, emailLabel, emailField, button, feedback, backText) = createRefs()

        Text(
            text = "Reset Password",
            fontSize = 28.sp,
            modifier = Modifier.constrainAs(title) {
                top.linkTo(parent.top, margin = 120.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )

        Text(
            text = "Enter your email to receive a password reset link.",
            fontSize = 16.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(desc) {
                top.linkTo(title.bottom, margin = 8.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )

        Text(
            text = "Email",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.constrainAs(emailLabel) {
                top.linkTo(desc.bottom, margin = 32.dp)
                start.linkTo(parent.start)
            }
        )

     /*   OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("Enter your email") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            leadingIcon = { Icon(Icons.Default.MailOutline, null, tint = Color(0xFF4B9965)) },
            modifier = Modifier.constrainAs(emailField) {
                top.linkTo(emailLabel.bottom, margin = 8.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5),
                focusedIndicatorColor = Color(0xFF00E676),
                unfocusedIndicatorColor = Color(0xFFE0E0E0)
            )
        )*/

      /*  Button(
            onClick = {
                if (email.isNotEmpty()) {
                    isLoading = true
                    //
                } else {
                    message = "Please enter your email."
                }
            },
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
            modifier = Modifier
                .constrainAs(button) {
                    top.linkTo(emailField.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
                .height(55.dp)
        ) {
            Text(
                text = if (isLoading) "Sending..." else "Send Reset Link",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }*/

       /* message?.let {
            Text(
                text = it,
                color = if (it.contains("sent")) Color(0xFF00C853) else Color.Red,
                textAlign = TextAlign.Center,
                modifier = Modifier.constrainAs(feedback) {
                    top.linkTo(button.bottom, margin = 16.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            )
        }*/

        Text(
            text = "Back to Login",
            color = Color(0xFF4B9965),
            modifier = Modifier
                .clickable { onBackToLogin() }
                .constrainAs(backText) {
                    bottom.linkTo(parent.bottom, margin = 32.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        )
    }
}
