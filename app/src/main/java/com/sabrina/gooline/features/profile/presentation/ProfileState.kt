package com.sabrina.gooline.features.profile.presentation

data class ProfileState(
    val userName: String = "",
    val userRating: Double = 0.0,
    val userRole: String = "",
    val balance: String = "",
    val activeCargoCount: Int = 0,
    val isLoading: Boolean = false,
    val isPublishing: Boolean = false,
    val error: String? = null,
    val isCargoPublishedSuccess: Boolean = false,
    val isLoggedOut: Boolean = false
)
