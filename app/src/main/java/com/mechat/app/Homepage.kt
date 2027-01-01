package com.mechat.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.launch

private const val BASE_ICON_URL = "https://raw.githubusercontent.com/khaiwilsan676-alt/Me-chat/main/"

private const val BANNER_IMAGE_URL =
    "${BASE_ICON_URL}public/file_000000003f988211b4d722b81c32d3da.png"
private const val RICH_CARD_IMAGE_URL =
    "${BASE_ICON_URL}public/IMG_20261223_205806.png"
private const val CHARM_CARD_IMAGE_URL =
    "${BASE_ICON_URL}public/IMG_20261223_205827.png"
private const val ROOM_CARD_IMAGE_URL =
    "${BASE_ICON_URL}public/IMG_20261223_205842.png"

// Rich, Charm, Room cards ke bottom-left 3-3-3 layered circle avatars
private val RICH_CARD_AVATARS = listOf(
    "https://picsum.photos/seed/mechat_rich_1/120/120",
    "https://picsum.photos/seed/mechat_rich_2/120/120",
    "https://picsum.photos/seed/mechat_rich_3/120/120"
)
private val CHARM_CARD_AVATARS = listOf(
    "https://picsum.photos/seed/mechat_charm_1/120/120",
    "https://picsum.photos/seed/mechat_charm_2/120/120",
    "https://picsum.photos/seed/mechat_charm_3/120/120"
)
private val ROOM_CARD_AVATARS = listOf(
    "https://picsum.photos/seed/mechat_roomrank_1/120/120",
    "https://picsum.photos/seed/mechat_roomrank_2/120/120",
    "https://picsum.photos/seed/mechat_roomrank_3/120/120"
)

// Image jaisa Dark Purple-to-Black page theme (top image hata di gayi hai)
private val PageBackgroundColor = Color(0xFF0A0812)
private val PageDarkThemeBrush = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xFF2B1A60),
        0.14f to Color(0xFF1A113C),
        0.28f to Color(0xFF0E0B1C),
        0.48f to Color(0xFF0A0812),
        1.0f to Color(0xFF090810)
    )
)

// Popular / New pill tabs styling (exact same glossy gold & dark pill)
private val SelectedGoldPillBrush = Brush.horizontalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xFFD5A645),
        0.22f to Color(0xFFE7C568),
        0.48f to Color(0xFFFFF4BC),
        0.74f to Color(0xFFE5BF5E),
        1.0f to Color(0xFFD29F3A)
    )
)
private val SelectedGoldPillBorder = Color(0xFFFFF3C4)
private val SelectedGoldPillText = Color(0xFF231D12)
private val UnselectedDarkPillBg = Color(0xFF42392C)
private val UnselectedDarkPillText = Color(0xFFD0CEC9)

private enum class NavIconType {
    HOME,
    MESSAGE,
    ME
}

private data class MainTab(
    val label: String,
    val iconType: NavIconType
)

private val tabs = listOf(
    MainTab("Home", NavIconType.HOME),
    MainTab("Message", NavIconType.MESSAGE),
    MainTab("Me", NavIconType.ME)
)

private data class HomeRoomItem(
    val id: String,
    val roomNo: String,
    val title: String,
    val tag: String,
    val countryCode: String,
    val badgeText: String?,
    val badgeColor: Color,
    val subtitle: String,
    val onlineCount: Int,
    val coverUrl: String? = null,
    val coverColors: List<Color>
)

