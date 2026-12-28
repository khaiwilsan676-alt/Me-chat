package com.mechat.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val DemoInk = Color(0xFF211B16)
private val DemoGold = Color(0xFFFFD36A)

@Composable
fun DemoGamingAndEventsPage(onBack: () -> Unit) {
    var playing by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(20) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }

    LaunchedEffect(playing) {
        while (playing && secondsLeft > 0) {
            delay(1_000)
            secondsLeft -= 1
        }
        if (playing && secondsLeft == 0) {
            playing = false
            bestScore = maxOf(bestScore, score)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F2ED))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹  Back",
                color = DemoInk,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onBack).padding(8.dp)
            )
            Spacer(Modifier.weight(1f))
            Text("DEMO ZONE", color = Color(0xFF80612A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Text("Gaming & Events", color = DemoInk, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        Text("Play quick mini-games and explore community event ideas.", color = Color(0xFF77716A), fontSize = 14.sp)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DemoInk)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("⚡ QUICK TAP CHALLENGE", color = DemoGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(if (playing) "$secondsLeft sec" else if (secondsLeft == 0) "Time's up!" else "20 seconds", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ScoreStat("SCORE", score.toString())
                    ScoreStat("BEST", bestScore.toString())
                }
                Button(
                    onClick = {
                        if (playing) {
                            score += 1
                        } else {
                            score = 0
                            secondsLeft = 20
                            playing = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DemoGold, contentColor = DemoInk)
                ) {
                    Text(if (playing) "TAP!  +1 POINT" else if (secondsLeft == 0) "PLAY AGAIN" else "START GAME", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
                Text(
                    if (playing) "Tap as fast as you can before the timer ends."
                    else "Offline demo game • No coins • No purchases",
                    color = Color(0xFFCEC8BC),
                    fontSize = 12.sp
                )
            }
        }

        Text("Community Events", color = DemoInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        DemoEventCard("🎤", "Open Mic Night", "Sing, share poetry and cheer for friends.", "LIVE ROOM EVENT")
        DemoEventCard("🏆", "Quick Tap Tournament", "Beat your own best score and challenge friends.", "MINI-GAME")
        DemoEventCard("🎉", "Weekend Party", "Music, room games and community moments.", "COMMUNITY")
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun ScoreStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = Color(0xFFCEC8BC), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DemoEventCard(emoji: String, title: String, description: String, tag: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(52.dp).background(
                    Brush.linearGradient(listOf(Color(0xFFFFE8B1), Color(0xFFFFF7E6))),
                    CircleShape
                ),
                contentAlignment = Alignment.Center
            ) { Text(emoji, fontSize = 25.sp) }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = DemoInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(description, color = Color(0xFF77716A), fontSize = 12.sp)
                Text(tag, color = Color(0xFF98702A), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DemoGamesEntryCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF28231D))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("🎮  DEMO GAMING & EVENTS", color = Color(0xFFFFD36A), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                Text("Try Quick Tap Challenge  •  Explore events", color = Color.White, fontSize = 12.sp)
            }
            Text("PLAY  ›", color = Color(0xFFFFD36A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
