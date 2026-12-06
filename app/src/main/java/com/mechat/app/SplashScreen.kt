package com.mechat.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

private const val MECHAT_SPLASH_IMAGE =
    "https://raw.githubusercontent.com/khaiwilsan676-alt/Me-chat/main/public/file_0000000079e08211b3bffee63daef70a.png"

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        AsyncImage(
            model = MECHAT_SPLASH_IMAGE,
            contentDescription = "MeChat splash screen",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
