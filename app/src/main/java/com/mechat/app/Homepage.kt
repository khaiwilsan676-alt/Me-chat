package com.mechat.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.shape.GenericShape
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.launch

private const val BASE_ICON_URL = "https://raw.githubusercontent.com/khaiwilsan676-alt/Me-chat/main/"

private const val TOP_BG_IMAGE_URL =
    "${BASE_ICON_URL}public/file_000000001b9492118d6c52bee33a99b1.png"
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

// Grey page background + top image ke bottom 5% fade mixing ke liye
private val PageBackgroundColor = Color(0xFFF2F3F5)
private val TopImageBottomMixBrush = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color.Transparent,
        0.95f to Color.Transparent,
        1.0f to PageBackgroundColor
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

private data class MainTab(
    val label: String,
    val imageUrl: String
)

private val tabs = listOf(
    MainTab("Home", "${BASE_ICON_URL}public/IMG_20261223_210754.png"),
    MainTab("Message", "${BASE_ICON_URL}public/IMG_20261223_210732.png"),
    MainTab("Me", "${BASE_ICON_URL}public/IMG_20261223_210706.png")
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

// Grayscale filter for unselected colorless icons
private val ColorlessFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) }
)

private val SelectedTabDarkerFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToScale(0.85f, 0.85f, 0.85f, 1f) }
)

// Bottom bar: Yellow + White smooth mixing gradient
private val BottomBarYellowWhiteBrush = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xFFFFDF6B),
        0.52f to Color(0xFFFFF5CC),
        1.0f to Color.White
    )
)
private val BottomSelectedColor = Color(0xFF181613)
private val BottomUnselectedColor = Color(0xFF555555)

@Composable
fun Homepage() {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var selectedHomeSubTab by remember { mutableIntStateOf(0) } // 0 = Explore, 1 = Me
    var showSearch by remember { mutableStateOf(false) }
    var showDemoGamingEvents by remember { mutableStateOf(false) }
    var leaderboardTab by remember { mutableStateOf<String?>(null) }
    var openedMeSubPage by remember { mutableStateOf<String?>(null) }
    var openedRoom by remember { mutableStateOf<HomeRoomItem?>(null) }
    var openedMeMenu by remember { mutableStateOf<String?>(null) }

    val topBgRequest = remember {
        ImageRequest.Builder(context)
            .data(TOP_BG_IMAGE_URL)
            .crossfade(false)
            .build()
    }

    Scaffold(
        containerColor = PageBackgroundColor
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PageBackgroundColor)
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
                // Top background image (full bright, dim nahi hogi + bottom 5% smooth fade)
                // Saare top icons iske upar hi rahenge, kuch niche push nahi hoga
                if (pagerState.currentPage == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                    ) {
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .height(80.dp)
                        )

                        AsyncImage(
                            model = topBgRequest,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )

                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(TopImageBottomMixBrush)
                        )
                    }
                }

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

                // Floating curved-bump Yellow-White mixed pill bottom bar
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

private fun buildFloatingBottomBarPath(
    width: Float,
    height: Float,
    bumpHeight: Float,
    bumpCenterX: Float,
    bumpHalfWidth: Float
): Path {
    val pillHeight = (height - bumpHeight).coerceAtLeast(1f)
    val radius = pillHeight / 2f
    val minX = radius
    val maxX = (width - radius).coerceAtLeast(minX)
    val cx = bumpCenterX.coerceIn(minX, maxX)
    val x0 = (cx - bumpHalfWidth).coerceAtLeast(minX)
    val x1 = (cx + bumpHalfWidth).coerceAtMost(maxX)

    return Path().apply {
        moveTo(minX, bumpHeight)
        lineTo(x0, bumpHeight)

        // Smooth curved top bump rising above the selected tab
        cubicTo(
            x0 + (cx - x0) * 0.48f, bumpHeight,
            cx - (cx - x0) * 0.44f, 0f,
            cx, 0f
        )
        cubicTo(
            cx + (x1 - cx) * 0.44f, 0f,
            x1 - (x1 - cx) * 0.48f, bumpHeight,
            x1, bumpHeight
        )

        lineTo(maxX, bumpHeight)

        // Right capsule semicircle
        arcTo(
            rect = Rect(
                left = width - pillHeight,
                top = bumpHeight,
                right = width,
                bottom = height
            ),
            startAngleDegrees = -90f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false
        )

        lineTo(minX, height)

        // Left capsule semicircle
        arcTo(
            rect = Rect(
                left = 0f,
                top = bumpHeight,
                right = pillHeight,
                bottom = height
            ),
            startAngleDegrees = 90f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false
        )

        close()
    }
}

