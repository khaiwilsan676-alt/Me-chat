package com.mechat.app

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest

private const val ME_BASE_URL = "https://raw.githubusercontent.com/khaiwilsan676-alt/Me-chat/main/"

private const val ME_TOP_BG_URL =
    "${ME_BASE_URL}public/file_000000006c9c8211a0e9c5de09468690.png"
private const val VIP_BANNER_URL =
    "https://raw.githubusercontent.com/khaiwilsan676-alt/Khai-dev/main/public/IMG_20261210_135925.png"
private const val COINS_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261206_220642.png"
private const val BEANS_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261206_220706.png"

private const val LEVEL_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261206_221405.png"
private const val STORE_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261206_221425.png"
private const val MEDAL_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261206_221450.png"
private const val TASK_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261206_221508.png"

private val MePageBackground = Color(0xFFF6F6F8)

@Composable
fun MePage(
    userName: String = "Shubh",
    userId: String = "563021252",
    avatarUrl: String? = null,
    isMale: Boolean = true,
    friendsCount: Int = 0,
    followingCount: Int = 0,
    followersCount: Int = 0,
    visitorsCount: Int = 0,
    onEditProfileClick: () -> Unit = {},
    onVipClick: () -> Unit = {},
    onCoinsClick: () -> Unit = {},
    onBeansClick: () -> Unit = {},
    onLevelClick: () -> Unit = {},
    onStoreClick: () -> Unit = {},
    onMedalClick: () -> Unit = {},
    onTaskClick: () -> Unit = {},
    onHostCenterClick: () -> Unit = {},
    onInviteFriendsClick: () -> Unit = {},
    onSettingClick: () -> Unit = {},
    onNetworkTestClick: () -> Unit = {},
    onHelpFeedbackClick: () -> Unit = {},
    onAboutClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MePageBackground)
    ) {
        // Homepage wali top background image smoothly mixed into page background
        MeTopBlendedBackground(
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
                .padding(bottom = 18.dp)
        ) {
            // Top right edit pencil icon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                EditPencilIconButton(onClick = onEditProfileClick)
            }

            // Centered User Avatar + Name / Gender / Flag + ID
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MeAvatarCircle(avatarUrl = avatarUrl)

                Spacer(modifier = Modifier.height(8.dp))

                // Name + Gender Tag + Country Flag
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = userName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF141414)
                    )

                    GenderBadge(isMale = isMale)
                    IndiaFlagBadge()
                }

                Spacer(modifier = Modifier.height(4.dp))

                // ID + Copy icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            clipboardManager.setText(AnnotatedString(userId))
                            Toast.makeText(context, "ID Copied", Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "ID:$userId",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF444444)
                    )
                    CopySmallIcon()
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Friends / Following / Followers / Visitors Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatCounterItem(count = friendsCount, label = "Friends", modifier = Modifier.weight(1f))
                StatVerticalDivider()
                StatCounterItem(count = followingCount, label = "Following", modifier = Modifier.weight(1f))
                StatVerticalDivider()
                StatCounterItem(count = followersCount, label = "Followers", modifier = Modifier.weight(1f))
                StatVerticalDivider()
                StatCounterItem(count = visitorsCount, label = "Visitors", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // VIP Banner (5dp extra upar)
            VipImageBanner(
                onClick = onVipClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .negativeTopOffset(5.dp)
                    .zIndex(1f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Green (Coins) & Red (Beans) Cards in one row (5dp upar VIP banner ki taraf)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .negativeTopOffset(5.dp)
                    .zIndex(2f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CurrencyShowcaseCard(
                    iconUrl = COINS_ICON_URL,
                    amountText = "0",
                    gradientColors = listOf(
                        Color(0xFF33A929),
                        Color(0xFF1A821F),
                        Color(0xFF0E6416)
                    ),
                    glowColor = Color(0x557CFF5E),
                    borderColor = Color(0x887EE66F),
                    modifier = Modifier.weight(1f),
                    onClick = onCoinsClick
                )

                CurrencyShowcaseCard(
                    iconUrl = BEANS_ICON_URL,
                    amountText = "0",
                    gradientColors = listOf(
                        Color(0xFFC9444F),
                        Color(0xFFA92D38),
                        Color(0xFF881D26)
                    ),
                    glowColor = Color(0x44FF8892),
                    borderColor = Color(0x88F08A92),
                    modifier = Modifier.weight(1f),
                    onClick = onBeansClick
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Level / Store / Medal / Task Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(vertical = 14.dp, horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickActionIconItem(
                    label = "Level",
                    iconUrl = LEVEL_ICON_URL,
                    onClick = onLevelClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionIconItem(
                    label = "Store",
                    iconUrl = STORE_ICON_URL,
                    onClick = onStoreClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionIconItem(
                    label = "Medal",
                    iconUrl = MEDAL_ICON_URL,
                    onClick = onMedalClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionIconItem(
                    label = "Task",
                    iconUrl = TASK_ICON_URL,
                    showRedDot = true,
                    onClick = onTaskClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Host Center & Invite Friends Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(vertical = 4.dp)
            ) {
                MenuOptionRow(
                    title = "Host Center",
                    onClick = onHostCenterClick,
                    leadingIcon = { HostCenterIcon() }
                )
                MenuOptionRow(
                    title = "Invite Friends",
                    onClick = onInviteFriendsClick,
                    leadingIcon = { InviteFriendsIcon() }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Setting / Network Test / Help & Feedback / About Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(vertical = 4.dp)
            ) {
                MenuOptionRow(
                    title = "Setting",
                    onClick = onSettingClick,
                    leadingIcon = { SettingOutlineIcon() }
                )
                MenuOptionRow(
                    title = "Network Test",
                    onClick = onNetworkTestClick,
                    leadingIcon = { NetworkTestOutlineIcon() }
                )
                MenuOptionRow(
                    title = "Help & Feedback",
                    onClick = onHelpFeedbackClick,
                    leadingIcon = { HelpOutlineIcon() }
                )
                MenuOptionRow(
                    title = "About",
                    onClick = onAboutClick,
                    leadingIcon = { AboutOutlineIcon() }
                )
            }
        }
    }
}

private fun Modifier.negativeTopOffset(amount: Dp): Modifier = this.layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val offsetPx = amount.roundToPx()
    val newHeight = (placeable.height - offsetPx).coerceAtLeast(0)
    layout(placeable.width, newHeight) {
        placeable.placeRelative(0, -offsetPx)
    }
}

@Composable
private fun MeTopBlendedBackground(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bgRequest = remember {
        ImageRequest.Builder(context)
            .data(ME_TOP_BG_URL)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        AsyncImage(
            model = bgRequest,
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        )

        // Smooth blend mixing top image naturally into background color
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.32f to MePageBackground.copy(alpha = 0.14f),
                        0.62f to MePageBackground.copy(alpha = 0.58f),
                        0.85f to MePageBackground.copy(alpha = 0.90f),
                        1.0f to MePageBackground
                    )
                )
        )
    }
}

@Composable
private fun EditPencilIconButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val w = size.width
            val h = size.height
            val strokeColor = Color(0xFF1C1C1C)
            val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)

            // Curved outer loop like screenshot
            drawArc(
                color = strokeColor,
                startAngle = 15f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(w * 0.08f, h * 0.14f),
                size = Size(w * 0.78f, h * 0.78f),
                style = stroke
            )

            // Diagonal pencil body
            val pencilPath = Path().apply {
                moveTo(w * 0.44f, h * 0.62f)
                lineTo(w * 0.80f, h * 0.22f)
                quadraticTo(w * 0.88f, h * 0.14f, w * 0.93f, h * 0.22f)
                quadraticTo(w * 0.96f, h * 0.28f, w * 0.89f, h * 0.35f)
                lineTo(w * 0.56f, h * 0.70f)
                lineTo(w * 0.40f, h * 0.72f)
                close()
            }
            drawPath(path = pencilPath, color = strokeColor, style = stroke)
        }
    }
}

