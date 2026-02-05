package com.hazalakkaya.eventfriend.data.repository

import android.content.Context
import android.net.Uri
import com.hazalakkaya.eventfriend.data.mapper.toDomain
import com.hazalakkaya.eventfriend.data.remote.api.ApiService
import com.hazalakkaya.eventfriend.data.remote.dto.UpdateUserRequestDto
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.Page
import com.hazalakkaya.eventfriend.domain.model.PublicUser
import com.hazalakkaya.eventfriend.domain.model.User
import com.hazalakkaya.eventfriend.domain.repository.UserRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val api: ApiService,
    @ApplicationContext private val context: Context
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

    override suspend fun uploadProfilePhoto(photoUri: Uri): Result<User> = safeApiCall {
        val inputStream = context.contentResolver.openInputStream(photoUri)
            ?: throw Exception("Cannot open photo file")

        val tempFile = File(context.cacheDir, "upload_photo_${System.currentTimeMillis()}.jpg")
        tempFile.outputStream().use { output ->
            inputStream.copyTo(output)
        }
        inputStream.close()

        val requestBody = tempFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("photo", tempFile.name, requestBody)

        val response = api.uploadProfilePhoto(part)
        val body = response.body()

        // Clean up temp file
        tempFile.delete()

        if (response.isSuccessful && body?.success == true && body.data != null) {
            body.data.toDomain()
        } else {
            throw Exception(body?.message ?: "Failed to upload photo")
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
