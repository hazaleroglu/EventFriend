package com.hazalakkaya.eventfriend.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.core.navigation.AppDestinations
import com.hazalakkaya.eventfriend.core.util.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val storeManager: DataStoreManager,
) : ViewModel() {
    private val _isRooted = MutableStateFlow(false)
    val isRooted = _isRooted.asStateFlow()

    val navigationDestination = combine(
        storeManager.shouldOnBoardingVisible(),
        storeManager.getDarkThemeEnabled()
    ) { onBoardingVisibility, darkThemEnabled ->
        when {
            onBoardingVisibility -> AppDestinations.OnBoarding
            else -> AppDestinations.Login
        }
    }.onStart {
        //_isRooted.value = JWSecurityUtil.isDeviceRooted()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = null
    )
}
