package com.mechat.app

import androidx.compose.runtime.Composable

@Composable
fun LevelPage(onBack: () -> Unit) {
    FeaturePageShell(title = "Level", onBack = onBack, description = "Your current level and progress will appear here.")
}
