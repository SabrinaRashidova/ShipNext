package com.sabrina.shipnext.features.active_orders.domain.repository

interface CargoIssueRepository {
    suspend fun reportCargoIssue(
        cargoId: String,
        reason: String,
        description: String? = null
    ): Result<Unit>
}