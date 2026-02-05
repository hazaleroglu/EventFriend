package com.hazalakkaya.eventfriend.domain.repository

import android.net.Uri
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.Page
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
    suspend fun uploadProfilePhoto(photoUri: Uri): Result<User>
    suspend fun getMyCreatedEvents(page: Int = 0, size: Int = 20): Result<Page<Event>>
    suspend fun getMyJoinedEvents(page: Int = 0, size: Int = 20): Result<Page<Event>>
}