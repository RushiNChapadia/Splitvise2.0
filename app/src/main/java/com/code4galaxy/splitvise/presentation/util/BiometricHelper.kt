//package com.code4galaxy.splitvise.presentation.util
//
//import android.content.Context
//import androidx.biometric.BiometricManager
//import androidx.biometric.BiometricPrompt
//import androidx.core.content.ContextCompat
//import androidx.fragment.app.FragmentActivity
//
//class BiometricHelper(
//    private val context: Context,
//    private val activity: FragmentActivity
//) {
//
//    fun canAuthenticate(): Boolean {
//        val manager = BiometricManager.from(context)
//        val result = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
//
//        return result == BiometricManager.BIOMETRIC_SUCCESS
//    }
//
//    fun authenticate(
//        onSuccess: () -> Unit,
//        onError: (String) -> Unit
//    ) {
//        val executor = ContextCompat.getMainExecutor(context)
//
//        val promptInfo = BiometricPrompt.PromptInfo.Builder()
//            .setTitle("Login with Fingerprint")
//            .setSubtitle("Authenticate to continue")
//            // ❗ When using BIOMETRIC_STRONG, you must use Device Credential OR remove this line
//            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
//            .build()
//
//        val biometricPrompt = BiometricPrompt(
//            activity,
//            executor,
//            object : BiometricPrompt.AuthenticationCallback() {
//
//                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
//                    onSuccess()
//                }
//
//                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
//                    onError(errString.toString())
//                }
//
//                override fun onAuthenticationFailed() {
//                    onError("Authentication failed")
//                }
//            }
//        )
//
//        biometricPrompt.authenticate(promptInfo)
//    }
//}


package com.code4galaxy.splitvise.presentation.util

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class BiometricHelper(private val context: Context) {

    fun canAuthenticate(): Boolean {
        return androidx.biometric.BiometricManager
            .from(context)
            .canAuthenticate(
                androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
                        or androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
            ) == androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS
    }

    fun showBiometricPrompt(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onFailure: () -> Unit = {},
        onError: (errorCode: Int, errorMsg: String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)

        val callback = object : BiometricPrompt.AuthenticationCallback() {

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onFailure()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                onError(errorCode, errString.toString())
            }
        }

        val prompt = BiometricPrompt(activity, executor, callback)

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock SplitBuddy")
            .setSubtitle("Use your fingerprint to continue")
            .setNegativeButtonText("Cancel")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
            )
            .build()

        prompt.authenticate(promptInfo)
    }
}
