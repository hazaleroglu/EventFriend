package com.hazalakkaya.eventfriend.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class HomeDestinations(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Feed : HomeDestinations(
        route = "feed",
        label = "Feed",
        icon = Icons.Default.Home
    )

    data object Search : HomeDestinations(
        route = "search",
        label = "Search",
        icon = Icons.Default.Search
    )

    data object CreateEvent : HomeDestinations(
        route = "create_event",
        label = "Create",
        icon = Icons.Default.Add
    )

    data object Notifications : HomeDestinations(
        route = "notifications",
        label = "Notifications",
        icon = Icons.Default.Notifications
    )

    data object Profile : HomeDestinations(
        route = "profile",
        label = "Profile",
        icon = Icons.Default.Person
    )

    companion object {
        val items = listOf(Feed, Search, CreateEvent, Notifications, Profile)
    }
}