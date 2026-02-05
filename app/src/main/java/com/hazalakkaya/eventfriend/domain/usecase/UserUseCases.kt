package com.hazalakkaya.eventfriend.domain.usecase

import android.net.Uri
import com.hazalakkaya.eventfriend.domain.model.PublicUser
import com.hazalakkaya.eventfriend.domain.model.User
import com.hazalakkaya.eventfriend.domain.repository.UserRepository
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): Result<User> = userRepository.getCurrentUser()
}

class GetPublicProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(username: String): Result<PublicUser> = userRepository.getPublicProfile(username)
}

class UpdateProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        fullName: String? = null,
        username: String? = null,
        email: String? = null,
        birthday: String? = null,
        phoneNumber: String? = null,
        interests: List<String>? = null
    ): Result<User> = userRepository.updateProfile(fullName, username, email, birthday, phoneNumber, interests)
}

class UploadProfilePhotoUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(photoUri: Uri): Result<User> = userRepository.uploadProfilePhoto(photoUri)
}

class GetMyCreatedEventsUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(page: Int = 0, size: Int = 20) = userRepository.getMyCreatedEvents(page, size)
}

class GetMyJoinedEventsUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(page: Int = 0, size: Int = 20) = userRepository.getMyJoinedEvents(page, size)
}
