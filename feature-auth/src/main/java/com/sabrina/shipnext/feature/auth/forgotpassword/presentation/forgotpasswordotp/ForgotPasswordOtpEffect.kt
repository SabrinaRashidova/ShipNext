package com.sabrina.shipnext.feature.auth.forgotpassword.presentation.forgotpasswordotp

sealed interface ForgotPasswordOtpEffect {
    data object NavigateToResetPassword : ForgotPasswordOtpEffect
    data class ShowMessage(
        val message: String
    ) : ForgotPasswordOtpEffect

}