package com.sabrina.gooline.features.auth.forgotpassword.presentation.forgotpasswordotp

import com.sabrina.gooline.features.auth.forgotpassword.presentation.forgotpassword.ForgotPasswordEffect

sealed interface ForgotPasswordOtpEffect {
    data object NavigateToResetPassword : ForgotPasswordOtpEffect
    data class ShowMessage(
        val message: String
    ) : ForgotPasswordOtpEffect

}