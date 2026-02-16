package com.hazalakkaya.eventfriend.feature.interests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.core.util.DataStoreManager
import com.hazalakkaya.eventfriend.domain.usecase.UpdateProfileUseCase
import com.hazalakkaya.eventfriend.feature.register.InterestCategory
import com.hazalakkaya.eventfriend.feature.register.InterestItem
import com.hazalakkaya.eventfriend.feature.register.InterestProvider
import com.hazalakkaya.eventfriend.feature.register.MIN_INTERESTS_REQUIRED
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InterestsSelectionUiState(
    val allInterests: List<InterestItem> = emptyList(),
    val selectedInterestIds: Set<String> = emptySet(),
    val selectedTab: InterestCategory = InterestCategory.SPORTIVE,
    val hasError: Boolean = false,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false
)

@HiltViewModel
class InterestsSelectionViewModel @Inject constructor(
    private val dataStoreManager: DataStoreManager,
    private val updateProfileUseCase: UpdateProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InterestsSelectionUiState())
    val uiState: StateFlow<InterestsSelectionUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(allInterests = InterestProvider.allInterests) }
    }

    fun selectTab(category: InterestCategory) {
        _uiState.update { it.copy(selectedTab = category) }
    }

    fun toggleInterest(interestId: String) {
        _uiState.update { currentState ->
            val currentIds = currentState.selectedInterestIds.toMutableSet()
            if (interestId in currentIds) {
                currentIds.remove(interestId)
            } else {
                currentIds.add(interestId)
            }
            currentState.copy(
                selectedInterestIds = currentIds,
                hasError = false
            )
        }
    }

    fun saveInterests() {
        val currentState = _uiState.value

        if (currentState.selectedInterestIds.size < MIN_INTERESTS_REQUIRED) {
            _uiState.update { it.copy(hasError = true) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            updateProfileUseCase(interests = currentState.selectedInterestIds.toList())
                .onSuccess {
                    dataStoreManager.setHasSelectedInterests(true)
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                .onFailure { e ->
                    println("DEBUG: saveInterests FAILED: ${e.message}")
                    _uiState.update { it.copy(isLoading = false, hasError = true) }
                }
        }
    }

    fun resetState() {
        _uiState.value = InterestsSelectionUiState(allInterests = InterestProvider.allInterests)
    }
}

