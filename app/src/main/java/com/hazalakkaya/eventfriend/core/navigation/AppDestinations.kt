package com.hazalakkaya.eventfriend.core.navigation

import kotlinx.serialization.Serializable
sealed class AppDestinations(val route: String) {

    @Serializable
    data object Splash : AppDestinations(
        route = "splash"
    )

    @Serializable
    data object Register : AppDestinations(
        route = "feed"
    )

    @Serializable
    data object Login : AppDestinations(
        route = "login"
    )

    @Serializable
    data object ForgotPassword : AppDestinations(
        route = "forgotPassword"
    )

    @Serializable
    data object OnBoarding : AppDestinations(
        route = "onboarding"
    )

    // Ana container (içinde bottom bar + HomeNavGraph olacak)
    data object Home : AppDestinations(
        route = "home"
    )
}