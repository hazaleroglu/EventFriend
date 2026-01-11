package com.hazalakkaya.eventfriend.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.core.ui.theme.ThemeMode
import com.hazalakkaya.eventfriend.core.util.DataStoreManager
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.model.EventOwner
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val username: String = "Doğa Akkaya",
    val avatarUrl: String = "https://ui-avatars.com/api/?name=Doga+Akkaya&background=FF7C3AED&color=fff",
    val selectedTab: Int = 0,
    val createdEvents: List<Event> = emptyList(),
    val joinedEvents: List<Event> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val dataStoreManager: DataStoreManager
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
        loadMockData()
    }

    private fun loadMockData() {
        // Mock data for demonstration
        val createdEvents = listOf(
            Event(
                id = "1",
                title = "Tenis oynamak istiyorum. Bana eşlik eder misin?",
                description = null,
                category = "Tenis",
                eventDate = "23.12.2024",
                eventTime = "10:00 - 11:00",
                location = "Caddebostan Sahil",
                maxParticipants = 2,
                participantCount = 1,
                createdAt = "23.12.2024",
                owner = EventOwner("1", "dogakkaya", "Doğa Akkaya")
            )
        )

        val joinedEvents = listOf(
            Event(
                id = "2",
                title = "Tenis oynamak istiyorum. Bana eşlik eder misin?",
                description = null,
                category = "Tenis",
                eventDate = "23.12.2024",
                eventTime = "10:00 - 11:00",
                location = "Caddebostan Sahil",
                maxParticipants = 2,
                participantCount = 1,
                createdAt = "23.12.2024",
                owner = EventOwner("2", "tahaaltinisik", "Taha Altınışık")
            )
        )

        _uiState.update {
            it.copy(
                createdEvents = createdEvents,
                joinedEvents = joinedEvents
            )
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
}