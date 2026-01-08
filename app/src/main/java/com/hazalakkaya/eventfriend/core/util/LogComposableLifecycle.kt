package com.hazalakkaya.eventfriend.core.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import timber.log.Timber

/**
 * Composable giriş/çıkışlarını loglar.
 * Her ekranın başına ekleyerek Logcat'te hangi ekrana girildiğini görebilirsiniz.
 *
 * Kullanım:
 * ```kotlin
 * @Composable
 * fun LoginScreen() {
 *     LogComposableLifecycle("LoginScreen")
 *     // ...
 * }
 * ```
 */
@Composable
fun LogComposableLifecycle(screenName: String) {
    DisposableEffect(screenName) {
        Timber.d("📱 ENTER: $screenName")
        onDispose {
            Timber.d("📱 EXIT: $screenName")
        }
    }
}
