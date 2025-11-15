package com.code4galaxy.splitvise.presentation.view.feature.onboarding

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.view.theme.Black
import com.code4galaxy.splitvise.presentation.view.theme.Gray
import com.code4galaxy.splitvise.presentation.view.theme.SelectedTabColor

@SuppressLint("LocalContextResourcesRead")
@Composable
fun OnBoardingSettleUpScreen(
    onContinueClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    ConstraintLayout(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.dimen_16_dp))
    ) {
        val (image, title, subtitle, continueBtn, skipText) = createRefs()

        val isDark = isSystemInDarkTheme()
        val imageRes = if (isDark) R.drawable.settle_up_dark else R.drawable.settle_up_light

        val context = LocalContext.current
        val density = LocalDensity.current
        val margin100Dp = with(density) {
            context.resources.getDimension(R.dimen.dimen_100_dp).toDp()
        }
        val margin30Dp = with(density) {
            context.resources.getDimension(R.dimen.dimen_30_dp).toDp()
        }
        val margin12Dp = with(density) {
            context.resources.getDimension(R.dimen.dimen_12_dp).toDp()
        }
        val margin32Dp = with(density) {
            context.resources.getDimension(R.dimen.dimen_32_dp).toDp()
        }

        Image(
            painter = painterResource(id = imageRes),
            contentDescription = context.getString(R.string.settle_up),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .aspectRatio(1.4f)
                .shadow(
                    elevation = dimensionResource(R.dimen.dimen_12_dp),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_24_dp)),
                    clip = false
                )
                .clip(RoundedCornerShape(dimensionResource(R.dimen.dimen_24_dp)))
                .constrainAs(image) {
                    top.linkTo(parent.top, margin = margin100Dp)
                    centerHorizontallyTo(parent)
                }
        )

        Text(
            text = context.getString(R.string.settle_up_in_seconds),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = Black
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.constrainAs(title) {
                top.linkTo(image.bottom, margin = margin30Dp)
                centerHorizontallyTo(parent)
            }
        )

        Text(
            text = context.getString(R.string.easily_see_who_owes),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Gray,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.dimen_8_dp))
                .constrainAs(subtitle) {
                    top.linkTo(title.bottom, margin = margin12Dp)
                    centerHorizontallyTo(parent)
                }
        )

        TextButton(
            onClick = onSkipClick,
            modifier = Modifier.constrainAs(skipText) {
                bottom.linkTo(continueBtn.top, margin = margin12Dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        ) {
            Text(
                text = "Skip",
                color = SelectedTabColor,
                fontWeight = FontWeight.Bold,
            )
        }

        ContinueButton(
            modifier = Modifier.constrainAs(continueBtn) {
                bottom.linkTo(parent.bottom, margin = margin32Dp)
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
            .height(dimensionResource(R.dimen.dimen_56_dp)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_14_dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = SelectedTabColor,
            contentColor = Black
        ),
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
