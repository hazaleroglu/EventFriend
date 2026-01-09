package com.hazalakkaya.eventfriend.domain.repository

import com.hazalakkaya.eventfriend.domain.model.AuthResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun register(
        fullName: String,
        username: String,
        email: String,
        password: String,
        birthday: String? = null,
        phoneNumber: String? = null,
        interests: List<String>? = null
    ): Result<AuthResult>

    suspend fun login(identifier: String, password: String): Result<AuthResult>
    suspend fun refreshToken(): Result<String>
    suspend fun logout(): Result<Unit>
    suspend fun forgotPassword(email: String): Result<Unit>
    fun isLoggedIn(): Flow<Boolean>
}