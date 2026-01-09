package com.hazalakkaya.eventfriend.data.remote.dto

// ==================== Auth ====================
data class RegisterRequestDto(
    val fullName: String,
    val username: String,
    val email: String,
    val password: String,
    val birthday: String? = null,
    val phoneNumber: String? = null,
    val interests: List<String>? = null
)

data class LoginRequestDto(
    val identifier: String,
    val password: String
)

data class AuthResponseDto(
    val user: UserResponseDto,
    val accessToken: String,
    val refreshToken: String?,
    val tokenType: String,
    val expiresIn: Long
)

data class TokenRefreshRequestDto(
    val refreshToken: String? = null
)

data class TokenRefreshResponseDto(
    val accessToken: String,
    val tokenType: String,
    val expiresIn: Long
)

data class ForgotPasswordRequestDto(
    val email: String
)