package com.hazalakkaya.eventfriend.domain.repository

import com.hazalakkaya.eventfriend.domain.model.PublicUser
import com.hazalakkaya.eventfriend.domain.model.User

interface UserRepository {
    suspend fun getCurrentUser(): Result<User>
    suspend fun getPublicProfile(username: String): Result<PublicUser>
    suspend fun updateProfile(
        fullName: String? = null,
        username: String? = null,
        email: String? = null,
        birthday: String? = null,
        phoneNumber: String? = null,
        interests: List<String>? = null
    ): Result<User>
}