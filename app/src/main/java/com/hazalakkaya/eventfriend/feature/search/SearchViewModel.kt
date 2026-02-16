package com.hazalakkaya.eventfriend.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.domain.model.Event
import com.hazalakkaya.eventfriend.domain.usecase.GetEventsUseCase
import com.hazalakkaya.eventfriend.domain.usecase.SearchEventsUseCase
import com.hazalakkaya.eventfriend.feature.register.InterestCategory
import com.hazalakkaya.eventfriend.feature.register.InterestItem
import com.hazalakkaya.eventfriend.feature.register.InterestProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val selectedTab: InterestCategory = InterestCategory.SPORTIVE,
    val selectedCategoryId: String? = null,
    val events: List<Event> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val currentTabInterests: List<InterestItem>
        get() = InterestProvider.getByCategory(selectedTab)
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchEventsUseCase: SearchEventsUseCase,
    private val getEventsUseCase: GetEventsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }

        // Debounce: cancel previous search and wait 400ms
        searchJob?.cancel()

        if (query.length >= 3) {
            searchJob = viewModelScope.launch {
                delay(400)
                performTextSearch(query)
            }
        } else if (query.isEmpty()) {
            // If query is cleared, show category results or clear
            val categoryId = _uiState.value.selectedCategoryId
            if (categoryId != null) {
                performCategorySearch(categoryId)
            } else {
                _uiState.update { it.copy(events = emptyList(), error = null) }
            }
        }
    }

    fun clearQuery() {
        _uiState.update { it.copy(query = "") }
        searchJob?.cancel()
        val categoryId = _uiState.value.selectedCategoryId
        if (categoryId != null) {
            performCategorySearch(categoryId)
        } else {
            _uiState.update { it.copy(events = emptyList(), error = null) }
        }
    }

    fun selectTab(tab: InterestCategory) {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                selectedTab = tab,
                selectedCategoryId = null,
                query = "",
                events = emptyList(),
                error = null
            )
        }
    }

    fun selectCategory(interestItem: InterestItem) {
        val newCategoryId = if (_uiState.value.selectedCategoryId == interestItem.id) {
            null // Toggle off
        } else {
            interestItem.id
        }
        _uiState.update { it.copy(selectedCategoryId = newCategoryId) }

        if (newCategoryId != null) {
            // Get the title for the API (e.g. "Futbol", "Tenis")
            performCategorySearch(newCategoryId)
        } else {
            // Deselected — if there's a text query, search by that, otherwise clear
            val query = _uiState.value.query
            if (query.length >= 3) {
                performTextSearch(query)
            } else {
                _uiState.update { it.copy(events = emptyList(), error = null) }
            }
        }
    }

    private fun performTextSearch(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val category = _uiState.value.selectedCategoryId
            searchEventsUseCase(query = query, category = category)
                .onSuccess { page ->
                    _uiState.update { it.copy(events = page.content, isLoading = false) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(events = emptyList(), isLoading = false, error = e.message) }
                }
        }
    }

    private fun performCategorySearch(categoryId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val query = _uiState.value.query
            if (query.length >= 3) {
                // Text + category search
                searchEventsUseCase(query = query, category = categoryId)
                    .onSuccess { page ->
                        _uiState.update { it.copy(events = page.content, isLoading = false) }
                    }
                    .onFailure { e ->
                        _uiState.update { it.copy(events = emptyList(), isLoading = false, error = e.message) }
                    }
            } else {
                // Category-only search via events listing
                getEventsUseCase(category = categoryId)
                    .onSuccess { page ->
                        _uiState.update { it.copy(events = page.content, isLoading = false) }
                    }
                    .onFailure { e ->
                        _uiState.update { it.copy(events = emptyList(), isLoading = false, error = e.message) }
                    }
            }
        }
    }
}