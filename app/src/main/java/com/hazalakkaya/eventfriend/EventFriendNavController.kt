package com.hazalakkaya.eventfriend

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController

@Composable
fun rememberEventFriendNavController(
    navController: NavHostController = rememberNavController()
): EventFriendNavController = remember(navController) {
    EventFriendNavController(navController)
}

@Stable
class EventFriendNavController(
    val navController: NavHostController
) {

    fun popUp() {
        navController.popBackStack()
    }

    fun <T : Any> navigate(route: T) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun navigateAndPopUp(route: String, popUp: String) {
        navController.navigate(route) {
            launchSingleTop = true
            popUpTo(popUp) { inclusive = true }
        }
    }

    fun clearAndNavigate(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
            popUpTo(0) { inclusive = true }
        }
    }
}