package com.mechat.app

import androidx.compose.runtime.Composable

@Composable
fun LanguagePage(onBack: () -> Unit) {
    FeaturePageShell(title = "Language", onBack = onBack, description = "Choose your preferred app language here.")
}
