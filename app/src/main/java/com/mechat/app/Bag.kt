package com.mechat.app

import androidx.compose.runtime.Composable

@Composable
fun BagPage(onBack: () -> Unit) {
    FeaturePageShell(title = "Bag", onBack = onBack, description = "Your items and gifts inventory will appear here.")
}
