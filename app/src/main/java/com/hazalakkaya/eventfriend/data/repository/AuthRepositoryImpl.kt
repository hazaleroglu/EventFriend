package com.hazalakkaya.eventfriend.data.repository

import com.hazalakkaya.eventfriend.core.util.TokenManager
import com.hazalakkaya.eventfriend.data.mapper.toDomain
import com.hazalakkaya.eventfriend.data.remote.api.ApiService
import com.hazalakkaya.eventfriend.data.remote.dto.ForgotPasswordRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.LoginRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.RegisterRequestDto
import com.hazalakkaya.eventfriend.data.remote.dto.TokenRefreshRequestDto
import com.hazalakkaya.eventfriend.domain.model.AuthResult
import com.hazalakkaya.eventfriend.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun register(
        fullName: String,
        username: String,
        email: String,
        password: String,
        birthday: String?,
        phoneNumber: String?,
        interests: List<String>?
    ): Result<AuthResult> = safeApiCall {
        val request = RegisterRequestDto(
            fullName,
            username,
            email,
            password,
            birthday,
            phoneNumber,
            interests
        )
        val response = api.register(request)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            val authResult = body.data.toDomain()
            tokenManager.saveTokens(authResult.accessToken, authResult.refreshToken, authResult.user.id)
            authResult
        } else {
            val errorMessage = body?.message ?: parseErrorMessage(response.errorBody()?.string()) ?: "Registration failed"
            throw Exception(errorMessage)
        }
    }

    override suspend fun login(identifier: String, password: String): Result<AuthResult> = safeApiCall {
        val request = LoginRequestDto(identifier, password)
        val response = api.login(request)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            val authResult = body.data.toDomain()
            tokenManager.saveTokens(authResult.accessToken, authResult.refreshToken, authResult.user.id)
            authResult
        } else {
            val errorMessage = body?.message ?: parseErrorMessage(response.errorBody()?.string()) ?: "Login failed"
            throw Exception(errorMessage)
        }
    }

    private fun parseErrorMessage(errorBody: String?): String? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            // Backend error format: {"status":401,"error":"...","message":"...","timestamp":"...","path":"..."}
            val regex = """"message"\s*:\s*"([^"]+)"""".toRegex()
            regex.find(errorBody)?.groupValues?.getOrNull(1)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun refreshToken(): Result<String> = safeApiCall {
        val refreshToken = tokenManager.getRefreshTokenSync()
        val request = TokenRefreshRequestDto(refreshToken)
        val response = api.refreshToken(request)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            val newAccessToken = body.data.accessToken
            tokenManager.updateAccessToken(newAccessToken)
            newAccessToken
        } else {
            val errorMessage = body?.message ?: parseErrorMessage(response.errorBody()?.string()) ?: "Token refresh failed"
            throw Exception(errorMessage)
        }
    }

    override suspend fun logout(): Result<Unit> = safeApiCall {
        api.logout()
        tokenManager.clearTokens()
    }

    override fun isLoggedIn(): Flow<Boolean> = tokenManager.isLoggedIn

    private inline fun <T> safeApiCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun forgotPassword(email: String): Result<Unit> = safeApiCall {
        val request = ForgotPasswordRequestDto(email)
        val response = api.forgotPassword(request)
        val body = response.body()

        if (response.isSuccessful && body?.success == true) {
            Unit
        } else {
            val errorMessage = body?.message ?: parseErrorMessage(response.errorBody()?.string()) ?: "Şifre sıfırlama isteği başarısız"
            throw Exception(errorMessage)
        }
    }
}