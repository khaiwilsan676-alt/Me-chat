package com.mechat.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlin.random.Random

private const val CHRISTMAS_SLOT_LOGO_URL =
    "https://raw.githubusercontent.com/khaiwilsan676-alt/khai_dev2/main/public/IMG_20261228_220445.png"

private val ChristmasSymbols = listOf("🎄", "🎁", "⭐", "🔔", "❄️", "🍬")

@Composable
fun ChristmasSlotDemo(onClose: () -> Unit) {
    var balance by remember { mutableIntStateOf(10_000) }
    var bet by remember { mutableIntStateOf(100) }
    var reels by remember { mutableStateOf(listOf("🎄", "🎁", "⭐")) }
    var result by remember { mutableStateOf("Tap SPIN to play") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(0.72f),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = Color(0xFF14070B)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF3A0815), Color(0xFF14070B), Color(0xFF061A13))
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncImage(
                        model = CHRISTMAS_SLOT_LOGO_URL,
                        contentDescription = "Christmas Slot logo",
                        modifier = Modifier.size(104.dp)
                    )
                    Text(
                        "CHRISTMAS SLOT",
                        color = Color(0xFFFFE7A8),
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Demo game • No real-money prizes",
                        color = Color(0xFFD8C6C6),
                        fontSize = 11.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        reels.forEach { symbol ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(94.dp)
                                    .border(2.dp, Color(0xFFFFD36A), RoundedCornerShape(14.dp))
                                    .background(Color(0xFFFAF0D8), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(symbol, fontSize = 42.sp)
                            }
                        }
                    }

                    Text(
                        result,
                        color = Color(0xFFFFE7A8),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        fontSize = 15.sp
                    )

                    Text(
                        "Balance: $balance",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = { bet = (bet - 100).coerceAtLeast(100) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D1C2C))
                        ) { Text("−") }
                        Text("BET  $bet", color = Color.White, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { bet = (bet + 100).coerceAtMost(1_000) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D1C2C))
                        ) { Text("+") }
                    }

                    Button(
                        onClick = {
                            if (balance >= bet) {
                                val spin = List(3) { ChristmasSymbols.random() }
                                reels = spin
                                val matches = spin.groupingBy { it }.eachCount().values.maxOrNull() ?: 0
                                val multiplier = when (matches) {
                                    3 -> 8
                                    2 -> 2
                                    else -> 0
                                }
                                val win = bet * multiplier
                                balance = balance - bet + win
                                result = when (multiplier) {
                                    8 -> "🎉 JACKPOT! +$win"
                                    2 -> "✨ NICE WIN! +$win"
                                    else -> "Try again — good luck!"
                                }
                            } else {
                                result = "Not enough demo coins"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB51F35)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("🎄  SPIN  🎄", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }

                    Text(
                        "2 matching symbols = 2× bet  •  3 matching symbols = 8× bet",
                        color = Color(0xFFD8C6C6),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp
                    )
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    }
}
