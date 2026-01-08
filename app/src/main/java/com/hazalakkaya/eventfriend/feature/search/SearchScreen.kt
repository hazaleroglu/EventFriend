package com.hazalakkaya.eventfriend.feature.search

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle

@Composable
fun SearchScreen(
    viewModel: SearchViewModel = hiltViewModel()
) {
    LogComposableLifecycle("SearchScreen")
}