package com.hazalakkaya.eventfriend.core.navigation

import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.hazalakkaya.eventfriend.feature.home.HomeScreen
import com.hazalakkaya.eventfriend.feature.login.LoginScreen
import com.hazalakkaya.eventfriend.feature.login.LoginViewModel
import com.hazalakkaya.eventfriend.feature.onboarding.OnBoardingScreen
import com.hazalakkaya.eventfriend.feature.register.RegisterScreen
import com.hazalakkaya.eventfriend.feature.register.RegisterViewModel

fun NavGraphBuilder.appNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {

    navigation<AppDestinations.AuthGraph>(startDestination = AppDestinations.Login) {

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
                onLoginSuccess = {
                    navController.navigate(AppDestinations.Home) {
                        popUpTo(AppDestinations.Home) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(AppDestinations.Register) }
            )
        }

        // FORGOT PASSWORD
        composable<AppDestinations.ForgotPassword> {
            val vm: LoginViewModel = hiltViewModel()
            LoginScreen(
                viewModel = vm,
                onLoginSuccess = {
                    navController.navigate(AppDestinations.Login) {
                        popUpTo(AppDestinations.Login) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(AppDestinations.Register) }
            )
        }

        // REGISTER
        composable<AppDestinations.Register> {
            val vm: RegisterViewModel = hiltViewModel()
            RegisterScreen(
                viewModel = vm,
                onRegisterSuccess = {
                    navController.navigate(AppDestinations.Home) {
                        popUpTo(AppDestinations.Login) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // HOME → içinde bottom bar + HomeNavGraph
        composable<AppDestinations.Home> {
            HomeScreen()
        }
    }
}