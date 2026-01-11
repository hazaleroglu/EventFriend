package com.hazalakkaya.eventfriend.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.core.navigation.AppDestinations
import com.hazalakkaya.eventfriend.core.util.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val storeManager: DataStoreManager,
) : ViewModel() {
    private val _isRooted = MutableStateFlow(false)
    val isRooted = _isRooted.asStateFlow()

    val navigationDestination = flow {
        val shouldShowOnBoarding = storeManager.shouldOnBoardingVisible().first()
        val isRememberMeChecked = storeManager.getRememberMeCheckboxStatus()
        val hasSelectedInterests = storeManager.hasSelectedInterests()

        val destination = when {
            shouldShowOnBoarding -> AppDestinations.OnBoarding
            isRememberMeChecked && hasSelectedInterests -> AppDestinations.Home
            isRememberMeChecked && !hasSelectedInterests -> AppDestinations.InterestsSelection
            else -> AppDestinations.Login
        }
        emit(destination)
    }
        .onStart {
            //_isRooted.value = JWSecurityUtil.isDeviceRooted()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )
}