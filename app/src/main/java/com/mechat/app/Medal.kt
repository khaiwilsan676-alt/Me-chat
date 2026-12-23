package com.mechat.app

import androidx.compose.runtime.Composable

@Composable
fun MedalPage(onBack: () -> Unit) {
    FeaturePageShell(title = "Medal", onBack = onBack, description = "Your medals and achievements will appear here.")
}
