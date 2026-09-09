package com.sabrina.gooline.features.auth.domain

sealed interface AuthError {
    data object InvalidCredentials : AuthError
    data object UserAlreadyExists : AuthError
    data object InvalidPhone : AuthError
    data object WeakPassword : AuthError
    data object Network : AuthError
    data object TooManyRequests : AuthError
    data object Unknown : AuthError
}