@Composable
private fun MeAvatarCircle(avatarUrl: String?) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .size(80.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .border(2.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUrl.isNullOrBlank()) {
            val request = remember(avatarUrl) {
                ImageRequest.Builder(context)
                    .data(avatarUrl)
                    .crossfade(true)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = "User Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFE7DFCF), Color(0xFFCBBBA0))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "User Avatar",
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }
        }
    }
}

@Composable
private fun GenderBadge(isMale: Boolean) {
    val bgColor = if (isMale) Color(0xFF42A5F5) else Color(0xFFEC407A)
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(11.dp)) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(width = w * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (isMale) {
                drawCircle(
                    color = Color.White,
                    radius = w * 0.28f,
                    center = Offset(w * 0.38f, h * 0.62f),
                    style = stroke
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.58f, h * 0.42f),
                    end = Offset(w * 0.86f, h * 0.14f),
                    strokeWidth = w * 0.14f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.64f, h * 0.14f),
                    end = Offset(w * 0.86f, h * 0.14f),
                    strokeWidth = w * 0.14f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.86f, h * 0.14f),
                    end = Offset(w * 0.86f, h * 0.36f),
                    strokeWidth = w * 0.14f,
                    cap = StrokeCap.Round
                )
            } else {
                drawCircle(
                    color = Color.White,
                    radius = w * 0.27f,
                    center = Offset(w * 0.50f, h * 0.36f),
                    style = stroke
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.50f, h * 0.63f),
                    end = Offset(w * 0.50f, h * 0.92f),
                    strokeWidth = w * 0.14f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.34f, h * 0.78f),
                    end = Offset(w * 0.66f, h * 0.78f),
                    strokeWidth = w * 0.14f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun IndiaFlagBadge() {
    Canvas(
        modifier = Modifier
            .size(width = 22.dp, height = 15.dp)
            .clip(RoundedCornerShape(2.5.dp))
            .border(0.4.dp, Color(0x33000000), RoundedCornerShape(2.5.dp))
    ) {
        val w = size.width
        val h = size.height
        val bandH = h / 3f
        drawRect(color = Color(0xFFFF9933), topLeft = Offset(0f, 0f), size = Size(w, bandH))
        drawRect(color = Color.White, topLeft = Offset(0f, bandH), size = Size(w, bandH))
        drawRect(color = Color(0xFF138808), topLeft = Offset(0f, bandH * 2f), size = Size(w, bandH))
        drawCircle(
            color = Color(0xFF000080),
            radius = bandH * 0.36f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = 1.2f)
        )
    }
}

