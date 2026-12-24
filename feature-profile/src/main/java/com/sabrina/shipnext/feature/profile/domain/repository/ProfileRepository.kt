package com.sabrina.shipnext.feature.profile.domain.repository

import com.sabrina.shipnext.feature.profile.domain.model.CreateCargoRequest
import com.sabrina.shipnext.feature.profile.domain.model.ProfileOverview

interface ProfileRepository {
    suspend fun getProfileOverview(): Result<ProfileOverview>
    suspend fun createCargo(request: CreateCargoRequest): Result<Unit>
}