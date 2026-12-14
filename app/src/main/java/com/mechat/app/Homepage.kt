package com.mechat.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.launch

private const val BASE_ICON_URL = "https://raw.githubusercontent.com/khaiwilsan676-alt/Me-chat/main/"

private const val TOP_BG_IMAGE_URL =
    "${BASE_ICON_URL}public/file_000000006c9c8211a0e9c5de09468690.png"
private const val BANNER_IMAGE_URL =
    "${BASE_ICON_URL}public/file_000000003f988211b4d722b81c32d3da.png"
private const val RICH_CARD_IMAGE_URL =
    "${BASE_ICON_URL}public/IMG_20261206_125806.png"
private const val CHARM_CARD_IMAGE_URL =
    "${BASE_ICON_URL}public/IMG_20261206_125746.png"
private const val ROOM_CARD_IMAGE_URL =
    "${BASE_ICON_URL}public/IMG_20261206_125709.png"

private val PageBackgroundColor = Color(0xFFF6F6F8)

private data class MainTab(
    val label: String,
    val imageUrl: String
)

private val tabs = listOf(
    MainTab("Home", "${BASE_ICON_URL}public/IMG_20261205_165847.png"),
    MainTab("Discover", "${BASE_ICON_URL}public/IMG_20261205_165923.png"),
    MainTab("Message", "${BASE_ICON_URL}public/IMG_20261205_165954.png"),
    MainTab("Me", "${BASE_ICON_URL}public/IMG_20261205_170015.png")
)

// Grayscale filter for unselected colorless icons
private val ColorlessFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) }
)

// Bottom bar: Warm cream-gold gradient
private val BottomBarBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFFFDF7),
        Color(0xFFF3E2BC)
    )
)
private val BottomSelectedColor = Color(0xFF9C691C)
private val BottomUnselectedColor = Color(0xFFA8997E)

