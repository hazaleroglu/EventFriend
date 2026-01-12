package com.hazalakkaya.eventfriend.feature.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hazalakkaya.eventfriend.core.navigation.HomeBottomNavItems
import com.hazalakkaya.eventfriend.core.navigation.HomeDestinations
import com.hazalakkaya.eventfriend.core.ui.theme.BackgroundColor
import com.hazalakkaya.eventfriend.core.ui.theme.PurpleAccent
import com.hazalakkaya.eventfriend.core.util.LogComposableLifecycle
import com.hazalakkaya.eventfriend.feature.event.EventCreateScreen
import com.hazalakkaya.eventfriend.feature.feed.FeedScreen
import com.hazalakkaya.eventfriend.feature.notification.NotificationScreen
import com.hazalakkaya.eventfriend.feature.profile.ProfileScreen
import com.hazalakkaya.eventfriend.feature.search.SearchScreen

@Composable
fun HomeScreen(
    onLogout: () -> Unit = {}
) {
    LogComposableLifecycle("HomeScreen")
    val homeNavController = rememberNavController()
    val items = HomeBottomNavItems.items

    Scaffold(
        contentColor = BackgroundColor,
        bottomBar = {
            NavigationBar(containerColor = BackgroundColor) {
                val navBackStackEntry by homeNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { item ->
                    val label = stringResource(item.labelResId)
                    NavigationBarItem(
                        colors = NavigationBarItemColors(
                            selectedIconColor = Color.White,
                            selectedTextColor = PurpleAccent.copy(alpha = 0.5f),
                            selectedIndicatorColor = PurpleAccent.copy(alpha = 0.5f),
                            unselectedIconColor = Color.White,
                            unselectedTextColor = Color.White,
                            disabledIconColor = Color.White,
                            disabledTextColor = Color.White
                        ),
                        selected = currentDestination?.hasRoute(item.destination::class) == true,
                        onClick = {
                            homeNavController.navigate(item.destination) {
                                popUpTo(homeNavController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = label
                            )
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = homeNavController,
            startDestination = HomeDestinations.Feed,
            modifier = Modifier.padding(innerPadding)
        ) {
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
                ProfileScreen(
                    onLogout = onLogout
                )
            }
        }
    }
}

@Preview
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}