@Composable
private fun CopySmallIcon() {
    Canvas(modifier = Modifier.size(13.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF777777)
        val stroke = Stroke(width = 1.2.dp.toPx())
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.28f, h * 0.08f),
            size = Size(w * 0.62f, h * 0.68f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke
        )
        drawRoundRect(
            color = MePageBackground,
            topLeft = Offset(w * 0.08f, h * 0.28f),
            size = Size(w * 0.62f, h * 0.66f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.08f, h * 0.28f),
            size = Size(w * 0.62f, h * 0.66f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            style = stroke
        )
    }
}

@Composable
private fun StatCounterItem(
    count: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count.toString(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF181818)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF6E6E6E)
        )
    }
}

@Composable
private fun StatVerticalDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(22.dp)
            .background(Color(0xFFE0E0E0))
    )
}

@Composable
private fun VipImageBanner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val request = remember {
        ImageRequest.Builder(context)
            .data(VIP_BANNER_URL)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = modifier
            .wrapContentHeight()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = request,
            contentDescription = "VIP Banner",
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        )
    }
}

@Composable
private fun CurrencyShowcaseCard(
    iconUrl: String,
    amountText: String,
    gradientColors: List<Color>,
    glowColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)
    val iconRequest = remember(iconUrl) {
        ImageRequest.Builder(context)
            .data(iconUrl)
            .crossfade(false)
            .build()
    }

    Box(
        modifier = modifier
            .height(56.dp)
            .shadow(3.dp, shape)
            .clip(shape)
            .background(Brush.linearGradient(colors = gradientColors))
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
    ) {
        // Subtle glossy diagonal glow & geometric lattice watermark matching 2nd image
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft diagonal radial highlight
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = Offset(w * 0.62f, h * 0.35f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.62f, h * 0.35f)
            )

            // Subtle Islamic/floral diamond lattice pattern
            val patternColor = Color.White.copy(alpha = 0.08f)
            val patternStroke = Stroke(width = 1.dp.toPx())
            val cell = 20.dp.toPx()
            var x = -cell
            while (x < w + cell) {
                var y = -cell
                while (y < h + cell) {
                    val diamond = Path().apply {
                        moveTo(x, y - cell * 0.45f)
                        lineTo(x + cell * 0.45f, y)
                        lineTo(x, y + cell * 0.45f)
                        lineTo(x - cell * 0.45f, y)
                        close()
                    }
                    drawPath(path = diamond, color = patternColor, style = patternStroke)
                    drawCircle(
                        color = patternColor,
                        radius = cell * 0.22f,
                        center = Offset(x, y),
                        style = patternStroke
                    )
                    y += cell
                }
                x += cell
            }

            // Glossy top inner sheen
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.38f
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = iconRequest,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(30.dp)
                )

                Text(
                    text = amountText,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFDE34)
                )
            }

            // Clean white arrow matching 2nd image
            ChevronRightIcon(
                color = Color.White.copy(alpha = 0.92f),
                size = 14.dp,
                strokeWidth = 1.8.dp
            )
        }
    }
}

@Composable
private fun QuickActionIconItem(
    label: String,
    iconUrl: String,
    showRedDot: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val request = remember(iconUrl) {
        ImageRequest.Builder(context)
            .data(iconUrl)
            .crossfade(false)
            .build()
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(46.dp)) {
            AsyncImage(
                model = request,
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(42.dp)
                    .align(Alignment.Center)
            )
            if (showRedDot) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                        .border(1.dp, Color.White, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF222222)
        )
    }
}

@Composable
private fun MenuOptionRow(
    title: String,
    onClick: () -> Unit,
    leadingIcon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center
            ) {
                leadingIcon()
            }

            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1F1F1F)
            )
        }

        ChevronRightIcon(
            color = Color(0xFFB5B5B5),
            size = 13.dp,
            strokeWidth = 1.6.dp
        )
    }
}

