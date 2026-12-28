package com.demo.gamingevents

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mechat.app.DemoGamingAndEventsPage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DemoHome() }
    }
}

@Composable
private fun DemoHome() {
    var openGame by remember { mutableStateOf(false) }
    if (openGame) {
        DemoGamingAndEventsPage(onBack = { openGame = false })
        return
    }
    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0xFF030812), Color(0xFF07162B), Color(0xFF02060E)))
                ).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text("DEMO GAMING", color = Color(0xFF00E5FF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Gaming & Events", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                Text("Play a quick demo game and explore community event ideas.", color = Color(0xFFB9C9D8), fontSize = 14.sp)
                Column(
                    Modifier.fillMaxWidth().background(Color(0xFF10243A), RoundedCornerShape(18.dp)).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("🎰 GRAND JACKPOT", color = Color(0xFFFFD985), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("A standalone slot-style demo game with spin history, rules and a local demo balance. No real-money payments.", color = Color.White, fontSize = 13.sp)
                    Text("PLAY GAME  →", Modifier.clickable { openGame = true }.background(Color(0xFF00AFC4), RoundedCornerShape(12.dp)).padding(horizontal = 18.dp, vertical = 12.dp), color = Color.Black, fontWeight = FontWeight.Bold)
                }
                Text("COMMUNITY EVENTS", color = Color(0xFF00E5FF), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                EventCard("🎤  Open Mic Night", "A casual stage for singing, jokes and performances.", "FRIDAY · 8:00 PM")
                EventCard("⚡  Quick Tap Challenge", "A friendly reaction-time mini competition.", "SATURDAY · 6:00 PM")
                EventCard("🎉  Weekend Party", "Music, games and community hangout.", "SUNDAY · 7:00 PM")
                Text("Demo app · Independent build · No MeChat login required", color = Color(0xFF7E94A9), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun EventCard(title: String, description: String, time: String) {
    Column(
        Modifier.fillMaxWidth().background(Color(0xFF0C1A2B), RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(description, color = Color(0xFFB9C9D8), fontSize = 13.sp)
        Text(time, color = Color(0xFF00E5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
