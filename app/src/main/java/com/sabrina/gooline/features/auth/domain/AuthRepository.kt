package com.sabrina.gooline.features.auth.domain

interface AuthRepository {
    suspend fun loginWithPhone(phone: String, password: String, rememberMe: Boolean): Result<Unit>
    suspend fun registerWithPhone(name: String, phone: String, password: String): Result<Unit>
    suspend fun logout(): Result<Unit>
    suspend fun isUserLoggedIn(): Boolean
}