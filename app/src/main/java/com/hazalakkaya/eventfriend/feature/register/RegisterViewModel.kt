package com.hazalakkaya.eventfriend.feature.register

import android.net.Uri

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun updateFullName(fullName: String) {
        _uiState.update { it.copy(fullName = fullName, error = null) }
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun updateUsername(username: String) {
        _uiState.update { it.copy(username = username, error = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun updateConfirmPassword(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, error = null) }
    }

    fun updateProfilePhoto(uri: Uri?) {
        _uiState.update { it.copy(profilePhotoUri = uri, error = null) }
    }

    fun register() {
        val currentState = _uiState.value

        // Local validation
        if (currentState.fullName.isBlank()) {
            _uiState.update { it.copy(error = "Ad Soyad gerekli") }
            return
        }
        if (currentState.email.isBlank()) {
            _uiState.update { it.copy(error = "E-posta adresi gerekli") }
            return
        }
        if (currentState.username.isBlank()) {
            _uiState.update { it.copy(error = "Kullanıcı adı gerekli") }
            return
        }
        if (currentState.password.isBlank()) {
            _uiState.update { it.copy(error = "Şifre gerekli") }
            return
        }
        if (currentState.password != currentState.confirmPassword) {
            _uiState.update { it.copy(error = "Şifreler eşleşmiyor") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            registerUseCase(
                fullName = currentState.fullName,
                username = currentState.username,
                email = currentState.email,
                password = currentState.password
            )
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Kayıt başarısız"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetState() {
        _uiState.value = RegisterUiState()
    }
}

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val profilePhotoUri: Uri? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)