private val sampleRooms = listOf(
    HomeRoomItem(
        id = "room_1",
        roomNo = "10102297",
        title = "up78khan Royal Room",
        tag = "Chat",
        countryCode = "IN",
        badgeText = "up78 kha",
        badgeColor = Color(0xFF6BA68A),
        subtitle = "Apni be-izzati par muskurao...",
        onlineCount = 9593,
        coverUrl = "https://picsum.photos/seed/mechat_room_1/600/600",
        coverColors = listOf(Color(0xFF3E4C59), Color(0xFF1F2933))
    ),
    HomeRoomItem(
        id = "room_2",
        roomNo = "1052811",
        title = "SHIVA AGENCY",
        tag = "Chat",
        countryCode = "IN",
        badgeText = "Dragon",
        badgeColor = Color(0xFFF3B83A),
        subtitle = "Top gifting & recharge lounge",
        onlineCount = 9190,
        coverUrl = "https://picsum.photos/seed/mechat_room_2/600/600",
        coverColors = listOf(Color(0xFF2B1B17), Color(0xFF8B5E1A))
    ),
    HomeRoomItem(
        id = "room_3",
        roomNo = "1052842",
        title = "shreya_Official",
        tag = "Chat",
        countryCode = "IN",
        badgeText = "friend",
        badgeColor = Color(0xFF6BA68A),
        subtitle = "WELCOME TO MY ROOM...",
        onlineCount = 7895,
        coverUrl = "https://picsum.photos/seed/mechat_room_3/600/600",
        coverColors = listOf(Color(0xFF6A3E52), Color(0xFF2E1A24))
    ),
    HomeRoomItem(
        id = "room_4",
        roomNo = "1088412",
        title = "Midnight Chill Zone",
        tag = "Chat",
        countryCode = "IN",
        badgeText = null,
        badgeColor = Color(0xFF6BA68A),
        subtitle = "Non-stop music & fun vibes",
        onlineCount = 7562,
        coverUrl = "https://picsum.photos/seed/mechat_room_4/600/600",
        coverColors = listOf(Color(0xFF2B4C7E), Color(0xFF162447))
    ),
    HomeRoomItem(
        id = "room_5",
        roomNo = "1093204",
        title = "DARK KNIGHT",
        tag = "Chat",
        countryCode = "IN",
        badgeText = "M..M",
        badgeColor = Color(0xFFF3B83A),
        subtitle = "My silence is my attitude,...",
        onlineCount = 6839,
        coverUrl = "https://picsum.photos/seed/mechat_room_5/600/600",
        coverColors = listOf(Color(0xFF232526), Color(0xFF414345))
    ),
    HomeRoomItem(
        id = "room_6",
        roomNo = "1104521",
        title = "Royal Music Club",
        tag = "Chat",
        countryCode = "IN",
        badgeText = "VIP",
        badgeColor = Color(0xFF6BA68A),
        subtitle = "Singing, shayari & party vibes",
        onlineCount = 5420,
        coverUrl = "https://picsum.photos/seed/mechat_room_6/600/600",
        coverColors = listOf(Color(0xFF4B2C5E), Color(0xFF1E132B))
    ),
    HomeRoomItem(
        id = "room_7",
        roomNo = "1120987",
        title = "Desi Adda Live",
        tag = "Chat",
        countryCode = "IN",
        badgeText = "Adda",
        badgeColor = Color(0xFFF3B83A),
        subtitle = "Full masti & dosti room",
        onlineCount = 4815,
        coverUrl = "https://picsum.photos/seed/mechat_room_7/600/600",
        coverColors = listOf(Color(0xFF1E4D4B), Color(0xFF122827))
    ),
    HomeRoomItem(
        id = "room_8",
        roomNo = "1156734",
        title = "Starry Night Cafe",
        tag = "Chat",
        countryCode = "IN",
        badgeText = "Cafe",
        badgeColor = Color(0xFF6BA68A),
        subtitle = "Late night gossip & chill",
        onlineCount = 3920,
        coverUrl = "https://picsum.photos/seed/mechat_room_8/600/600",
        coverColors = listOf(Color(0xFF3B2F4A), Color(0xFF1B1626))
    )
)

// Bottom bar: Flat dark edge-to-edge bottom bar (no float, no round)
private val BottomBarBackgroundColor = Color(0xFF0D0B16)
private val BottomBarTopBorderColor = Color(0xFF1F1B2E)
private val BottomSelectedColor = Color(0xFFE9A8FF)
private val BottomUnselectedColor = Color(0xFF635F73)
private val BottomIconInactiveColor = Color(0xFF5D596C)

