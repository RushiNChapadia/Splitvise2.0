package com.code4galaxy.splitvise.presentation.view.feature.splash

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.code4galaxy.splitvise.R
import com.code4galaxy.splitvise.presentation.util.findActivity
import com.code4galaxy.splitvise.presentation.view.theme.PrimaryGreen100
import com.code4galaxy.splitvise.presentation.viewmodel.SplashViewModel
import kotlinx.coroutines.delay
import androidx.biometric.BiometricPrompt


/**
 * A composable function that displays the splash screen of the application.
 *
 * This screen shows the app logo and name. It observes the user's login status and
 * onboarding completion status from the [SplashViewModel] to decide the next navigation target.
 * After a short delay, it navigates to the appropriate screen:
 * - Onboarding screen if the user has not completed it.
 * - Main application screen if the user is logged in and has completed onboarding.
 * - Authentication screen if the user is not logged in but has completed onboarding.
 *
 * @param onNavigateToMain A lambda function to be invoked to navigate to the main part of the app.
 * @param onNavigateToAuth A lambda function to be invoked to navigate to the authentication flow.
 * @param onNavigateToOnboarding A lambda function to be invoked to navigate to the onboarding flow.
 * @param viewModel An instance of [SplashViewModel] used to check user status, injected by Hilt.
 */
@Composable
fun SplashScreen(
    activity: FragmentActivity,
    onNavigateToMain: () -> Unit,
    onNavigateToAuth: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsState()
    val isOnboardingCompleted by viewModel.isOnboardingCompleted.collectAsState(false)
    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context.findActivity()
    val securePrefs = com.code4galaxy.splitvise.data.local.SecurePrefs(context)
    val biometricHelper = com.code4galaxy.splitvise.presentation.util.BiometricHelper(context)


//    LaunchedEffect(isUserLoggedIn) {
//        if (isUserLoggedIn != null) {
//            delay(1000)
//            if (isOnboardingCompleted == false) {
//                onNavigateToOnboarding()
//            } else {
//                if (isUserLoggedIn == true) {
//                    onNavigateToMain()
//                } else {
//                    onNavigateToAuth()
//                }
//            }
//        }
//    }

    LaunchedEffect(isUserLoggedIn) {

        if (isUserLoggedIn != null) {

            delay(1000)

            // 🔹 1. Onboarding check
            isOnboardingCompleted?.let {
                if (!it) {
                    onNavigateToOnboarding()
                    return@LaunchedEffect
                }
            }

            // 🔹 2. User not logged in → go to auth
            if (isUserLoggedIn == false) {
                onNavigateToAuth()
                return@LaunchedEffect
            }

            // 🔹 3. User IS logged in → biometric logic begins
            Log.d("BIO", "biometricEnabled = ${securePrefs.isBiometricEnabled()}")
            Log.d("BIO", "canAuthenticate = ${biometricHelper.canAuthenticate()}")
            Log.d("BIO", "activity = $activity")

            // 🔥 Biometric enabled?
            if (securePrefs.isBiometricEnabled()) {

                // 🔥 Device supports biometric + activity is valid?
                if (biometricHelper.canAuthenticate() && activity != null) {

                    Log.d("BIO", "Showing biometric prompt...")

                    biometricHelper.showBiometricPrompt(
                        activity = activity!!,
                        onSuccess = {
                            onNavigateToMain()
                        },
                        onFailure = {
                            // Stay on Splash if auth fails
                            Log.d("BIO", "Biometric failed")
                        },
                        onError = { errorCode, errMsg ->

                            Log.d("BIO", "Biometric error: $errMsg ($errorCode)")

                            // 🔥 If user cancelled or closed the dialog, go to Main
                            if (errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                                errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                                errorCode == BiometricPrompt.ERROR_CANCELED
                            ) {
                                onNavigateToMain()
                                return@showBiometricPrompt
                            }
                        }


                    )

                    // 🔥 VERY IMPORTANT: Stop automatic navigation
                    return@LaunchedEffect
                } else {
                    // Device doesn't support → go to main normally
                    onNavigateToMain()
                    return@LaunchedEffect
                }
            }

            // 🔹 Biometric NOT enabled → go directly
            onNavigateToMain()
            return@LaunchedEffect
        }
    }




    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.dimen_120_dp))
                    .clip(CircleShape)
                    .background(PrimaryGreen100),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_logo),
                    contentDescription = "App Logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(dimensionResource(R.dimen.dimen_64_dp))
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.app_name),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.split_smarter_together),
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

