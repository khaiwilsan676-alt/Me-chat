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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest

private const val ME_BASE_URL = "https://raw.githubusercontent.com/khaiwilsan676-alt/Me-chat/main/"

private const val WALLET_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261223_205923.png"
private const val LEVEL_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261223_210200.png"
private const val MEDAL_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261223_210225.png"
private const val DRESS_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261223_210311.png"
private const val BAG_ICON_URL =
    "${ME_BASE_URL}public/IMG_20261223_210253.png"

private val MePageBackground = Color(0xFFF2F3F5)
private val MeTopYellowBlendBrush = Brush.horizontalGradient(
    colorStops = arrayOf(
        0.0f to Color(0xFFC5F7DB),
        0.48f to Color(0xFFF3F8F6),
        1.0f to Color(0xFFE7CCFF)
    )
)
private val MeTopYellowBlendBrushFade = Brush.verticalGradient(
    colorStops = arrayOf(
        0.0f to Color.Transparent,
        0.45f to MePageBackground.copy(alpha = 0.28f),
        0.78f to MePageBackground.copy(alpha = 0.78f),
        1.0f to MePageBackground
    )
)

@Composable
fun MePage(
    userName: String = "Shubh",
    userId: String = "777777",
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
    onWalletClick: () -> Unit = onCoinsClick,
    onLevelClick: () -> Unit = {},
    onStoreClick: () -> Unit = {},
    onMedalClick: () -> Unit = {},
    onDressClick: () -> Unit = onStoreClick,
    onBagClick: () -> Unit = {},
    onTaskClick: () -> Unit = {},
    onHostCenterClick: () -> Unit = {},
    onInviteFriendsClick: () -> Unit = {},
    onSettingClick: () -> Unit = {},
    onHelpFeedbackClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    currentLanguage: String = "English",
    onLanguageClick: () -> Unit = {},
    onCustomerServiceClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MePageBackground)
    ) {
        // Top 30dp Yellow color mixing smoothly into page background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(MeTopYellowBlendBrush)
                .background(MeTopYellowBlendBrushFade)
                .statusBarsPadding()
                .height(60.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
                .padding(bottom = 18.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Left-aligned User Avatar + Name / Gender / Flag + ID
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MeAvatarCircle(avatarUrl = avatarUrl)

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    verticalArrangement = Arrangement.Center
                ) {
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
                            .padding(vertical = 2.dp)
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
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Fans / Following / Visitors Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatCounterItem(count = followersCount, label = "Fans", modifier = Modifier.weight(1f))
                StatVerticalDivider()
                StatCounterItem(count = followingCount, label = "Following", modifier = Modifier.weight(1f))
                StatVerticalDivider()
                StatCounterItem(count = visitorsCount, label = "Visitors", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Wallet / Level / Medal / Dress / Bag Menu Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(vertical = 4.dp)
            ) {
                MenuOptionRow(
                    title = "Wallet",
                    onClick = onWalletClick,
                    leadingIcon = {
                        MenuImageIcon(
                            iconUrl = WALLET_ICON_URL,
                            contentDescription = "Wallet"
                        )
                    }
                )
                MenuOptionRow(
                    title = "Level",
                    onClick = onLevelClick,
                    leadingIcon = {
                        MenuImageIcon(
                            iconUrl = LEVEL_ICON_URL,
                            contentDescription = "Level"
                        )
                    }
                )
                MenuOptionRow(
                    title = "Medal",
                    onClick = onMedalClick,
                    leadingIcon = {
                        MenuImageIcon(
                            iconUrl = MEDAL_ICON_URL,
                            contentDescription = "Medal"
                        )
                    }
                )
                MenuOptionRow(
                    title = "Dress",
                    onClick = onDressClick,
                    leadingIcon = {
                        MenuImageIcon(
                            iconUrl = DRESS_ICON_URL,
                            contentDescription = "Dress"
                        )
                    }
                )
                MenuOptionRow(
                    title = "Bag",
                    onClick = onBagClick,
                    leadingIcon = {
                        MenuImageIcon(
                            iconUrl = BAG_ICON_URL,
                            contentDescription = "Bag"
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Language / Customer service / Help & Feedback / Settings Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(vertical = 4.dp)
            ) {
                MenuOptionRow(
                    title = "Language",
                    trailingText = currentLanguage,
                    onClick = onLanguageClick,
                    leadingIcon = { LanguageOutlineIcon() }
                )
                MenuOptionRow(
                    title = "Customer service",
                    onClick = onCustomerServiceClick,
                    leadingIcon = { CustomerServiceOutlineIcon() }
                )
                MenuOptionRow(
                    title = "Help & Feedback",
                    onClick = onHelpFeedbackClick,
                    leadingIcon = { HelpFeedbackOutlineIcon() }
                )
                MenuOptionRow(
                    title = "Settings",
                    onClick = onSettingClick,
                    leadingIcon = { SettingsOutlineIcon() }
                )
            }
        }
    }
}

@Composable
private fun MenuImageIcon(
    iconUrl: String,
    contentDescription: String
) {
    val context = LocalContext.current
    val request = remember(iconUrl) {
        ImageRequest.Builder(context)
            .data(iconUrl)
            .crossfade(false)
            .build()
    }

    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(24.dp)
    )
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
private fun MenuOptionRow(
    title: String,
    onClick: () -> Unit,
    trailingText: String? = null,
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

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF9E9E9E)
                )
            }

            ChevronRightIcon(
                color = Color(0xFFB5B5B5),
                size = 13.dp,
                strokeWidth = 1.6.dp
            )
        }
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
private fun LanguageOutlineIcon() {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF222222)
        val stroke = Stroke(
            width = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val radius = w * 0.41f
        val center = Offset(w * 0.50f, h * 0.50f)

        val circlePath = Path().apply {
            addOval(
                Rect(
                    left = center.x - radius,
                    top = center.y - radius,
                    right = center.x + radius,
                    bottom = center.y + radius
                )
            )
        }

        clipPath(circlePath) {
            // Top-left continent outline
            val topContinent = Path().apply {
                moveTo(w * 0.56f, h * 0.08f)
                cubicTo(
                    w * 0.48f, h * 0.22f,
                    w * 0.42f, h * 0.28f,
                    w * 0.36f, h * 0.36f
                )
                cubicTo(
                    w * 0.30f, h * 0.44f,
                    w * 0.20f, h * 0.44f,
                    w * 0.08f, h * 0.42f
                )
            }
            drawPath(path = topContinent, color = color, style = stroke)

            // Bottom-left small continent outline
            val bottomLeftContinent = Path().apply {
                moveTo(w * 0.14f, h * 0.66f)
                cubicTo(
                    w * 0.28f, h * 0.64f,
                    w * 0.38f, h * 0.72f,
                    w * 0.36f, h * 0.92f
                )
            }
            drawPath(path = bottomLeftContinent, color = color, style = stroke)

            // Right continent outline
            val rightContinent = Path().apply {
                moveTo(w * 0.92f, h * 0.56f)
                cubicTo(
                    w * 0.72f, h * 0.52f,
                    w * 0.58f, h * 0.60f,
                    w * 0.60f, h * 0.74f
                )
                cubicTo(
                    w * 0.61f, h * 0.82f,
                    w * 0.66f, h * 0.87f,
                    w * 0.72f, h * 0.92f
                )
            }
            drawPath(path = rightContinent, color = color, style = stroke)
        }

        drawCircle(
            color = color,
            radius = radius,
            center = center,
            style = stroke
        )
    }
}