@Composable
fun Homepage() {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    var selectedHomeSubTab by remember { mutableIntStateOf(0) } // 0 = Explore, 1 = Me
    var showSearch by remember { mutableStateOf(false) }
    var showDemoGamingEvents by remember { mutableStateOf(false) }
    var leaderboardTab by remember { mutableStateOf<String?>(null) }
    var openedMeSubPage by remember { mutableStateOf<String?>(null) }
    var openedRoom by remember { mutableStateOf<HomeRoomItem?>(null) }
    var openedMeMenu by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = PageBackgroundColor
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PageDarkThemeBrush)
        ) {
            if (openedMeMenu == "Wallet") {
                WalletPage(onBack = { openedMeMenu = null })
            } else if (openedMeMenu == "Level") {
                LevelPage(onBack = { openedMeMenu = null })
            } else if (openedMeMenu == "Medal") {
                MedalPage(onBack = { openedMeMenu = null })
            } else if (openedMeMenu == "Dress") {
                DressPage(onBack = { openedMeMenu = null })
            } else if (openedMeMenu == "Bag") {
                BagPage(onBack = { openedMeMenu = null })
            } else if (openedMeMenu == "Language") {
                LanguagePage(onBack = { openedMeMenu = null })
            } else if (openedMeSubPage == "Settings") {
                SettingsPage(onBack = { openedMeSubPage = null })
            } else if (openedMeSubPage == "Help & Feedback") {
                HelpFeedbackPage(onBack = { openedMeSubPage = null })
            } else if (openedRoom != null) {
                val room = openedRoom!!
                RoomPage(
                    roomTitle = room.title,
                    roomId = room.roomNo,
                    onlineCount = room.onlineCount,
                    coverUrl = room.coverUrl,
                    coverColors = room.coverColors,
                    onBack = { openedRoom = null }
                )
            } else if (leaderboardTab != null) {
                LeaderboardPage(
                    initialTab = leaderboardTab ?: "rich",
                    onBack = { leaderboardTab = null }
                )
            } else if (showDemoGamingEvents) {
                DemoGamingAndEventsPage(onBack = { showDemoGamingEvents = false })
            } else if (showSearch) {
                SearchPage(onBack = { showSearch = false })
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (pagerState.currentPage == 0) {
                        HomeTopHeader(
                            selectedSubTab = selectedHomeSubTab,
                            onSubTabSelect = { selectedHomeSubTab = it },
                            onCheckInClick = { /* TODO: Open daily check-in */ },
                            onSearchClick = { showSearch = true },
                            onCreateRoomClick = { /* TODO: Open create/my room */ }
                        )
                    }

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { page ->
                        when (page) {
                            0 -> HomeContent(
                                selectedSubTab = selectedHomeSubTab,
                                onLeaderboardTab = { leaderboardTab = it },
                                onRoomClick = { openedRoom = it },
                                onDemoGamesClick = { showDemoGamingEvents = true }
                            )
                            1 -> MessagePage()
                            2 -> MePage(
                                onWalletClick = { openedMeMenu = "Wallet" },
                                onLevelClick = { openedMeMenu = "Level" },
                                onMedalClick = { openedMeMenu = "Medal" },
                                onDressClick = { openedMeMenu = "Dress" },
                                onBagClick = { openedMeMenu = "Bag" },
                                onLanguageClick = { openedMeMenu = "Language" },
                                onSettingClick = { openedMeSubPage = "Settings" },
                                onHelpFeedbackClick = { openedMeSubPage = "Help & Feedback" }
                            )
                        }
                    }
                }

                // Fixed bottom edge-to-edge bar (no float, no round corners)
                CustomBottomNavBar(
                    selectedIndex = pagerState.currentPage,
                    onSelect = { index ->
                        scope.launch { pagerState.animateScrollToPage(index) }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun CustomBottomNavBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BottomBarBackgroundColor)
            .navigationBarsPadding()
    ) {
        // Subtle top border line for clean edge-to-edge look
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(BottomBarTopBorderColor)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                BottomVectorNavItem(
                    tab = tab,
                    selected = selectedIndex == index,
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomVectorNavItem(
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = remember { Animatable(if (selected) 1.06f else 0.96f) }

    LaunchedEffect(selected) {
        if (selected) {
            scale.snapTo(0.84f)
            scale.animateTo(
                targetValue = 1.06f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        } else {
            scale.animateTo(
                targetValue = 0.96f,
                animationSpec = tween(durationMillis = 150)
            )
        }
    }

    Column(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                },
            contentAlignment = Alignment.Center
        ) {
            BottomNavCanvasIcon(
                iconType = tab.iconType,
                selected = selected,
                modifier = Modifier.size(28.dp)
            )
        }

        Text(
            text = tab.label,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) BottomSelectedColor else BottomUnselectedColor,
            maxLines = 1
        )
    }
}

@Composable
private fun BottomNavCanvasIcon(
    iconType: NavIconType,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Inactive: pure grey | Active (on click): Blue -> Purple -> Pink gradient
        val mainBrush: Brush = if (selected) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF4B8DFF),
                    Color(0xFFA955F7),
                    Color(0xFFFF5EC4)
                ),
                start = Offset(w * 0.10f, h * 0.10f),
                end = Offset(w * 0.90f, h * 0.90f)
            )
        } else {
            SolidColor(BottomIconInactiveColor)
        }

        val glowBrush: Brush? = if (selected) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF4B8DFF).copy(alpha = 0.28f),
                    Color(0xFFA955F7).copy(alpha = 0.28f),
                    Color(0xFFFF5EC4).copy(alpha = 0.28f)
                ),
                start = Offset(w * 0.10f, h * 0.10f),
                end = Offset(w * 0.90f, h * 0.90f)
            )
        } else {
            null
        }

        when (iconType) {
            NavIconType.HOME -> drawHomeSparkleIcon(mainBrush, glowBrush)
            NavIconType.MESSAGE -> drawMessageSparkleIcon(mainBrush, glowBrush)
            NavIconType.ME -> drawMeSparkleIcon(mainBrush, glowBrush)
        }
    }
}

