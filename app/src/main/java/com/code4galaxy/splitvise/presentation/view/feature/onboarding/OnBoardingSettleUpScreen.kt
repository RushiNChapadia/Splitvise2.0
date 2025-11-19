package com.code4galaxy.splitvise.presentation.view.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.code4galaxy.splitvise.R

@Composable
fun OnBoardingSettleUpScreen(
    onSkip: () -> Unit,
    onContinue: () -> Unit
) {
    val marginTop = dimensionResource(R.dimen.dimen_100_dp)
    val marginBottom = dimensionResource(R.dimen.dimen_32_dp)
    val titleMarginBottom = dimensionResource(R.dimen.dimen_30_dp)
    val skipTextMarginBottom = dimensionResource(R.dimen.dimen_12_dp)

    ConstraintLayout(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.dimen_16_dp))
    ) {
        val (image, title, subtitle, continueBtn, skipText) = createRefs()

        val isDark = isSystemInDarkTheme()
        val imageRes = if (isDark) R.drawable.settle_up_dark else R.drawable.settle_up_light

        Image(
            painter = painterResource(imageRes),
            contentDescription = stringResource(R.string.settle_up),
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
                    top.linkTo(parent.top, margin = marginTop)
                    centerHorizontallyTo(parent)
                }
        )

        Text(
            text = stringResource(R.string.settle_up_in_seconds),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.constrainAs(title) {
                top.linkTo(image.bottom, margin = titleMarginBottom)
                centerHorizontallyTo(parent)
            }
        )

        Text(
            text = stringResource(R.string.easily_see_who_owes_what_you_can_pay) +
                    stringResource(R.string.friends_back_directly_and_securely_within_the) +
                    stringResource(R.string.app),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.dimen_5_dp))
                .constrainAs(subtitle) {
                    top.linkTo(title.bottom, margin = skipTextMarginBottom)
                    centerHorizontallyTo(parent)
                }
        )

        TextButton(
            onClick = onSkip,
            modifier = Modifier.constrainAs(skipText) {
                bottom.linkTo(continueBtn.top, margin = skipTextMarginBottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        ) {
            Text(
                text = stringResource(R.string.skip),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }

        ContinueButton(
            modifier = Modifier.constrainAs(continueBtn) {
                bottom.linkTo(parent.bottom, margin = marginBottom)
                centerHorizontallyTo(parent)
            },
            onClick = onContinue,
        )
    }
}

@Composable
fun ContinueButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(dimensionResource(R.dimen.dimen_55_dp))
            .fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_14_dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Text(
            stringResource(R.string.continue_text),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OnBoardingSettleUpScreenPreview() {
    OnBoardingSettleUpScreen(
        onSkip = {},
        onContinue = {}
    )
}
