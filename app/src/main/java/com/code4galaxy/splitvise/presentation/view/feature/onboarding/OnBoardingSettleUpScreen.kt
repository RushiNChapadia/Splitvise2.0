package com.code4galaxy.splitvise.presentation.view.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.code4galaxy.splitvise.R

@Composable
fun OnBoardingSettleUpScreen(
    onContinueClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    ConstraintLayout(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val (image, title, subtitle, continueBtn, skipText) = createRefs()

        val isDark = isSystemInDarkTheme()
        val imageRes = if (isDark) R.drawable.settle_up_dark else R.drawable.settle_up_light

        Image(
            painter = painterResource(id = imageRes),
            contentDescription = "Settle Up",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .aspectRatio(1.4f)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(24.dp),
                    clip = false
                )
                .clip(RoundedCornerShape(24.dp))
                .constrainAs(image) {
                    top.linkTo(parent.top, margin = 100.dp)
                    centerHorizontallyTo(parent)
                }
        )




        Text(
            text = "Settle Up in Seconds",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.constrainAs(title) {
                top.linkTo(image.bottom, margin = 30.dp)
                centerHorizontallyTo(parent)
            }
        )

        Text(
            text = "Easily see who owes what. You can pay\n" +
                    "friends back directly and securely within the\n" +
                    "app.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.Gray,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .padding(horizontal = 5.dp)
                .constrainAs(subtitle) {
                    top.linkTo(title.bottom, margin = 12.dp)
                    centerHorizontallyTo(parent)
                }
        )


        TextButton(
            onClick = onSkipClick,
            modifier = Modifier.constrainAs(skipText) {
                bottom.linkTo(continueBtn.top, margin = 12.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        ) {
            Text(text = "Skip", color = Color(0xFF00E676),  fontWeight = FontWeight.Bold,)
        }

        ContinueButton(
            modifier = Modifier.constrainAs(continueBtn) {
                bottom.linkTo(parent.bottom, margin = 32.dp)
                centerHorizontallyTo(parent)
            },
            onClick = onContinueClick
        )
    }
}

@Composable
fun ContinueButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(55.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF00E676),
            contentColor = Color.Black
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = "Continue",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OnBoardingSettleUpScreenPreview() {
    OnBoardingSettleUpScreen(
        onContinueClick = {},
        onSkipClick = {}
    )
}
