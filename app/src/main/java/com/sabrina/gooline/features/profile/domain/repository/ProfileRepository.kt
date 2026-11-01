package com.sabrina.gooline.features.profile.domain.repository

import com.sabrina.gooline.features.profile.domain.model.CreateCargoRequest
import com.sabrina.gooline.features.profile.domain.model.ProfileOverview

interface ProfileRepository {
    suspend fun getProfileOverview(): Result<ProfileOverview>
    suspend fun createCategory(request: CreateCargoRequest): Result<Unit>
}