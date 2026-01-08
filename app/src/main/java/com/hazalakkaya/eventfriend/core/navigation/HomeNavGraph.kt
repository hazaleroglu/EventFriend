package com.hazalakkaya.eventfriend.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.hazalakkaya.eventfriend.feature.event.EventCreateScreen
import com.hazalakkaya.eventfriend.feature.feed.FeedScreen
import com.hazalakkaya.eventfriend.feature.notification.NotificationScreen
import com.hazalakkaya.eventfriend.feature.profile.ProfileScreen
import com.hazalakkaya.eventfriend.feature.search.SearchScreen

fun NavGraphBuilder.homeNavGraph(
    navController: NavHostController
) {
    navigation<AppDestinations.Home>(startDestination = HomeDestinations.Feed) {
        composable<HomeDestinations.Feed> {
            FeedScreen()
        }

        composable<HomeDestinations.Search> {
            SearchScreen()
        }

        composable<HomeDestinations.CreateEvent> {
            EventCreateScreen()
        }

        composable<HomeDestinations.Notifications> {
            NotificationScreen()
        }

        composable<HomeDestinations.Profile> {
            ProfileScreen()
        }
    }
}