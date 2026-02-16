package com.hazalakkaya.eventfriend.data.repository

import com.hazalakkaya.eventfriend.data.mapper.toDomain
import com.hazalakkaya.eventfriend.data.remote.api.ApiService
import com.hazalakkaya.eventfriend.data.remote.dto.UpdateUserRequestDto
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.Page
import com.hazalakkaya.eventfriend.domain.model.PublicUser
import com.hazalakkaya.eventfriend.domain.model.User
import com.hazalakkaya.eventfriend.domain.repository.UserRepository
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val api: ApiService
) : UserRepository {

    override suspend fun getCurrentUser(): Result<User> = safeApiCall {
        val response = api.getCurrentUser()
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain()
        } else {
            throw Exception(body?.message ?: "Failed to get user")
        }
    }

    override suspend fun getPublicProfile(username: String): Result<PublicUser> = safeApiCall {
        val response = api.getPublicProfile(username)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain()
        } else {
            throw Exception(body?.message ?: "User not found")
        }
    }

    override suspend fun updateProfile(
        fullName: String?,
        username: String?,
        email: String?,
        birthday: String?,
        phoneNumber: String?,
        interests: List<String>?
    ): Result<User> = safeApiCall {
        val request =
            UpdateUserRequestDto(fullName, username, email, birthday, phoneNumber, interests)
        val response = api.updateCurrentUser(request)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain()
        } else {
            throw Exception(body?.message ?: "Failed to update profile")
        }
    }

    override suspend fun updateAvatarUrl(avatarUrl: String): Result<User> = safeApiCall {
        val request = UpdateUserRequestDto(avatarUrl = avatarUrl)
        val response = api.updateCurrentUser(request)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain()
        } else {
            throw Exception(body?.message ?: "Failed to update avatar")
        }
    }

    override suspend fun uploadAvatar(file: File): Result<User> = safeApiCall {
        val requestBody = file.asRequestBody("image/*".toMediaType())
        val part = MultipartBody.Part.createFormData("file", file.name, requestBody)
        val response = api.uploadAvatar(part)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain()
        } else {
            throw Exception(body?.message ?: "Failed to upload avatar")
        }
    }

    override suspend fun getMyCreatedEvents(page: Int, size: Int): Result<Page<Event>> = safeApiCall {
        val response = api.getMyCreatedEvents(page, size)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain { it.toDomain() }
        } else {
            throw Exception(body?.message ?: "Failed to get created events")
        }
    }

    override suspend fun getMyJoinedEvents(page: Int, size: Int): Result<Page<Event>> = safeApiCall {
        val response = api.getMyJoinedEvents(page, size)
        val body = response.body()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain { it.toDomain() }
        } else {
            throw Exception(body?.message ?: "Failed to get joined events")
        }
    }

    private inline fun <T> safeApiCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: Exception) {
        Result.failure(e)
    }
}
