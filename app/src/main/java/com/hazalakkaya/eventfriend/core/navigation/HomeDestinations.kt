package com.hazalakkaya.eventfriend.core.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface HomeDestinations {
    @Serializable
    data object Feed : HomeDestinations

    @Serializable
    data object Search : HomeDestinations

    @Serializable
    data object CreateEvent : HomeDestinations

    @Serializable
    data object Notifications : HomeDestinations

    @Serializable
    data object Profile : HomeDestinations
}