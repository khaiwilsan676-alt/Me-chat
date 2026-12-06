package com.mechat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showSplash by remember { mutableStateOf(true) }
            var showHomepage by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                delay(2200)
                showSplash = false
            }

            MaterialTheme {
                when {
                    showSplash -> SplashScreen()
                    showHomepage -> Homepage()
                    else -> LoginPage(onGoogleClick = { showHomepage = true })
                }
            }
        }
    }
}
