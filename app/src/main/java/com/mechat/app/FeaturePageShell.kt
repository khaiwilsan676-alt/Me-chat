package com.mechat.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun FeaturePageShell(title: String, onBack: () -> Unit, description: String) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF2F3F5))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("‹", modifier = Modifier.clickable(onClick = onBack).padding(end = 18.dp), color = Color(0xFF222222), fontSize = 30.sp)
            Text(title, color = Color(0xFF222222), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Box(modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(20.dp)) {
            Text(description, color = Color(0xFF777777), fontSize = 14.sp)
        }
    }
}
