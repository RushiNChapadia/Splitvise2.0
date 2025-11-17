package com.code4galaxy.splitvise.presentation.view.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.view.theme.SplitPieGreen
import com.code4galaxy.splitvise.presentation.view.theme.SplitPieWhite

@Composable
fun SplitEquallyOnboardingScreen(
    onContinueClick: () -> Unit,
    onSkipClick: () -> Unit
) {
//    Scaffold(
//        containerColor =  MaterialTheme.colorScheme.background
//    ) { innerPadding ->
        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
              .background(MaterialTheme.colorScheme.background)
        ) {
            val (topContent, skipText, continueButton) = createRefs()

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.constrainAs(topContent) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Splitting Bills, Made Simple & Fair",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(32.dp))

                SplitPieChartIcon()

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Split Equally",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Perfect for when everyone shares the same.\nThe app does the math for you.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }

            TextButton(
                onClick = onSkipClick,
                modifier = Modifier.constrainAs(skipText) {
                    bottom.linkTo(continueButton.top, margin = 12.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            ) {
                Text(text = "Skip", color = MaterialTheme.colorScheme.primary,  fontWeight = FontWeight.Bold,)
            }

            Button(
                onClick = onContinueClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
                    .constrainAs(continueButton) {
                        bottom.linkTo(parent.bottom, margin = 24.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "Continue",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
//}

@Composable
fun SplitPieChartIcon() {
    Box(
        modifier = Modifier
            .size(200.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SplitPieGreen,
                        SplitPieWhite
                    ),
                    radius = 300f
                ),
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.split_pie_chart),
            contentDescription = null,
            modifier = Modifier.size(120.dp)
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Split Equally Onboarding"
)
@Composable
fun PreviewSplitEquallyOnboardingScreen() {
    SplitEquallyOnboardingScreen(
        onContinueClick = {},
        onSkipClick = {}
    )
}
