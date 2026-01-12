package com.hazalakkaya.eventfriend.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.core.util.GlobalEventManager
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.usecase.GetFeedUseCase
import com.hazalakkaya.eventfriend.domain.usecase.JoinEventUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getFeedUseCase: GetFeedUseCase,
    private val joinEventUseCase: JoinEventUseCase,
    private val globalEventManager: GlobalEventManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        loadFeed()
        observeRefreshEvents()
    }

    private fun observeRefreshEvents() {
        viewModelScope.launch {
            globalEventManager.refreshEvents.collect {
                loadFeed()
            }
        }
    }

    fun loadFeed() {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getFeedUseCase(page = 0)
                .onSuccess { page ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            events = page.content
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load feed"
                        )
                    }
                }
        }
    }

    fun joinEvent(eventId: String) {
        viewModelScope.launch {
            joinEventUseCase(eventId)
                .onSuccess {
                    // Update the list or show success message
                    // For now, simpler to just reload feed to get fresh state (if backend updates participation count)
                    loadFeed()
                }
                .onFailure { e ->
                    // Handle error (e.g. show toast event in UI)
                }
        }
    }
}

data class FeedUiState(
    val isLoading: Boolean = false,
    val events: List<Event> = emptyList(),
    val error: String? = null
)