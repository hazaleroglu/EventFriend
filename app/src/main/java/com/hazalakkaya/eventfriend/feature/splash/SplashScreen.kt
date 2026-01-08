package com.hazalakkaya.eventfriend.feature.splash

import androidx.compose.runtime.Composable
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle

@Composable
fun SplashScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToWelcome: () -> Unit,
    viewModel: SplashViewModel
) {
    LogComposableLifecycle("SplashScreen")
}
