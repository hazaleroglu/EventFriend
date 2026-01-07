package com.hazalakkaya.eventfriend.feature.onboarding

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hazalakkaya.eventfriend.core.ui.theme.EventFriendTheme

@Composable
fun OnBoardingScreen(
    onComplete: () -> Unit,
    viewModel: OnBoardingViewModel = hiltViewModel(),
) {

    OnBoardingScreenContent(
        onComplete = {
            viewModel.saveOnBoardingVisibility()
            onComplete.invoke()
        }
    )
}

@Composable
fun OnBoardingScreenContent(
    modifier: Modifier = Modifier,
    onComplete: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
}


@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun OnBoardingScreenPreview() {
    EventFriendTheme() {
        OnBoardingScreenContent()
    }
}