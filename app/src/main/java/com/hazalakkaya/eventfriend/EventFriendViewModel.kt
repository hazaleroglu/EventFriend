package com.hazalakkaya.eventfriend

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hazalakkaya.eventfriend.core.util.DataStoreManager
import com.hazalakkaya.eventfriend.core.util.SessionManager
import com.hazalakkaya.eventfriend.core.util.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventFriendViewModel @Inject constructor(
    private val storeManager: DataStoreManager,
    private val sessionManager: SessionManager,
    private val tokenManager: TokenManager
) : ViewModel() {

    val sessionExpired = sessionManager.sessionExpired

    fun clearTokens() {
        viewModelScope.launch {
            tokenManager.clearTokens()
        }
    }
}