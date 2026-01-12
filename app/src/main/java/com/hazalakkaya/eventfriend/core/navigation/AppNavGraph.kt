package com.hazalakkaya.eventfriend.core.navigation

import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.hazalakkaya.eventfriend.feature.forgotpassword.ForgotPasswordScreen
import com.hazalakkaya.eventfriend.feature.forgotpassword.ForgotPasswordViewModel
import com.hazalakkaya.eventfriend.feature.home.HomeScreen
import com.hazalakkaya.eventfriend.feature.interests.InterestsSelectionScreen
import com.hazalakkaya.eventfriend.feature.interests.InterestsSelectionViewModel
import com.hazalakkaya.eventfriend.feature.login.LoginScreen
import com.hazalakkaya.eventfriend.feature.login.LoginViewModel
import com.hazalakkaya.eventfriend.feature.onboarding.OnBoardingScreen
import com.hazalakkaya.eventfriend.feature.register.RegisterScreen
import com.hazalakkaya.eventfriend.feature.register.RegisterViewModel

fun NavGraphBuilder.appNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    // ONBOARDING
    composable<AppDestinations.OnBoarding> {
        OnBoardingScreen(
            onComplete = {
                navController.navigate(AppDestinations.Login) {
                    popUpTo(AppDestinations.OnBoarding) { inclusive = true }
                }
            }
        )
    }

    // LOGIN
    composable<AppDestinations.Login> {
        val vm: LoginViewModel = hiltViewModel()
        LoginScreen(
            viewModel = vm,
            onLoginSuccess = { hasSelectedInterests ->
                if (hasSelectedInterests) {
                    navController.navigate(AppDestinations.Home) {
                        popUpTo(AppDestinations.Login) { inclusive = true }
                    }
                } else {
                    navController.navigate(AppDestinations.InterestsSelection) {
                        popUpTo(AppDestinations.Login) { inclusive = true }
                    }
                }
            },
            onBackClick = { navController.popBackStack() },
            onNavigateToRegister = { navController.navigate(AppDestinations.Register) },
            onNavigateToForgotPassword = { navController.navigate(AppDestinations.ForgotPassword) }
        )
    }

    // FORGOT PASSWORD
    composable<AppDestinations.ForgotPassword> {
        val vm: ForgotPasswordViewModel = hiltViewModel()
        ForgotPasswordScreen(
            onResetSuccess = {
                navController.navigate(AppDestinations.Login) {
                    popUpTo(AppDestinations.ForgotPassword) { inclusive = true }
                }
            },
            onBackClick = { navController.popBackStack() }
        )
    }

    // REGISTER
    composable<AppDestinations.Register> {
        val vm: RegisterViewModel = hiltViewModel()
        RegisterScreen(
            viewModel = vm,
            onRegisterSuccess = {
                // After register, navigate to interests selection
                navController.navigate(AppDestinations.InterestsSelection) {
                    popUpTo(AppDestinations.Login) { inclusive = true }
                }
            },
            onBackClick = { navController.popBackStack() },
            onNavigateToLogin = {
                navController.navigate(AppDestinations.Login) {
                    popUpTo(AppDestinations.Register) { inclusive = true }
                }
            }
        )
    }

    // INTERESTS SELECTION
    composable<AppDestinations.InterestsSelection> {
        val vm: InterestsSelectionViewModel = hiltViewModel()
        InterestsSelectionScreen(
            viewModel = vm,
            onComplete = {
                navController.navigate(AppDestinations.Home) {
                    popUpTo(AppDestinations.InterestsSelection) { inclusive = true }
                }
            }
        )
    }

    // HOME
    composable<AppDestinations.Home> {
        HomeScreen(
            onLogout = {
                navController.navigate(AppDestinations.Login) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
}