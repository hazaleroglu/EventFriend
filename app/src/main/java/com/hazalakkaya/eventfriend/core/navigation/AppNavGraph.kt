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
import com.hazalakkaya.eventfriend.feature.splash.SplashScreen
import com.hazalakkaya.eventfriend.feature.splash.SplashViewModel

fun NavGraphBuilder.appNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    navigation<AppDestinations.Splash>(startDestination = AppDestinations.Splash) {

        // SPLASH
        composable(AppDestinations.Splash.route) {
            val vm: SplashViewModel = hiltViewModel()
            SplashScreen(
                viewModel = vm,
                onNavigateToHome = {
                    navController.navigate(AppDestinations.Home.route) {
                        popUpTo(AppDestinations.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToWelcome = {
                    navController.navigate(AppDestinations.OnBoarding.route) {
                        popUpTo(AppDestinations.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // ONBOARDING
        composable(AppDestinations.OnBoarding.route) {
            OnBoardingScreen(
                onComplete = {
                    navController.navigate(AppDestinations.Login.route) {
                        popUpTo(AppDestinations.OnBoarding.route) { inclusive = true }
                    }
                }
            )
        }

        // LOGIN
        composable(AppDestinations.Login.route) {
            val vm: LoginViewModel = hiltViewModel()
            LoginScreen(
                viewModel = vm,
                onLoginSuccess = {
                    navController.navigate(AppDestinations.Home.route) {
                        popUpTo(AppDestinations.Login.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(AppDestinations.Register.route) }
            )
        }

        // REGISTER
        composable(AppDestinations.Register.route) {
            val vm: RegisterViewModel = hiltViewModel()
            RegisterScreen(
                viewModel = vm,
                onRegisterSuccess = {
                    navController.navigate(AppDestinations.Home.route) {
                        popUpTo(AppDestinations.Login.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // HOME → içinde bottom bar + HomeNavGraph
        composable(AppDestinations.Home.route) {
            HomeScreen()
        }
    }
}