package com.hazalakkaya.eventfriend.feature.event

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.core.util.GlobalEventManager
import com.hazalakkaya.eventfriend.domain.usecase.CreateEventUseCase
import com.hazalakkaya.eventfriend.feature.register.InterestItem
import com.hazalakkaya.eventfriend.feature.register.InterestProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class CreateEventUiState(
    val comment: String = "",
    val selectedCategory: InterestItem? = null,
    val selectedDate: LocalDate? = null,
    val selectedTime: LocalTime? = null,
    val selectedLocation: String = "",
    val categories: List<InterestItem> = InterestProvider.allInterests,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    // Dialog visibility states
    val showDatePicker: Boolean = false,
    val showTimePicker: Boolean = false,
    val showLocationPicker: Boolean = false
) {
    val formattedDate: String
        get() = selectedDate?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: ""

    val formattedTime: String
        get() = selectedTime?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: ""
}

@HiltViewModel
class CreateEventViewModel @Inject constructor(
    private val createEventUseCase: CreateEventUseCase,
    private val globalEventManager: GlobalEventManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateEventUiState())
    val uiState: StateFlow<CreateEventUiState> = _uiState.asStateFlow()

    fun updateComment(comment: String) {
        _uiState.update { it.copy(comment = comment, error = null) }
    }

    fun selectCategory(category: InterestItem) {
        _uiState.update { it.copy(selectedCategory = category, error = null) }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date, showDatePicker = false, error = null) }
    }

    fun selectTime(time: LocalTime) {
        _uiState.update { it.copy(selectedTime = time, showTimePicker = false, error = null) }
    }

    fun selectLocation(location: String) {
        _uiState.update { it.copy(selectedLocation = location, showLocationPicker = false, error = null) }
    }

    fun showDatePicker() {
        _uiState.update { it.copy(showDatePicker = true) }
    }

    fun hideDatePicker() {
        _uiState.update { it.copy(showDatePicker = false) }
    }

    fun showTimePicker() {
        _uiState.update { it.copy(showTimePicker = true) }
    }

    fun hideTimePicker() {
        _uiState.update { it.copy(showTimePicker = false) }
    }

    fun showLocationPicker() {
        _uiState.update { it.copy(showLocationPicker = true) }
    }

    fun hideLocationPicker() {
        _uiState.update { it.copy(showLocationPicker = false) }
    }

    fun createEvent() {
        val currentState = _uiState.value

        // Validation
        if (currentState.comment.isBlank()) {
            _uiState.update { it.copy(error = "Açıklama gerekli") }
            return
        }
        if (currentState.selectedCategory == null) {
            _uiState.update { it.copy(error = "Kategori seçiniz") }
            return
        }
        if (currentState.selectedDate == null) {
            _uiState.update { it.copy(error = "Tarih seçiniz") }
            return
        }
        if (currentState.selectedTime == null) {
            _uiState.update { it.copy(error = "Saat seçiniz") }
            return
        }
        if (currentState.selectedLocation.isBlank()) {
            _uiState.update { it.copy(error = "Konum seçiniz") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

            createEventUseCase(
                title = currentState.selectedCategory.title,
                description = currentState.comment,
                category = currentState.selectedCategory.id,
                eventDate = currentState.selectedDate.format(dateFormatter),
                eventTime = currentState.selectedTime.format(timeFormatter),
                location = currentState.selectedLocation,
                maxParticipants = null
            )
                .onSuccess {
                    viewModelScope.launch {
                        globalEventManager.triggerRefresh()
                    }
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Etkinlik oluşturulamadı"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetState() {
        _uiState.value = CreateEventUiState()
    }
}