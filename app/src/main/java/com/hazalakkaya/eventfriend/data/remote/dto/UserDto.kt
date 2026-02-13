package com.hazalakkaya.eventfriend.data.remote.dto

// ==================== User ====================
data class UserResponseDto(
    val id: String,
    val fullName: String,
    val username: String,
    val email: String,
    val avatarUrl: String?,
    val birthday: String?,
    val phoneNumber: String?,
    val createdAt: String,
    val interests: List<String>
)

data class PublicUserResponseDto(
    val id: String,
    val fullName: String,
    val username: String,
    val avatarUrl: String?,
    val createdAt: String,
    val interests: List<String>
)

data class UpdateUserRequestDto(
    val fullName: String? = null,
    val username: String? = null,
    val email: String? = null,
    val birthday: String? = null,
    val phoneNumber: String? = null,
    val interests: List<String>? = null,
    val avatarUrl: String? = null
)