package com.code4galaxy.splitvise.presentation.view.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.code4galaxy.splitvise.R

/**
 * A customized text field component for the application.
 *
 * @param label The text displayed above the text field.
 * @param value The input text to be displayed in the text field.
 * @param placeholder The placeholder text to be displayed when the text field is empty.
 * @param onValueChange The callback that is triggered when the input service updates the text.
 * @param modifier The [Modifier] to be applied to this component.
 * @param errorMessage The error message to display below the text field when [isError] is true.
 * @param isError Toggles the error state of the text field.
 * @param isPassword Toggles the password visibility mode.
 * @param leadingIcon A drawable resource ID for an icon to be displayed at the start of the text field.
 */
@Composable
fun AppTextField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    innerPadding: Int = 5,
    isError: Boolean = false,
    isPassword: Boolean = false,
    leadingIcon: Int? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {

        var passwordVisible by remember { mutableStateOf(false) }

        Text(
            text = label,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,
            modifier = Modifier.padding(
                bottom = dimensionResource(id = R.dimen.dimen_2_dp)
            )
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color.LightGray,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                leadingIcon?.let {
                    Icon(
                        painter = painterResource(id = it),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(
                            dimensionResource(id = R.dimen.dimen_24_dp)
                        )
                    )
                }
            },
            trailingIcon = if (isPassword) {
                {
                    val image =
                        if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    val description = if (passwordVisible)
                        stringResource(id = R.string.hide_password)
                    else
                        stringResource(id = R.string.show_password)

                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = description)
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(
                dimensionResource(id = R.dimen.dimen_12_dp)
            ),
            modifier = modifier
                .padding(top = innerPadding.dp)
                .fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor =
                    if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                unfocusedBorderColor =
                    if (isError) MaterialTheme.colorScheme.error else Color.LightGray,
                cursorColor = Color.LightGray,
            ),
            visualTransformation =
                if (isPassword) PasswordVisualTransformation() else VisualTransformation.None
        )

        if (isError && !errorMessage.isNullOrEmpty()) {
            Text(
                text = errorMessage,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(
                    vertical = innerPadding.dp
                )
            )
        }
    }
}
