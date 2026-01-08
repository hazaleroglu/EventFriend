package com.hazalakkaya.eventfriend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.Dialog
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.hazalakkaya.eventfriend.core.navigation.AppDestinations
import com.hazalakkaya.eventfriend.core.ui.theme.EventFriendTheme
import com.hazalakkaya.eventfriend.core.ui.theme.ThemeViewModel
import com.hazalakkaya.eventfriend.feature.splash.SplashViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EventFriendActivity : ComponentActivity() {
    private val splashViewModel: SplashViewModel by viewModels()
    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition {
            splashViewModel.navigationDestination.value == null
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by themeViewModel.themeMode.collectAsState()
            EventFriendTheme(themeMode = themeMode) {
                EventFriendContent (
                    splashViewModel = splashViewModel,
                    onAppReady = { destination ->
                        EventFriendApp(
                            startDestination = destination,
                        )
                    },
                    onError = {
                        finish()
                    },
                )
            }
        }
    }
}

@Composable
fun EventFriendContent(
    splashViewModel: SplashViewModel,
    onAppReady: @Composable (AppDestinations) -> Unit,
    onError: () -> Unit,
) {
    val destination by splashViewModel.navigationDestination.collectAsState()
    val isRooted by splashViewModel.isRooted.collectAsState()

    destination?.let { onAppReady.invoke(it) }

    if (isRooted) {
        ErrorDialog(
            clickAction = onError,
        )
    }
}

@Composable
fun ErrorDialog(
    clickAction: () -> Unit,
) {
    Dialog(
        onDismissRequest = {},
        content = {
            ErrorDialog { clickAction.invoke() }
        }
    )
}