@Composable
private fun ChevronRightIcon(
    color: Color,
    size: Dp,
    strokeWidth: Dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.30f, h * 0.16f)
            lineTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.30f, h * 0.84f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = strokeWidth.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun HostCenterIcon() {
    Canvas(modifier = Modifier.size(21.dp)) {
        val w = size.width
        val h = size.height
        val purple = Color(0xFFB07CE8)
        drawCircle(color = purple, radius = w * 0.21f, center = Offset(w * 0.42f, h * 0.30f))
        val body = Path().apply {
            moveTo(w * 0.10f, h * 0.84f)
            quadraticTo(w * 0.12f, h * 0.54f, w * 0.42f, h * 0.54f)
            quadraticTo(w * 0.68f, h * 0.54f, w * 0.72f, h * 0.84f)
            close()
        }
        drawPath(path = body, color = purple)
        // Small star badge on right
        drawCircle(color = Color(0xFF9C5DE0), radius = w * 0.16f, center = Offset(w * 0.78f, h * 0.72f))
    }
}

@Composable
private fun InviteFriendsIcon() {
    Canvas(modifier = Modifier.size(21.dp)) {
        val w = size.width
        val h = size.height
        val blue = Color(0xFF2E8BF2)
        drawCircle(color = blue, radius = w * 0.21f, center = Offset(w * 0.40f, h * 0.30f))
        val body = Path().apply {
            moveTo(w * 0.08f, h * 0.84f)
            quadraticTo(w * 0.10f, h * 0.54f, w * 0.40f, h * 0.54f)
            quadraticTo(w * 0.64f, h * 0.54f, w * 0.68f, h * 0.84f)
            close()
        }
        drawPath(path = body, color = blue)
        // Share arrow on bottom-right
        val arrow = Path().apply {
            moveTo(w * 0.68f, h * 0.72f)
            lineTo(w * 0.92f, h * 0.72f)
            moveTo(w * 0.81f, h * 0.60f)
            lineTo(w * 0.93f, h * 0.72f)
            lineTo(w * 0.81f, h * 0.84f)
        }
        drawPath(
            path = arrow,
            color = blue,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun SettingOutlineIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF2B2B2B)
        val stroke = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round)
        val hex = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.86f, h * 0.29f)
            lineTo(w * 0.86f, h * 0.71f)
            lineTo(w * 0.50f, h * 0.92f)
            lineTo(w * 0.14f, h * 0.71f)
            lineTo(w * 0.14f, h * 0.29f)
            close()
        }
        drawPath(path = hex, color = color, style = stroke)
        drawCircle(color = color, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
    }
}

@Composable
private fun NetworkTestOutlineIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF2B2B2B)
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color = color, radius = w * 0.42f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
        drawArc(
            color = color,
            startAngle = 215f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(w * 0.24f, h * 0.30f),
            size = Size(w * 0.52f, h * 0.46f),
            style = stroke
        )
        drawArc(
            color = color,
            startAngle = 220f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(w * 0.34f, h * 0.44f),
            size = Size(w * 0.32f, h * 0.32f),
            style = stroke
        )
        drawCircle(color = color, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.66f))
    }
}

@Composable
private fun HelpOutlineIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF2B2B2B)
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val bubble = Path().apply {
            moveTo(w * 0.16f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.16f)
            quadraticTo(w * 0.92f, h * 0.16f, w * 0.92f, h * 0.24f)
            lineTo(w * 0.92f, h * 0.68f)
            quadraticTo(w * 0.92f, h * 0.76f, w * 0.84f, h * 0.76f)
            lineTo(w * 0.44f, h * 0.76f)
            lineTo(w * 0.24f, h * 0.90f)
            lineTo(w * 0.24f, h * 0.76f)
            lineTo(w * 0.16f, h * 0.76f)
            quadraticTo(w * 0.08f, h * 0.76f, w * 0.08f, h * 0.68f)
            lineTo(w * 0.08f, h * 0.24f)
            quadraticTo(w * 0.08f, h * 0.16f, w * 0.16f, h * 0.16f)
            close()
        }
        drawPath(path = bubble, color = color, style = stroke)
        // Question mark
        drawArc(
            color = color,
            startAngle = 195f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(w * 0.39f, h * 0.27f),
            size = Size(w * 0.22f, h * 0.20f),
            style = stroke
        )
        drawCircle(color = color, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.60f))
    }
}

@Composable
private fun AboutOutlineIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF2B2B2B)
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color = color, radius = w * 0.42f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
        drawLine(
            color = color,
            start = Offset(w * 0.50f, h * 0.28f),
            end = Offset(w * 0.50f, h * 0.54f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = color, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.68f))
    }
}
