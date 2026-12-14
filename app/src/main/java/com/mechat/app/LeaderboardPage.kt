package com.mechat.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest

private const val LB_ASSET_ROOT = "https://raw.githubusercontent.com/khaiwilsan676-alt/Me-chat/main/public/"
private const val LB_TOP_BACKGROUND = LB_ASSET_ROOT + "file_00000000ecfc8211a8c5eeb08eb8e9e5.png"
private const val LB_RICH_ICON = LB_ASSET_ROOT + "file_000000006c588211a217b2f30d915252.png"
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
                modifier = Modifier.fillMaxWidth().height((LocalContext.current.resources.displayMetrics.heightPixels / LocalContext.current.resources.displayMetrics.density * 0.60f).dp)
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
                    val tabTitleGradient = Brush.horizontalGradient(
                        colors = listOf(Color.White, Color(0xFFFCE28B), Color(0xFFE5B83B))
                    )
                    Row(
                        Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = LB_ASSET_ROOT + "file_0000000051d881f5af4f9cf84a56dcd3.png",
                            contentDescription = "Back",
                            modifier = Modifier.size(32.dp).clickable(onClick = onBack),
                            contentScale = ContentScale.Fit
                        )
                        Row(
                            Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tabs.forEach { (id, label) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { selectedTab = id }.padding(horizontal = 8.dp)
                                ) {
                                    if (selectedTab == id) {
                                        Text(label, style = TextStyle(
                                            brush = tabTitleGradient,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        ))
                                        Canvas(Modifier.offset(y = (-2).dp).size(width = 24.dp, height = 6.dp)) {
                                            drawArc(
                                                brush = tabTitleGradient,
                                                startAngle = 0f,
                                                sweepAngle = 180f,
                                                useCenter = false,
                                                style = Stroke(width = 5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                                            )
                                        }
                                    } else {
                                        Text(label, color = Color(0xFFAAAAAA), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.height(6.dp))
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().offset(y = (-2).dp).padding(horizontal = 12.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Row(
                            Modifier.width(220.dp).height(30.dp)
                                .background(Color(0xCC110A07), RoundedCornerShape(24.dp))
                                .padding(2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            periods.forEach { (id, label) ->
                                Box(
                                    Modifier.weight(1f).fillMaxHeight()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(
                                            if (selectedPeriod == id) Brush.verticalGradient(
                                                listOf(Color(0xFFE7B865), Color(0xFFBA7627), Color(0xFF743410))
                                            ) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                        )
                                        .clickable { selectedPeriod = id },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = if (selectedPeriod == id) Color.White else Color(0xFF8A857D),
                                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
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
