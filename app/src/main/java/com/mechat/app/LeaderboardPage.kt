package com.mechat.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest

private const val LB_ASSET_ROOT = "https://raw.githubusercontent.com/khaiwilsan676-alt/Me-chat/main/public/"
private const val LB_TOP_BACKGROUND = LB_ASSET_ROOT + "file_00000000ecfc8211a8c5eeb08eb8e9e5.png"
private const val LB_RICH_ICON = LB_ASSET_ROOT + "file_000000006c588211a217b2f30d915252.png"
private const val LB_CHARM_ICON = LB_ASSET_ROOT + "file_00000000dc2c81faaf8361062b511d56.png"
private const val LB_FIRST_FRAME = LB_ASSET_ROOT + "file_0000000038d081fabf8d302ba94e321c.png"
private const val LB_SECOND_FRAME = LB_ASSET_ROOT + "IMG_20261213_230015.png"
private const val LB_THIRD_FRAME = LB_ASSET_ROOT + "IMG_20261213_230043.png"

private val LbGold = Color(0xFFFFD979)
private val LbBackground = Color(0xFF170B0D)
private val LbCard = Color(0xFF281316)

@Composable
fun LeaderboardPage(
    onBack: () -> Unit = {},
    initialTab: String = "rich",
    onOpenProfile: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(initialTab.lowercase().let { if (it in listOf("rich", "charm", "room")) it else "rich" }) }
    var selectedPeriod by remember { mutableStateOf("daily") }
    val tabs = listOf("rich" to "Rich", "charm" to "Charm", "room" to "Room")
    val periods = listOf("daily" to "Daily", "weekly" to "Weekly", "monthly" to "Monthly")

    Box(Modifier.fillMaxSize().background(LbBackground)) {
        Column(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(274.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(LB_TOP_BACKGROUND).crossfade(false).build(),
                    contentDescription = "Leaderboard background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Slight dim layer requested; keep the image visible without a colored tint.
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.28f)))
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.08f),
                            0.72f to Color.Black.copy(alpha = 0.12f),
                            1f to LbBackground
                        )
                    )
                )
                Column(Modifier.fillMaxWidth().statusBarsPadding()) {
                    Row(
                        Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("‹", color = Color.White, fontSize = 34.sp,
                            modifier = Modifier.clickable(onClick = onBack).padding(end = 14.dp))
                        Text("Leaderboard", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(24.dp)).background(Color.Black.copy(alpha = 0.34f))
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEach { (id, label) ->
                            Row(
                                Modifier.weight(1f).height(40.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (selectedTab == id) Color(0xFFB77B32) else Color.Transparent)
                                    .clickable { selectedTab = id },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                when (id) {
                                    "rich" -> AsyncImage(
                                        model = LB_RICH_ICON, contentDescription = null,
                                        modifier = Modifier.size(22.dp), contentScale = ContentScale.Fit
                                    )
                                    "charm" -> AsyncImage(
                                        model = LB_CHARM_ICON, contentDescription = null,
                                        modifier = Modifier.size(22.dp), contentScale = ContentScale.Fit
                                    )
                                }
                                Spacer(Modifier.width(5.dp))
                                Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(top = 12.dp, start = 22.dp, end = 22.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        periods.forEach { (id, label) ->
                            Text(
                                label,
                                color = if (selectedPeriod == id) LbGold else Color.White.copy(alpha = 0.72f),
                                fontSize = 13.sp,
                                fontWeight = if (selectedPeriod == id) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.clickable { selectedPeriod = id }.padding(horizontal = 18.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Top-three podium frame slots are kept ready for the live ranked records.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).offset(y = (-12).dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                LeaderboardPodiumSlot(2, LB_SECOND_FRAME, Modifier.weight(1f).height(146.dp))
                LeaderboardPodiumSlot(1, LB_FIRST_FRAME, Modifier.weight(1f).height(166.dp))
                LeaderboardPodiumSlot(3, LB_THIRD_FRAME, Modifier.weight(1f).height(146.dp))
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Rank", color = Color.White.copy(alpha = 0.62f), fontSize = 11.sp, modifier = Modifier.width(42.dp))
                Text("User", color = Color.White.copy(alpha = 0.62f), fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text(if (selectedTab == "charm") "Charm" else if (selectedTab == "room") "Coins" else "Rich",
                    color = Color.White.copy(alpha = 0.62f), fontSize = 11.sp)
            }
            Box(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                        .background(LbCard).padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No data", color = Color.White.copy(alpha = 0.68f), fontSize = 14.sp)
                    Text("Leaderboard entries will appear here.", color = Color.White.copy(alpha = 0.42f), fontSize = 11.sp,
                        modifier = Modifier.padding(top = 5.dp), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun LeaderboardPodiumSlot(rank: Int, frameUrl: String, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.TopCenter) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(frameUrl).crossfade(false).build(),
            contentDescription = "Rank $rank frame",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier.padding(top = 22.dp).size(if (rank == 1) 58.dp else 52.dp)
                .clip(CircleShape).background(Color(0xFF493238)),
            contentAlignment = Alignment.Center
        ) {
            Text("$rank", color = LbGold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            when (rank) { 1 -> "1st"; 2 -> "2nd"; else -> "3rd" },
            color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
        )
    }
}
