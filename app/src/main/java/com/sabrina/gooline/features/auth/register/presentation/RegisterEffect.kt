package com.sabrina.gooline.features.auth.register.presentation

sealed interface RegisterEffect {
    object NavigateToHome : RegisterEffect
}