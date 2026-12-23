package com.mechat.app

import androidx.compose.runtime.Composable

@Composable
fun DressPage(onBack: () -> Unit) {
    FeaturePageShell(title = "Dress", onBack = onBack, description = "Your avatar outfits and dress collection will appear here.")
}