@Composable
private fun CustomerServiceOutlineIcon() {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF222222)
        val stroke = Stroke(
            width = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Main headset arch continuing smoothly into bottom mic curve
        drawArc(
            color = color,
            startAngle = 165f,
            sweepAngle = 285f,
            useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.16f),
            size = Size(w * 0.68f, h * 0.68f),
            style = stroke
        )

        // Left earcup
        val leftEar = Path().apply {
            moveTo(w * 0.16f, h * 0.44f)
            cubicTo(
                w * 0.06f, h * 0.45f,
                w * 0.06f, h * 0.61f,
                w * 0.17f, h * 0.62f
            )
        }
        drawPath(path = leftEar, color = color, style = stroke)

        // Right earcup
        val rightEar = Path().apply {
            moveTo(w * 0.84f, h * 0.44f)
            cubicTo(
                w * 0.94f, h * 0.45f,
                w * 0.94f, h * 0.61f,
                w * 0.83f, h * 0.62f
            )
        }
        drawPath(path = rightEar, color = color, style = stroke)

        // Cute smile in center
        drawArc(
            color = color,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.39f, h * 0.46f),
            size = Size(w * 0.22f, h * 0.18f),
            style = stroke
        )
    }
}

@Composable
private fun HelpFeedbackOutlineIcon() {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF222222)
        val stroke = Stroke(
            width = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Lightbulb outer silhouette
        val bulbPath = Path().apply {
            arcTo(
                rect = Rect(w * 0.14f, h * 0.08f, w * 0.86f, h * 0.78f),
                startAngleDegrees = 125f,
                sweepAngleDegrees = 290f,
                forceMoveTo = false
            )
            quadraticTo(w * 0.66f, h * 0.78f, w * 0.65f, h * 0.84f)
            quadraticTo(w * 0.65f, h * 0.90f, w * 0.58f, h * 0.90f)
            lineTo(w * 0.42f, h * 0.90f)
            quadraticTo(w * 0.35f, h * 0.90f, w * 0.35f, h * 0.84f)
            quadraticTo(w * 0.34f, h * 0.78f, w * 0.295f, h * 0.715f)
            close()
        }
        drawPath(path = bulbPath, color = color, style = stroke)

        // Question mark inside bulb
        drawArc(
            color = color,
            startAngle = 190f,
            sweepAngle = 260f,
            useCenter = false,
            topLeft = Offset(w * 0.39f, h * 0.24f),
            size = Size(w * 0.22f, h * 0.20f),
            style = stroke
        )
        drawLine(
            color = color,
            start = Offset(w * 0.50f, h * 0.44f),
            end = Offset(w * 0.50f, h * 0.53f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = color,
            radius = w * 0.044f,
            center = Offset(w * 0.50f, h * 0.64f)
        )
    }
}

@Composable
private fun SettingsOutlineIcon() {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF222222)
        val hexStroke = Stroke(
            width = 1.65.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = PathEffect.cornerPathEffect(2.4.dp.toPx())
        )
        val circleStroke = Stroke(width = 1.65.dp.toPx())

        // Horizontal hexagon (flat top & bottom, pointed left & right)
        val hex = Path().apply {
            moveTo(w * 0.29f, h * 0.14f)
            lineTo(w * 0.71f, h * 0.14f)
            lineTo(w * 0.92f, h * 0.50f)
            lineTo(w * 0.71f, h * 0.86f)
            lineTo(w * 0.29f, h * 0.86f)
            lineTo(w * 0.08f, h * 0.50f)
            close()
        }
        drawPath(path = hex, color = color, style = hexStroke)
        drawCircle(
            color = color,
            radius = w * 0.145f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = circleStroke
        )
    }
}
