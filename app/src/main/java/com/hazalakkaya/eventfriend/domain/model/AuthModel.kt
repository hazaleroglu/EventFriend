package com.hazalakkaya.eventfriend.domain.model

// Auth Domain Models
data class AuthResult(
    val user: User,
    val accessToken: String,
    val refreshToken: String?,
    val expiresIn: Long
)