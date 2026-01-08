package com.hazalakkaya.eventfriend.domain.usecase

import com.hazalakkaya.eventfriend.domain.model.AuthResult
import com.hazalakkaya.eventfriend.domain.repository.AuthRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        fullName: String,
        username: String,
        email: String,
        password: String,
        birthday: String? = null,
        phoneNumber: String? = null,
        interests: List<String>? = null
    ): Result<AuthResult> {
        // Validation
        if (fullName.isBlank()) return Result.failure(IllegalArgumentException("Full name is required"))
        if (username.length < 3) return Result.failure(IllegalArgumentException("Username must be at least 3 characters"))
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) return Result.failure(IllegalArgumentException("Invalid email format"))
        if (password.length < 8) return Result.failure(IllegalArgumentException("Password must be at least 8 characters"))

        return authRepository.register(fullName, username, email, password, birthday, phoneNumber, interests)
    }
}

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthResult> {
        if (email.isBlank()) return Result.failure(IllegalArgumentException("Email is required"))
        if (password.isBlank()) return Result.failure(IllegalArgumentException("Password is required"))
        return authRepository.login(email, password)
    }
}

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> = authRepository.logout()
}

class IsLoggedInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<Boolean> = authRepository.isLoggedIn()
}

class ForgotPasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Result<Unit> {
        if (email.isBlank()) return Result.failure(IllegalArgumentException("E-posta adresi gerekli"))
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Result.failure(IllegalArgumentException("Geçersiz e-posta formatı"))
        }
        return authRepository.forgotPassword(email)
    }
}
