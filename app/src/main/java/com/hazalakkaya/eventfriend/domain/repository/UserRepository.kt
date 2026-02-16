package com.hazalakkaya.eventfriend.domain.repository

import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.Page
import com.hazalakkaya.eventfriend.domain.model.PublicUser
import com.hazalakkaya.eventfriend.domain.model.User
import java.io.File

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
    suspend fun updateAvatarUrl(avatarUrl: String): Result<User>
    suspend fun uploadAvatar(file: File): Result<User>
    suspend fun getMyCreatedEvents(page: Int = 0, size: Int = 20): Result<Page<Event>>
    suspend fun getMyJoinedEvents(page: Int = 0, size: Int = 20): Result<Page<Event>>
}