private fun buildFourPointSparklePath(
    cx: Float,
    cy: Float,
    radius: Float
): Path {
    val ctrl = radius * 0.12f
    return Path().apply {
        moveTo(cx, cy - radius)
        quadraticTo(cx + ctrl, cy - ctrl, cx + radius, cy)
        quadraticTo(cx + ctrl, cy + ctrl, cx, cy + radius)
        quadraticTo(cx - ctrl, cy + ctrl, cx - radius, cy)
        quadraticTo(cx - ctrl, cy - ctrl, cx, cy - radius)
        close()
    }
}

// 3rd image jaisa Home icon (rounded house + top-right sparkle + inner curved smile)
private fun DrawScope.drawHomeSparkleIcon(
    brush: Brush,
    glowBrush: Brush?
) {
    val w = size.width
    val h = size.height
    val strokeWidth = w * 0.105f
    val strokeStyle = Stroke(
        width = strokeWidth,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val glowStyle = Stroke(
        width = strokeWidth * 2.1f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    val housePath = Path().apply {
        // Start just right of top peak, trace left -> down -> bottom -> up right wall
        moveTo(w * 0.52f, h * 0.17f)
        quadraticTo(w * 0.47f, h * 0.13f, w * 0.41f, h * 0.17f)
        lineTo(w * 0.21f, h * 0.33f)
        quadraticTo(w * 0.15f, h * 0.38f, w * 0.15f, h * 0.46f)
        lineTo(w * 0.15f, h * 0.72f)
        quadraticTo(w * 0.15f, h * 0.87f, w * 0.30f, h * 0.87f)
        lineTo(w * 0.67f, h * 0.87f)
        quadraticTo(w * 0.82f, h * 0.87f, w * 0.82f, h * 0.72f)
        lineTo(w * 0.82f, h * 0.47f)
    }

    val smilePath = Path().apply {
        moveTo(w * 0.36f, h * 0.66f)
        cubicTo(
            w * 0.47f, h * 0.68f,
            w * 0.55f, h * 0.63f,
            w * 0.58f, h * 0.54f
        )
        lineTo(w * 0.61f, h * 0.55f)
    }

    val sparklePath = buildFourPointSparklePath(
        cx = w * 0.74f,
        cy = h * 0.26f,
        radius = w * 0.155f
    )

    if (glowBrush != null) {
        drawPath(path = housePath, brush = glowBrush, style = glowStyle)
        drawPath(path = smilePath, brush = glowBrush, style = glowStyle)
        drawPath(path = sparklePath, brush = glowBrush, style = glowStyle)
    }

    drawPath(path = housePath, brush = brush, style = strokeStyle)
    drawPath(path = smilePath, brush = brush, style = strokeStyle)
    drawPath(path = sparklePath, brush = brush)
}

// 2nd image jaisa Message icon (chat bubble + bottom-right tail + top-right sparkle + 2 inner eyes)
private fun DrawScope.drawMessageSparkleIcon(
    brush: Brush,
    glowBrush: Brush?
) {
    val w = size.width
    val h = size.height
    val strokeWidth = w * 0.102f
    val strokeStyle = Stroke(
        width = strokeWidth,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val glowStyle = Stroke(
        width = strokeWidth * 2.1f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    val cx = w * 0.47f
    val cy = h * 0.51f
    val r = w * 0.34f
    val oval = Rect(cx - r, cy - r, cx + r, cy + r)

    val bubblePath = Path().apply {
        // Right side below sparkle down to tail start (42 deg)
        arcTo(
            rect = oval,
            startAngleDegrees = 2f,
            sweepAngleDegrees = 40f,
            forceMoveTo = true
        )
        // Smooth rounded speech bubble tail at bottom-right
        cubicTo(
            w * 0.69f, h * 0.77f,
            w * 0.79f, h * 0.81f,
            w * 0.76f, h * 0.85f
        )
        cubicTo(
            w * 0.73f, h * 0.89f,
            w * 0.64f, h * 0.86f,
            w * 0.586f, h * 0.830f
        )
        // Bottom -> Left -> Top arc stopping before top-right sparkle
        arcTo(
            rect = oval,
            startAngleDegrees = 70f,
            sweepAngleDegrees = 212f,
            forceMoveTo = false
        )
    }

    val sparklePath = buildFourPointSparklePath(
        cx = w * 0.73f,
        cy = h * 0.27f,
        radius = w * 0.155f
    )

    if (glowBrush != null) {
        drawPath(path = bubblePath, brush = glowBrush, style = glowStyle)
        drawPath(path = sparklePath, brush = glowBrush, style = glowStyle)
    }

    drawPath(path = bubblePath, brush = brush, style = strokeStyle)
    drawPath(path = sparklePath, brush = brush)

    // Two small vertical inner chat eyes (||)
    val eyeWidth = w * 0.095f
    val eyeHeight = h * 0.175f
    val eyeRadius = CornerRadius(w * 0.025f, w * 0.025f)

    drawRoundRect(
        brush = brush,
        topLeft = Offset(w * 0.30f, h * 0.47f),
        size = Size(eyeWidth, eyeHeight),
        cornerRadius = eyeRadius
    )
    drawRoundRect(
        brush = brush,
        topLeft = Offset(w * 0.44f, h * 0.45f),
        size = Size(eyeWidth, eyeHeight),
        cornerRadius = eyeRadius
    )
}

// 1st image jaisa Me icon (profile head + top-right sparkle + rounded shoulder base, NO red dot)
private fun DrawScope.drawMeSparkleIcon(
    brush: Brush,
    glowBrush: Brush?
) {
    val w = size.width
    val h = size.height
    val strokeWidth = w * 0.102f
    val strokeStyle = Stroke(
        width = strokeWidth,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val glowStyle = Stroke(
        width = strokeWidth * 2.1f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    val cx = w * 0.48f
    val cy = h * 0.39f
    val r = w * 0.22f
    val headRect = Rect(cx - r, cy - r, cx + r, cy + r)

    val headPath = Path().apply {
        arcTo(
            rect = headRect,
            startAngleDegrees = 14f,
            sweepAngleDegrees = 258f,
            forceMoveTo = true
        )
    }

    val shoulderPath = Path().apply {
        moveTo(w * 0.48f, h * 0.62f)
        cubicTo(
            w * 0.66f, h * 0.62f,
            w * 0.76f, h * 0.67f,
            w * 0.76f, h * 0.76f
        )
        cubicTo(
            w * 0.76f, h * 0.84f,
            w * 0.70f, h * 0.88f,
            w * 0.62f, h * 0.88f
        )
        lineTo(w * 0.34f, h * 0.88f)
        cubicTo(
            w * 0.26f, h * 0.88f,
            w * 0.20f, h * 0.84f,
            w * 0.20f, h * 0.76f
        )
        cubicTo(
            w * 0.20f, h * 0.67f,
            w * 0.30f, h * 0.62f,
            w * 0.48f, h * 0.62f
        )
        close()
    }

    val sparklePath = buildFourPointSparklePath(
        cx = w * 0.72f,
        cy = h * 0.23f,
        radius = w * 0.145f
    )

    if (glowBrush != null) {
        drawPath(path = headPath, brush = glowBrush, style = glowStyle)
        drawPath(path = shoulderPath, brush = glowBrush, style = glowStyle)
        drawPath(path = sparklePath, brush = glowBrush, style = glowStyle)
    }

    drawPath(path = headPath, brush = brush, style = strokeStyle)
    drawPath(path = shoulderPath, brush = brush, style = strokeStyle)
    drawPath(path = sparklePath, brush = brush)
}

@Composable
private fun HomeTopHeader(
    selectedSubTab: Int,
    onSubTabSelect: (Int) -> Unit,
    onCheckInClick: () -> Unit,
    onSearchClick: () -> Unit,
    onCreateRoomClick: () -> Unit
) {
    val meInteraction = remember { MutableInteractionSource() }
    val exploreInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(54.dp)
            .padding(horizontal = 14.dp)
    ) {
        // Left corner: Me, Explore text tabs
        Row(
            modifier = Modifier.align(Alignment.CenterStart),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Me",
                fontSize = if (selectedSubTab == 1) 20.sp else 17.sp,
                fontWeight = if (selectedSubTab == 1) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selectedSubTab == 1) Color.White else Color(0xFF9E99AD),
                modifier = Modifier.clickable(
                    interactionSource = meInteraction,
                    indication = null
                ) { onSubTabSelect(1) }
            )
            Text(
                text = "Explore",
                fontSize = if (selectedSubTab == 0) 20.sp else 17.sp,
                fontWeight = if (selectedSubTab == 0) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selectedSubTab == 0) Color.White else Color(0xFF9E99AD),
                modifier = Modifier.clickable(
                    interactionSource = exploreInteraction,
                    indication = null
                ) { onSubTabSelect(0) }
            )
        }

        // Right corner: Calendar Check-in + House + Search icons
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalendarCheckInOutlineIconButton(
                onClick = onCheckInClick
            )
            HousePlusOutlineIconButton(
                onClick = onCreateRoomClick
            )
            SearchOutlineIconButton(
                onClick = onSearchClick
            )
        }
    }
}

@Composable
private fun SimpleTopHeader(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(54.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
private fun CalendarCheckInOutlineIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val w = this.size.width
            val h = this.size.height
            val iconColor = Color.White
            val stroke = w * 0.092f

            // Calendar rounded outline box
            drawRoundRect(
                color = iconColor,
                topLeft = Offset(w * 0.14f, h * 0.22f),
                size = Size(w * 0.72f, h * 0.66f),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                style = Stroke(width = stroke)
            )

            // Top calendar binding rings
            drawLine(
                color = iconColor,
                start = Offset(w * 0.33f, h * 0.12f),
                end = Offset(w * 0.33f, h * 0.28f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = iconColor,
                start = Offset(w * 0.67f, h * 0.12f),
                end = Offset(w * 0.67f, h * 0.28f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )

            // Top horizontal header line
            drawLine(
                color = iconColor,
                start = Offset(w * 0.16f, h * 0.42f),
                end = Offset(w * 0.84f, h * 0.42f),
                strokeWidth = stroke * 0.9f,
                cap = StrokeCap.Round
            )

            // Check-in checkmark inside calendar
            val checkPath = Path().apply {
                moveTo(w * 0.35f, h * 0.64f)
                lineTo(w * 0.46f, h * 0.74f)
                lineTo(w * 0.66f, h * 0.54f)
            }
            drawPath(
                path = checkPath,
                color = iconColor,
                style = Stroke(
                    width = stroke,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

@Composable
private fun SearchOutlineIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val w = this.size.width
            val h = this.size.height
            val iconColor = Color.White
            val stroke = w * 0.095f

            drawCircle(
                color = iconColor,
                radius = w * 0.30f,
                center = Offset(w * 0.44f, h * 0.44f),
                style = Stroke(width = stroke)
            )
            drawLine(
                color = iconColor,
                start = Offset(w * 0.66f, h * 0.66f),
                end = Offset(w * 0.87f, h * 0.87f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun HousePlusOutlineIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val w = this.size.width
            val h = this.size.height
            val iconColor = Color.White
            val stroke = w * 0.092f

            // Roof chevron with rounded peak & rounded caps
            val roofPath = Path().apply {
                moveTo(w * 0.12f, h * 0.44f)
                lineTo(w * 0.46f, h * 0.17f)
                quadraticTo(w * 0.50f, h * 0.14f, w * 0.54f, h * 0.17f)
                lineTo(w * 0.88f, h * 0.44f)
            }
            drawPath(
                path = roofPath,
                color = iconColor,
                style = Stroke(
                    width = stroke,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Separate rounded-bottom U-shaped house body
            val bodyPath = Path().apply {
                moveTo(w * 0.21f, h * 0.54f)
                lineTo(w * 0.21f, h * 0.71f)
                quadraticTo(w * 0.21f, h * 0.86f, w * 0.36f, h * 0.86f)
                lineTo(w * 0.64f, h * 0.86f)
                quadraticTo(w * 0.79f, h * 0.86f, w * 0.79f, h * 0.71f)
                lineTo(w * 0.79f, h * 0.54f)
            }
            drawPath(
                path = bodyPath,
                color = iconColor,
                style = Stroke(
                    width = stroke,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Center plus sign inside house
            drawLine(
                color = iconColor,
                start = Offset(w * 0.50f, h * 0.43f),
                end = Offset(w * 0.50f, h * 0.71f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = iconColor,
                start = Offset(w * 0.36f, h * 0.57f),
                end = Offset(w * 0.64f, h * 0.57f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun HomeContent(
    selectedSubTab: Int,
    onLeaderboardTab: (String) -> Unit,
    onRoomClick: (HomeRoomItem) -> Unit,
    onDemoGamesClick: () -> Unit
) {
    if (selectedSubTab == 1) {
        MinePage()
        return
    }

    var selectedFilterIndex by remember { mutableIntStateOf(0) } // 0 = Popular, 1 = New
    val displayRooms = remember(selectedFilterIndex) {
        if (selectedFilterIndex == 0) sampleRooms else sampleRooms.reversed()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ImagePromoBanner(onClick = onDemoGamesClick)
        DemoGamesEntryCard(onClick = onDemoGamesClick)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {
            RankingImageCard(
                contentDescription = "Rich",
                imageUrl = RICH_CARD_IMAGE_URL,
                avatarUrls = RICH_CARD_AVATARS,
                modifier = Modifier.weight(1f),
                onClick = { onLeaderboardTab("rich") }
            )

            RankingImageCard(
                contentDescription = "Charm",
                imageUrl = CHARM_CARD_IMAGE_URL,
                avatarUrls = CHARM_CARD_AVATARS,
                modifier = Modifier.weight(1f),
                onClick = { onLeaderboardTab("charm") }
            )

            RankingImageCard(
                contentDescription = "Room",
                imageUrl = ROOM_CARD_IMAGE_URL,
                avatarUrls = ROOM_CARD_AVATARS,
                modifier = Modifier.weight(1f),
                onClick = { onLeaderboardTab("room") }
            )
        }

        // Popular / New Pill Tabs (compact width & height, same glossy gold & dark pill)
        PopularNewPillTabsRow(
            selectedIndex = selectedFilterIndex,
            onSelect = { selectedFilterIndex = it }
        )

        // Square Room Cards Grid:
        // First 3 rooms (2nd image jaisa): 1 big square left + 2 small squares stacked right
        // Uske baad 2 square rooms per row: (4,5), (6,7), aur (8) ek column mein
        SquareRoomsGridSection(
            rooms = displayRooms,
            onRoomClick = onRoomClick
        )

        // Extra bottom space so last room card scrolls cleanly above fixed bottom bar
        Spacer(
            modifier = Modifier
                .navigationBarsPadding()
                .height(74.dp)
        )
    }
}

@Composable
private fun PopularNewPillTabsRow(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val pillShape = RoundedCornerShape(50)
    val popularInteraction = remember { MutableInteractionSource() }
    val newInteraction = remember { MutableInteractionSource() }
    val popularSelected = selectedIndex == 0
    val newSelected = selectedIndex == 1

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Popular Pill (width & height thodi kam)
        Row(
            modifier = Modifier
                .clip(pillShape)
                .then(
                    if (popularSelected) {
                        Modifier
                            .background(SelectedGoldPillBrush, pillShape)
                            .border(1.dp, SelectedGoldPillBorder, pillShape)
                    } else {
                        Modifier.background(UnselectedDarkPillBg, pillShape)
                    }
                )
                .clickable(
                    interactionSource = popularInteraction,
                    indication = null
                ) { onSelect(0) }
                .padding(horizontal = 13.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "🔥",
                fontSize = 13.sp
            )
            Text(
                text = "Popular",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (popularSelected) SelectedGoldPillText else UnselectedDarkPillText,
                maxLines = 1
            )
        }

        // New Pill (width & height thodi kam)
        Box(
            modifier = Modifier
                .clip(pillShape)
                .then(
                    if (newSelected) {
                        Modifier
                            .background(SelectedGoldPillBrush, pillShape)
                            .border(1.dp, SelectedGoldPillBorder, pillShape)
                    } else {
                        Modifier.background(UnselectedDarkPillBg, pillShape)
                    }
                )
                .clickable(
                    interactionSource = newInteraction,
                    indication = null
                ) { onSelect(1) }
                .padding(horizontal = 14.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "New",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (newSelected) SelectedGoldPillText else UnselectedDarkPillText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SquareRoomsGridSection(
    rooms: List<HomeRoomItem>,
    onRoomClick: (HomeRoomItem) -> Unit
) {
    val gridGap = 8.dp
    val topThree = rooms.take(3)
    val remainingRooms = rooms.drop(3)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gridGap)
    ) {
        // Top 3 Rooms: Left 1 big square, Right 2 stacked small squares (no frame)
        if (topThree.size >= 3) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val smallSquareSize = (maxWidth - gridGap * 2) / 3f
                val bigSquareSize = smallSquareSize * 2f + gridGap

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gridGap)
                ) {
                    SquareRoomCard(
                        room = topThree[0],
                        isLarge = true,
                        isCompact = false,
                        onClick = { onRoomClick(topThree[0]) },
                        modifier = Modifier.size(bigSquareSize)
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(gridGap)
                    ) {
                        SquareRoomCard(
                            room = topThree[1],
                            isLarge = false,
                            isCompact = true,
                            onClick = { onRoomClick(topThree[1]) },
                            modifier = Modifier.size(smallSquareSize)
                        )
                        SquareRoomCard(
                            room = topThree[2],
                            isLarge = false,
                            isCompact = true,
                            onClick = { onRoomClick(topThree[2]) },
                            modifier = Modifier.size(smallSquareSize)
                        )
                    }
                }
            }
        }

        // Remaining Rooms (4,5 in row 1 | 6,7 in row 2 | 8 in column 1 of row 3)
        remainingRooms.chunked(2).forEach { rowRooms ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gridGap)
            ) {
                SquareRoomCard(
                    room = rowRooms[0],
                    isLarge = false,
                    isCompact = false,
                    onClick = { onRoomClick(rowRooms[0]) },
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                )

                if (rowRooms.size > 1) {
                    SquareRoomCard(
                        room = rowRooms[1],
                        isLarge = false,
                        isCompact = false,
                        onClick = { onRoomClick(rowRooms[1]) },
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SquareRoomCard(
    room: HomeRoomItem,
    isLarge: Boolean,
    isCompact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(12.dp)
    val imageRequest = remember(room.coverUrl) {
        ImageRequest.Builder(context)
            .data(room.coverUrl)
            .crossfade(true)
            .build()
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = 2.dp,
                shape = shape,
                ambientColor = Color(0x18000000),
                spotColor = Color(0x18000000)
            )
            .clip(shape)
            .background(Brush.linearGradient(room.coverColors))
            .clickable(onClick = onClick)
    ) {
        // Default Fake Room DP Image
        if (!room.coverUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageRequest,
                contentDescription = room.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Smooth bottom dark gradient for clear text readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(fraction = 0.55f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        // Top-right music track + value only (pill background hata diya)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(if (isCompact) 6.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AudioWaveIcon(
                color = Color.White,
                modifier = Modifier.size(
                    width = if (isCompact) 10.dp else 12.dp,
                    height = if (isCompact) 9.dp else 11.dp
                )
            )
            Text(
                text = room.onlineCount.toString(),
                fontSize = when {
                    isLarge -> 12.sp
                    isCompact -> 10.sp
                    else -> 11.sp
                },
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1
            )
        }

        // Room name only, bottom-left
        Text(
            text = room.title,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(
                    horizontal = if (isCompact) 6.dp else 9.dp,
                    vertical = if (isCompact) 6.dp else 8.dp
                ),
            fontSize = when {
                isLarge -> 15.5.sp
                isCompact -> 11.5.sp
                else -> 13.5.sp
            },
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AudioWaveIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barWidth = size.width * 0.22f
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

        val h1 = size.height * 0.55f
        val h2 = size.height * 0.95f
        val h3 = size.height * 0.65f

        drawRoundRect(
            color = color,
            topLeft = Offset(0f, size.height - h1),
            size = Size(barWidth, h1),
            cornerRadius = radius
        )
        drawRoundRect(
            color = color,
            topLeft = Offset((size.width - barWidth) / 2f, size.height - h2),
            size = Size(barWidth, h2),
            cornerRadius = radius
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width - barWidth, size.height - h3),
            size = Size(barWidth, h3),
            cornerRadius = radius
        )
    }
}

@Composable
private fun DemoGamesEntryCard(onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF251B43), Color(0xFF171324))
                )
            )
            .border(1.dp, Color(0xFF3B2C5A), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Games & Events",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF7EFFF)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Play games and explore events",
                fontSize = 12.sp,
                color = Color(0xFFB8AECF)
            )
        }
        Text(
            text = "OPEN  ›",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE9A8FF)
        )
    }
}

@Composable
private fun ImagePromoBanner(onClick: () -> Unit) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(6.dp)
    val bannerRequest = remember {
        ImageRequest.Builder(context)
            .data(BANNER_IMAGE_URL)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = bannerRequest,
            contentDescription = "Promo Banner",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        // Bottom white active dot indicator
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(14.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.45f))
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.45f))
            )
        }
    }
}

@Composable
private fun RankingImageCard(
    contentDescription: String,
    imageUrl: String,
    avatarUrls: List<String>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageRequest = remember(imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = modifier
            .wrapContentHeight()
            .clickable(onClick = onClick)
    ) {
        // Original height & aspect ratio, no stretching or cropping
        AsyncImage(
            model = imageRequest,
            contentDescription = contentDescription,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        )

        // Bottom-left corner: 3 layered overlapping circle avatars
        LayeredRankingAvatars(
            avatarUrls = avatarUrls,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, bottom = 6.dp)
        )
    }
}

@Composable
private fun LayeredRankingAvatars(
    avatarUrls: List<String>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val avatarSize = 20.dp
    val overlapStep = 13.dp
    val displayAvatars = avatarUrls.take(3)
    val totalWidth = if (displayAvatars.isEmpty()) 0.dp else {
        avatarSize + overlapStep * (displayAvatars.size - 1)
    }

    Box(
        modifier = modifier
            .width(totalWidth)
            .height(avatarSize)
    ) {
        // Reverse order mein draw kiya hai taaki 1st avatar top layer par rahe (layer-wise)
        displayAvatars.indices.reversed().forEach { index ->
            val url = displayAvatars[index]
            val avatarRequest = remember(url) {
                ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(true)
                    .build()
            }

            AsyncImage(
                model = avatarRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .offset(x = overlapStep * index)
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(Color(0xFF3A342C))
                    .border(1.2.dp, Color.White, CircleShape)
            )
        }
    }
}