@Composable
private fun CustomBottomNavBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val bumpHeightDp = 16.dp
    val pillHeightDp = 68.dp
    val totalHeightDp = bumpHeightDp + pillHeightDp
    val rowHorizontalPadDp = 12.dp

    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bottomBarBumpIndex"
    )

    val bumpHeightPx = with(density) { bumpHeightDp.toPx() }
    val rowPadPx = with(density) { rowHorizontalPadDp.toPx() }
    val bumpHalfWidthPx = with(density) { 36.dp.toPx() }

    val barShape = remember(animatedIndex, bumpHeightPx, rowPadPx, bumpHalfWidthPx) {
        GenericShape { size, _ ->
            val usableWidth = (size.width - rowPadPx * 2f).coerceAtLeast(1f)
            val tabWidth = usableWidth / tabs.size.toFloat()
            val bumpCenterX = rowPadPx + tabWidth * (animatedIndex + 0.5f)
            addPath(
                buildFloatingBottomBarPath(
                    width = size.width,
                    height = size.height,
                    bumpHeight = bumpHeightPx,
                    bumpCenterX = bumpCenterX,
                    bumpHalfWidth = bumpHalfWidthPx
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeightDp)
        ) {
            // Floating Yellow-White mixed pill with curved bump & soft drop shadow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(
                        elevation = 12.dp,
                        shape = barShape,
                        ambientColor = Color(0x2A000000),
                        spotColor = Color(0x2A000000)
                    )
                    .background(BottomBarYellowWhiteBrush, barShape)
            )

            // Subtle outline around the pill + bump so it stays crisp
            Canvas(modifier = Modifier.fillMaxSize()) {
                val usableWidth = (size.width - rowPadPx * 2f).coerceAtLeast(1f)
                val tabWidth = usableWidth / tabs.size.toFloat()
                val bumpCenterX = rowPadPx + tabWidth * (animatedIndex + 0.5f)
                val path = buildFloatingBottomBarPath(
                    width = size.width,
                    height = size.height,
                    bumpHeight = bumpHeightPx,
                    bumpCenterX = bumpCenterX,
                    bumpHalfWidth = bumpHalfWidthPx
                )
                drawPath(
                    path = path,
                    color = Color(0x16000000),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Tab items row aligned inside the pill area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(pillHeightDp)
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = rowHorizontalPadDp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, tab ->
                    BottomImageNavItem(
                        tab = tab,
                        selected = selectedIndex == index,
                        onClick = { onSelect(index) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomImageNavItem(
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }

    val scale = remember { Animatable(if (selected) 1.18f else 0.92f) }
    val shineProgress = remember { Animatable(-1f) }
    val iconLiftOffset by animateDpAsState(
        targetValue = if (selected) (-10).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "iconLiftOffset"
    )

    LaunchedEffect(selected) {
        if (selected) {
            // Choti se badi (zoom-up bounce on select)
            scale.snapTo(0.75f)
            launch {
                scale.animateTo(
                    targetValue = 1.18f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            // Shine sweep strictly clipped to icon pixels
            shineProgress.snapTo(-0.5f)
            launch {
                shineProgress.animateTo(
                    targetValue = 1.7f,
                    animationSpec = tween(
                        durationMillis = 580,
                        easing = FastOutSlowInEasing
                    )
                )
            }
        } else {
            shineProgress.snapTo(-1f)
            scale.animateTo(
                targetValue = 0.92f,
                animationSpec = tween(durationMillis = 160)
            )
        }
    }

    val imageRequest = remember(tab.imageUrl) {
        ImageRequest.Builder(context)
            .data(tab.imageUrl)
            .crossfade(false)
            .build()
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
                .size(40.dp)
                .offset(y = iconLiftOffset),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = tab.label,
                contentScale = ContentScale.Fit,
                colorFilter = if (selected) null else ColorlessFilter,
                alpha = if (selected) 1f else 0.72f,
                modifier = Modifier
                    .size(34.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        // Offscreen layer keeps BlendMode.SrcAtop strictly inside icon pixels
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()
                        val p = shineProgress.value
                        if (selected && p in -0.5f..1.65f) {
                            val w = size.width
                            val h = size.height
                            val sweepX = w * p
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.85f),
                                        Color.Transparent
                                    ),
                                    start = Offset(sweepX - w * 0.45f, 0f),
                                    end = Offset(sweepX + w * 0.12f, h)
                                ),
                                blendMode = BlendMode.SrcAtop
                            )
                        }
                    }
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
                color = if (selectedSubTab == 1) Color(0xFF181613) else Color(0xFF837D73),
                modifier = Modifier.clickable(
                    interactionSource = meInteraction,
                    indication = null
                ) { onSubTabSelect(1) }
            )
            Text(
                text = "Explore",
                fontSize = if (selectedSubTab == 0) 20.sp else 17.sp,
                fontWeight = if (selectedSubTab == 0) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selectedSubTab == 0) Color(0xFF181613) else Color(0xFF837D73),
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
            color = Color(0xFF2B2620)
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
            val iconColor = Color(0xFF1F1F1F)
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
            val iconColor = Color(0xFF1F1F1F)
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
            val iconColor = Color(0xFF1F1F1F)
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

        // Extra bottom space so last room card scrolls cleanly above floating bottom bar
        Spacer(
            modifier = Modifier
                .navigationBarsPadding()
                .height(104.dp)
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
@Composable
private fun DemoGamesEntryCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF172B55), Color(0xFF6A315C))))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("DEMO GAMING & EVENTS", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Explore games and event experiences", color = Color.White.copy(alpha = 0.82f), fontSize = 11.sp)
        }
        Text("PLAY  ›", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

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