@Composable
fun Homepage() {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    var selectedHomeSubTab by remember { mutableIntStateOf(0) } // 0 = Chatroom, 1 = Mine
    var showSearch by remember { mutableStateOf(false) }
    var leaderboardTab by remember { mutableStateOf<String?>(null) }
    var openedMeSubPage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = PageBackgroundColor,
        bottomBar = {
            if (!showSearch && leaderboardTab == null && openedMeSubPage == null) {
                CustomBottomNavBar(
                    selectedIndex = pagerState.currentPage,
                    onSelect = { index ->
                        scope.launch { pagerState.animateScrollToPage(index) }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Top background image at back (original height, no crop, bottom 5% fade)
            TopBackgroundImageLayer(
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Header + Page content overlapping directly on top of the top background image
            if (openedMeSubPage == "Settings") {
                SettingsPage(onBack = { openedMeSubPage = null })
            } else if (openedMeSubPage == "Help & Feedback") {
                HelpFeedbackPage(onBack = { openedMeSubPage = null })
            } else if (leaderboardTab != null) {
                LeaderboardPage(
                    initialTab = leaderboardTab ?: "rich",
                    onBack = { leaderboardTab = null }
                )
            } else if (showSearch) {
                SearchPage(onBack = { showSearch = false })
            } else Column(modifier = Modifier.fillMaxSize()) {
                if (pagerState.currentPage == 0) {
                    HomeTopHeader(
                        selectedSubTab = selectedHomeSubTab,
                        onSubTabSelect = { selectedHomeSubTab = it },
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
                            onLeaderboardTab = { leaderboardTab = it }
                        )
                        1 -> DiscoverPage()
                        2 -> MessagePage()
                        3 -> MePage(
                            onSettingClick = { openedMeSubPage = "Settings" },
                            onHelpFeedbackClick = { openedMeSubPage = "Help & Feedback" }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBackgroundImageLayer(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bgRequest = remember {
        ImageRequest.Builder(context)
            .data(TOP_BG_IMAGE_URL)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        // Original height, no crop
        AsyncImage(
            model = bgRequest,
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        )

        // Same soft dim + fade treatment used by the Me page (no blue overlay).
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.32f to PageBackgroundColor.copy(alpha = 0.14f),
                        0.62f to PageBackgroundColor.copy(alpha = 0.58f),
                        0.85f to PageBackgroundColor.copy(alpha = 0.90f),
                        1.0f to PageBackgroundColor
                    )
                )
        )
    }
}

@Composable
private fun CustomBottomNavBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BottomBarBrush)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 8.dp),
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

@Composable
private fun BottomImageNavItem(
    tab: MainTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }

    val scale = remember { Animatable(if (selected) 1.15f else 0.90f) }
    val shineProgress = remember { Animatable(-1f) }

    LaunchedEffect(selected) {
        if (selected) {
            // Choti se badi (zoom-up bounce on select)
            scale.snapTo(0.70f)
            launch {
                scale.animateTo(
                    targetValue = 1.15f,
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
                targetValue = 0.90f,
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
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = tab.label,
                contentScale = ContentScale.Fit,
                colorFilter = if (selected) null else ColorlessFilter,
                alpha = if (selected) 1f else 0.72f,
                modifier = Modifier
                    .size(33.dp)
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
            fontSize = 11.sp,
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
    onSearchClick: () -> Unit,
    onCreateRoomClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(54.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Chatroom",
                fontSize = if (selectedSubTab == 0) 21.sp else 17.sp,
                fontWeight = if (selectedSubTab == 0) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selectedSubTab == 0) Color(0xFF181613) else Color(0xFF837D73),
                modifier = Modifier.clickable { onSubTabSelect(0) }
            )
            Text(
                text = "Mine",
                fontSize = if (selectedSubTab == 1) 21.sp else 17.sp,
                fontWeight = if (selectedSubTab == 1) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (selectedSubTab == 1) Color(0xFF181613) else Color(0xFF837D73),
                modifier = Modifier.clickable { onSubTabSelect(1) }
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GoldenSearchIconButton(onClick = onSearchClick)
            GoldenHousePlusIconButton(onClick = onCreateRoomClick)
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
private fun GoldenSearchIconButton(
    onClick: () -> Unit,
    size: Dp = 36.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFECB6),
                        Color(0xFFE7AA44),
                        Color(0xFFF6CB70)
                    )
                )
            )
            .border(1.2.dp, Color(0xFF9C7232), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            drawCircle(
                color = Color(0x66FFF8DC),
                radius = w * 0.42f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = w * 0.04f)
            )

            val iconColor = Color(0xFF8B4B06)
            drawCircle(
                color = iconColor,
                radius = w * 0.185f,
                center = Offset(w * 0.45f, h * 0.45f),
                style = Stroke(width = w * 0.085f)
            )
            drawLine(
                color = iconColor,
                start = Offset(w * 0.59f, h * 0.59f),
                end = Offset(w * 0.73f, h * 0.73f),
                strokeWidth = w * 0.095f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun GoldenHousePlusIconButton(
    onClick: () -> Unit,
    size: Dp = 36.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(2.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFECB6),
                        Color(0xFFE5A53E),
                        Color(0xFFF6CB72)
                    )
                )
            )
            .border(1.2.dp, Color(0xFF9C7232), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            drawCircle(
                color = Color(0x66FFF8DC),
                radius = w * 0.42f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = w * 0.04f)
            )

            val housePath = Path().apply {
                moveTo(w * 0.50f, h * 0.24f)
                lineTo(w * 0.75f, h * 0.44f)
                lineTo(w * 0.75f, h * 0.68f)
                quadraticTo(w * 0.75f, h * 0.74f, w * 0.68f, h * 0.74f)
                lineTo(w * 0.32f, h * 0.74f)
                quadraticTo(w * 0.25f, h * 0.74f, w * 0.25f, h * 0.68f)
                lineTo(w * 0.25f, h * 0.44f)
                close()
            }

            drawPath(
                path = housePath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF8C4403),
                        Color(0xFFC26D0A)
                    )
                )
            )

            val plusColor = Color(0xFFFFF8E1)
            val stroke = w * 0.075f
            drawLine(
                color = plusColor,
                start = Offset(w * 0.50f, h * 0.44f),
                end = Offset(w * 0.50f, h * 0.64f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = plusColor,
                start = Offset(w * 0.40f, h * 0.54f),
                end = Offset(w * 0.60f, h * 0.54f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun HomeContent(
    selectedSubTab: Int,
    onLeaderboardTab: (String) -> Unit
) {
    if (selectedSubTab == 1) {
        MinePage()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ImagePromoBanner(onClick = { /* TODO: Banner action */ })

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {
            RankingImageCard(
                title = "Rich",
                imageUrl = RICH_CARD_IMAGE_URL,
                modifier = Modifier.weight(1f),
                onClick = { onLeaderboardTab("rich") }
            )

            RankingImageCard(
                title = "Charm",
                imageUrl = CHARM_CARD_IMAGE_URL,
                modifier = Modifier.weight(1f),
                onClick = { onLeaderboardTab("charm") }
            )

            RankingImageCard(
                title = "Room",
                imageUrl = ROOM_CARD_IMAGE_URL,
                modifier = Modifier.weight(1f),
                onClick = { onLeaderboardTab("room") }
            )
        }

        AsyncImage(
            model = "${BASE_ICON_URL}public/IMG_20261213_215302.png",
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(55.dp)
                .height(26.dp)
                .padding(top = 2.dp)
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
    title: String,
    imageUrl: String,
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
            contentDescription = title,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        )

        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            style = TextStyle(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.55f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 4f
                )
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
        )
    }
}
