package com.sabrina.shipnext.feature.profile.presentation

sealed interface ProfileIntent {
    data object LoadProfileData : ProfileIntent
    data object Logout : ProfileIntent
    data class CreateCargo(
        val fromLocation: String,
        val toLocation: String,
        val weight: Double,
        val volume: Double,
        val transportType: String,
        val price: Double,
    ): ProfileIntent
    data object ResetPublishState : ProfileIntent
}