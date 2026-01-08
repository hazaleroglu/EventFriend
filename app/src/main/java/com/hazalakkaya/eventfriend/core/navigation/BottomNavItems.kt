package com.hazalakkaya.eventfriend.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector
import com.hazalakkaya.eventfriend.R

data class BottomNavItem<T : Any>(
    val destination: T,
    @StringRes val labelResId: Int,
    val icon: ImageVector
)

object HomeBottomNavItems {
    val items = listOf(
        BottomNavItem(
            destination = HomeDestinations.Feed,
            labelResId = R.string.nav_feed,
            icon = Icons.Default.Home
        ),
        BottomNavItem(
            destination = HomeDestinations.Search,
            labelResId = R.string.nav_search,
            icon = Icons.Default.Search
        ),
        BottomNavItem(
            destination = HomeDestinations.CreateEvent,
            labelResId = R.string.nav_create,
            icon = Icons.Default.Add
        ),
        BottomNavItem(
            destination = HomeDestinations.Notifications,
            labelResId = R.string.nav_notifications,
            icon = Icons.Default.Notifications
        ),
        BottomNavItem(
            destination = HomeDestinations.Profile,
            labelResId = R.string.nav_profile,
            icon = Icons.Default.Person
        )
    )
}