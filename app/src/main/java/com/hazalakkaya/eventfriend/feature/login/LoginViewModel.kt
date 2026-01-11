package com.hazalakkaya.eventfriend.feature.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.core.util.DataStoreManager
import com.hazalakkaya.eventfriend.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        loadSavedCredentials()
    }

    private fun loadSavedCredentials() {
        viewModelScope.launch {
            val isRememberMeChecked = dataStoreManager.getRememberMeCheckboxStatus()
            if (isRememberMeChecked) {
                val savedEmail = dataStoreManager.getRememberedEmail()
                val savedPassword = dataStoreManager.getRememberedPassword()
                _uiState.update {
                    it.copy(
                        email = savedEmail ?: "",
                        password = savedPassword ?: "",
                        rememberMe = true
                    )
                }
            }
        }
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun updatePassword(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun updateRememberMe(rememberMe: Boolean) {
        _uiState.update { it.copy(rememberMe = rememberMe) }
    }

    fun login() {
        val currentState = _uiState.value

        if (currentState.email.isBlank()) {
            _uiState.update { it.copy(error = "E-posta adresi gerekli") }
            return
        }
        if (currentState.password.isBlank()) {
            _uiState.update { it.copy(error = "Şifre gerekli") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            loginUseCase(currentState.email, currentState.password)
                .onSuccess {
                    // Save credentials if remember me is checked
                    if (currentState.rememberMe) {
                        dataStoreManager.saveRememberMeCheckboxStatus(true)
                        dataStoreManager.saveRememberedEmail(currentState.email)
                        dataStoreManager.saveRememberedPassword(currentState.password)
                    } else {
                        // Clear saved credentials if remember me is unchecked
                        dataStoreManager.saveRememberMeCheckboxStatus(false)
                        dataStoreManager.clearRememberedEmail()
                        dataStoreManager.clearRememberedPassword()
                    }

                    // Check if user has selected interests
                    val hasInterests = dataStoreManager.hasSelectedInterests()

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            hasSelectedInterests = hasInterests
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Giriş başarısız"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetState() {
        _uiState.value = LoginUiState()
    }
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val hasSelectedInterests: Boolean = false,
    val error: String? = null
)