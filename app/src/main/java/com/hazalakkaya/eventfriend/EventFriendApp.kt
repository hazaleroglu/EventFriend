package com.hazalakkaya.eventfriend

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hazalakkaya.eventfriend.core.navigation.AppDestinations
import com.hazalakkaya.eventfriend.core.navigation.appNavGraph
import com.hazalakkaya.eventfriend.feature.onboarding.OnBoardingScreen

@Composable
fun <T : Any> EventFriendApp(
    viewModel: EventFriendViewModel = hiltViewModel(),
    startDestination: T,
) {
    val navController = rememberNavController()

    // Handle session expiry
    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.sessionExpired.collect {
            viewModel.clearTokens()
            navController.navigate(AppDestinations.Login) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize(),
    ) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
        ) {
            composable<AppDestinations.OnBoarding> {
                OnBoardingScreen(
                    onComplete = {

                    },
                )
            }
            appNavGraph(navController = navController)
        }
    }
}