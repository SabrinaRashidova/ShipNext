package com.sabrina.shipnext.feature.profile.domain.model

data class ProfileOverview(
    val userName: String,
    val userRole: String,
    val userRating: Double,
    val balance: Double,
    val myCargoCount: Int
)
