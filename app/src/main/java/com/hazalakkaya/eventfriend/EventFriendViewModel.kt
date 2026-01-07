package com.hazalakkaya.eventfriend

import androidx.lifecycle.ViewModel
import com.hazalakkaya.eventfriend.core.util.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EventFriendViewModel @Inject constructor(
    private val storeManager: DataStoreManager
) : ViewModel() {


}