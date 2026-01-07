package com.hazalakkaya.eventfriend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.hazalakkaya.eventfriend.core.navigation.AppDestinations
import com.hazalakkaya.eventfriend.feature.splash.SplashViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EventFriendActivity : ComponentActivity() {
    private val splashViewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        splashScreen.setKeepOnScreenCondition {
            splashViewModel.isRooted.value
        }
        enableEdgeToEdge()
        setContent {
            EventFriendApp(startDestination = AppDestinations.Splash)
        }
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