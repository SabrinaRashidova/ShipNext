package com.sabrina.gooline.features.auth.login.domain

interface AuthRepository {
    suspend fun loginWithPhone(phone: String,password: String): Result<Unit>
    suspend fun logout(): Result<Unit>
    suspend fun isUserLoggedIn(): Boolean
}