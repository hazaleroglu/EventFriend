package com.hazalakkaya.eventfriend.domain.model

// User Domain Models
data class User(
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

data class PublicUser(
    val id: String,
    val fullName: String,
    val username: String,
    val avatarUrl: String?,
    val createdAt: String,
    val interests: List<String>
)