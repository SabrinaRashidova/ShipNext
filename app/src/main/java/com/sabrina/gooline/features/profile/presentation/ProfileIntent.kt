package com.sabrina.gooline.features.profile.presentation

sealed interface ProfileIntent {
    data object LoadProfileData : ProfileIntent
    data class CreateCargo(
        val fromLocation: String,
        val toLocation: String,
        val weight: String,
        val volume: String,
        val transportType: String,
        val price: String,
    ): ProfileIntent
    data object ResetPublishState : ProfileIntent
}