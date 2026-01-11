package com.hazalakkaya.eventfriend.core.navigation

import kotlinx.serialization.Serializable
sealed interface AppDestinations {

    // Auth flow için parent graph
    @Serializable
    data object AuthGraph : AppDestinations

    @Serializable
    data object Register : AppDestinations

    @Serializable
    data object Login : AppDestinations

    @Serializable
    data object ForgotPassword : AppDestinations

    @Serializable
    data object OnBoarding : AppDestinations

    @Serializable
    data object InterestsSelection : AppDestinations

    // Ana container (içinde bottom bar + HomeNavGraph olacak)
    @Serializable
    data object Home : AppDestinations
}