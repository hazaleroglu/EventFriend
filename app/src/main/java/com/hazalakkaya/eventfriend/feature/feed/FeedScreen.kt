package com.hazalakkaya.eventfriend.feature.feed

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hazalakkaya.eventfriend.EventFriendNavController
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle

@Composable
fun FeedScreen(
    navController: EventFriendNavController? = null,
    viewModel: FeedViewModel = hiltViewModel()
) {
    LogComposableLifecycle("FeedScreen")
}