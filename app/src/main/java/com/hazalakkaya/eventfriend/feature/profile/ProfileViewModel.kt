package com.hazalakkaya.eventfriend.feature.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.core.ui.theme.ThemeMode
import com.hazalakkaya.eventfriend.core.util.DataStoreManager
import com.hazalakkaya.eventfriend.core.util.GlobalEventManager
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.usecase.GetCurrentUserUseCase
import com.hazalakkaya.eventfriend.domain.usecase.GetMyCreatedEventsUseCase
import com.hazalakkaya.eventfriend.domain.usecase.GetMyJoinedEventsUseCase
import com.hazalakkaya.eventfriend.domain.usecase.LogoutUseCase
import com.hazalakkaya.eventfriend.domain.usecase.UploadProfilePhotoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class ProfileUiState(
    val username: String = "",
    val fullName: String = "",
    val avatarUrl: String = "",
    val interests: List<String> = emptyList(),
    val selectedTab: Int = 0,
    val createdEvents: List<Event> = emptyList(),
    val joinedEvents: List<Event> = emptyList(),
    val isLoading: Boolean = false,
    val isLoggedOut: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dataStoreManager: DataStoreManager,
    private val globalEventManager: GlobalEventManager,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getMyCreatedEventsUseCase: GetMyCreatedEventsUseCase,
    private val getMyJoinedEventsUseCase: GetMyJoinedEventsUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val uploadProfilePhotoUseCase: UploadProfilePhotoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val themeMode: StateFlow<ThemeMode> = dataStoreManager.getThemeMode()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemeMode.SYSTEM
        )

    init {
        loadProfileData()
        observeRefreshEvents()
    }

    private fun observeRefreshEvents() {
        viewModelScope.launch {
            globalEventManager.refreshEvents.collect {
                loadProfileData()
            }
        }
    }

    fun loadProfileData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            // Load user info
            getCurrentUserUseCase()
                .onSuccess { user ->
                    _uiState.update {
                        it.copy(
                            username = user.username,
                            fullName = user.fullName ?: user.username,
                            avatarUrl = user.avatarUrl ?: "https://ui-avatars.com/api/?name=${user.username}&background=7C3AED&color=fff",
                            interests = user.interests
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }

            // Load created events
            getMyCreatedEventsUseCase()
                .onSuccess { page ->
                    _uiState.update { it.copy(createdEvents = page.content) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }

            // Load joined events
            getMyJoinedEventsUseCase()
                .onSuccess { page ->
                    _uiState.update { it.copy(joinedEvents = page.content) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun selectTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedTab = tabIndex) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            dataStoreManager.setThemeMode(mode)
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
                .onSuccess {
                    _uiState.update { it.copy(isLoggedOut = true) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
        }
    }

    fun uploadProfilePhoto(photoUri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Convert content:// URI to a temp file
                val inputStream = context.contentResolver.openInputStream(photoUri)
                    ?: throw Exception("Cannot open photo file")
                val tempFile = File(context.cacheDir, "avatar_${System.currentTimeMillis()}.jpg")
                tempFile.outputStream().use { output -> inputStream.copyTo(output) }
                inputStream.close()

                uploadProfilePhotoUseCase(tempFile)
                    .onSuccess { user ->
                        _uiState.update {
                            it.copy(
                                avatarUrl = user.avatarUrl ?: "https://ui-avatars.com/api/?name=${user.username}&background=7C3AED&color=fff",
                                isLoading = false
                            )
                        }
                        // Trigger refresh to update feed and other screens with new avatar
                        globalEventManager.triggerRefresh()
                    }
                    .onFailure { e ->
                        _uiState.update { it.copy(error = e.message, isLoading = false) }
                    }

                // Clean up temp file
                tempFile.delete()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }
}