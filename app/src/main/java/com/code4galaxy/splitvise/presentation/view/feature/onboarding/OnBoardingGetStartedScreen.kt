package com.code4galaxy.splitvise.presentation.view.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@Composable
fun GetStartedScreen(
    onGetStartedClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_24_dp))
            )
            .padding(dimensionResource(R.dimen.dimen_24_dp))
    ) {
        ConstraintLayout(
            modifier = Modifier.fillMaxSize()
        ) {
            val (topContent, featureButtons, getStartedButton) = createRefs()
            val context = LocalContext.current
            val density = LocalDensity.current
            val margin16Dp = with(density) {
                context.resources.getDimension(R.dimen.dimen_16_dp).toDp()
            }
            val margin24Dp = with(density) {
                context.resources.getDimension(R.dimen.dimen_24_dp).toDp()
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.constrainAs(topContent) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = androidx.constraintlayout.compose.Dimension.fillToConstraints
                }
            ) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))

                Image(
                    painter = painterResource(id = R.drawable.getstarted_illustration),
                    contentDescription = "Onboarding Image",
                    modifier = Modifier
                        .height(dimensionResource(R.dimen.dimen_180_dp))
                        .fillMaxWidth(),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_16_dp)))

                Text(
                    text = "You're all set!",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.dimen_8_dp)))

                Text(
                    text = "Say goodbye to awkward money conversations.\n\nSplitting bills with friends has never been easier.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.dimen_12_dp))
                )
            }

            Column(
                modifier = Modifier
                    .constrainAs(featureButtons) {
                        top.linkTo(topContent.bottom, margin = margin16Dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = androidx.constraintlayout.compose.Dimension.fillToConstraints
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FeatureButton(icon = R.drawable.ic_expense, text = "Track Expenses")
                FeatureButton(icon = R.drawable.ic_settle, text = "Settle Up Easily")
                FeatureButton(icon = R.drawable.ic_group, text = "Create Groups")
            }

            Button(
                onClick = onGetStartedClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.dimen_56_dp))
                    .constrainAs(getStartedButton) {
                        bottom.linkTo(parent.bottom, margin = margin24Dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = androidx.constraintlayout.compose.Dimension.fillToConstraints
                    },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_14_dp))
            ) {
                Text(
                    text = "Get Started",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
fun FeatureButton(icon: Int, text: String) {
    OutlinedButton(
        enabled = false,
        onClick = {},
        shape = RoundedCornerShape(dimensionResource(R.dimen.dimen_12_dp)),
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.dimen_48_dp))
            .padding(vertical = dimensionResource(R.dimen.dimen_4_dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = text,
                tint = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.dimen_8_dp)))
            Text(text = text, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GetStartedScreenPreview() {
    GetStartedScreen(onGetStartedClick = {})
}
