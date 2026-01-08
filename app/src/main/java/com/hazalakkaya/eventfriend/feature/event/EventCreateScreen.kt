package com.hazalakkaya.eventfriend.feature.event

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle

@Composable
fun EventCreateScreen(
    viewModel: EventCreateViewModel = hiltViewModel()
) {
    LogComposableLifecycle("EventCreateScreen")

}