package com.hazalakkaya.eventfriend.feature.notification

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle

@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel = hiltViewModel()
) {
    LogComposableLifecycle("NotificationScreen")
}