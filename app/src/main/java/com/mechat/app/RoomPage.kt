package com.mechat.app

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val RoomYellow = Color(0xFFFFD54F)
private val RoomYellowLight = Color(0xFFFFF59D)
private val RoomYellowBright = Color(0xFFFFE57F)
private val RoomYellowDeep = Color(0xFFFFB300)

@Composable
fun RoomPage(
    roomTitle: String,
    roomId: String,
    onlineCount: Int,
    coverUrl: String?,
    coverColors: List<Color>,
    onBack: () -> Unit
) {
    val safeCoverColors = when {
        coverColors.size >= 2 -> coverColors
        coverColors.size == 1 -> listOf(coverColors.first(), Color(0xFF1A1625))
        else -> listOf(Color(0xFF282333), Color(0xFF12101A))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(safeCoverColors))
    ) {
        if (!coverUrl.isNullOrBlank()) {
            AsyncImage(
                model = coverUrl,
                contentDescription = roomTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Light dark overlay taaki yellow UI aur text clean dikhe
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Black.copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.65f)
                        )
                    )
                )
        )

        // Top-left Cup Pill (non-clickable)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 90.dp, start = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .height(22.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                YellowTrophyIcon(modifier = Modifier.size(14.dp))
                Text(
                    text = "0",
                    color = RoomYellowLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        // Top-right Online Users Pill (non-clickable)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 90.dp, end = 0.dp)
                .height(27.dp)
                .widthIn(max = 66.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 100.dp,
                        bottomStart = 100.dp,
                        topEnd = 0.dp,
                        bottomEnd = 0.dp
                    )
                )
                .background(Color.Black.copy(alpha = 0.30f))
                .padding(start = 8.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(17.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(safeCoverColors)),
                contentAlignment = Alignment.Center
            ) {
                if (!coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = coverUrl,
                        contentDescription = "Room user",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = roomTitle.firstOrNull()?.uppercase() ?: "R",
                        color = RoomYellowLight,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            val trackWave = rememberInfiniteTransition(label = "online_user_track_wave")
            val waveOne by trackWave.animateFloat(
                initialValue = 0.25f,
                targetValue = 0.95f,
                animationSpec = infiniteRepeatable(tween(360), RepeatMode.Reverse),
                label = "wave_one"
            )
            val waveTwo by trackWave.animateFloat(
                initialValue = 0.90f,
                targetValue = 0.30f,
                animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
                label = "wave_two"
            )
            val waveThree by trackWave.animateFloat(
                initialValue = 0.40f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(tween(390), RepeatMode.Reverse),
                label = "wave_three"
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Canvas(modifier = Modifier.size(width = 8.dp, height = 10.dp)) {
                    val barX = listOf(1f, size.width / 2f, size.width - 1f)
                    val barHeights = listOf(waveOne, waveTwo, waveThree)
                    barX.forEachIndexed { index, x ->
                        val barHeight = size.height * barHeights[index]
                        drawLine(
                            color = RoomYellow,
                            start = Offset(x, size.height - barHeight),
                            end = Offset(x, size.height),
                            strokeWidth = 2.0f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                Text(
                    text = onlineCount.toString(),
                    color = RoomYellowLight,
                    fontSize = 8.sp,
                    lineHeight = 8.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        // Main Room Column
        Column(modifier = Modifier.fillMaxSize()) {
            // --- TOP SECTION ---
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top Room DP card + Top Right Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp, start = 0.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Room DP Pill (non-clickable)
                    Row(
                        modifier = Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(topEnd = 50.dp, bottomEnd = 50.dp))
                            .background(Color.Black.copy(alpha = 0.30f))
                            .padding(start = 4.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(safeCoverColors)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!coverUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = coverUrl,
                                    contentDescription = roomTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = roomTitle.firstOrNull()?.uppercase() ?: "R",
                                    color = RoomYellowLight,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(start = 8.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = roomTitle,
                                color = RoomYellowLight,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 110.dp)
                            )
                            Text(
                                text = "ID: $roomId",
                                color = RoomYellow.copy(alpha = 0.90f),
                                fontSize = 10.sp,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.offset(y = (-2).dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Top Right Circular Buttons (Yellow icons, clicking hata diya hai sirf Exit pe onBack rakha hai)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.30f)),
                            contentAlignment = Alignment.Center
                        ) {
                            YellowSettingsIcon(modifier = Modifier.size(18.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.30f)),
                            contentAlignment = Alignment.Center
                        ) {
                            YellowShareIcon(modifier = Modifier.size(17.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.30f))
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.Center
                        ) {
                            YellowPowerIcon(modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Fixed spacer for Cup & Online pills row (same as previous layout)
                Spacer(modifier = Modifier.height(0.2.dp))
                Row(
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .height(26.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {}

                // --- SEAT LAYOUT (Exact same spacing & 10-mic [2, 4, 4] structure) ---
                val micSize = 66.dp
                val rowSizes = listOf(2, 4, 4)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .padding(top = 25.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    var seatNumber = 1
                    rowSizes.forEach { rowSize ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (rowSize == 2) {
                                Spacer(modifier = Modifier.width(micSize))
                                repeat(2) {
                                    YellowGlassMicSeat(
                                        seatNumber = seatNumber++,
                                        seatSize = micSize
                                    )
                                }
                                Spacer(modifier = Modifier.width(micSize))
                            } else {
                                repeat(rowSize) {
                                    YellowGlassMicSeat(
                                        seatNumber = seatNumber++,
                                        seatSize = micSize
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- MIDDLE CHAT SECTION ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, top = 8.dp, end = 82.dp, bottom = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.30f))
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Welcome to $roomTitle",
                                color = RoomYellow,
                                fontSize = 13.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Chat and live voice features will appear here when connected.",
                                color = RoomYellowLight.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // --- BOTTOM FOOTER BAR (Same layout as previous, Yellow icons, no click behavior) ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .height(44.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left group: Chat button
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        YellowFooterCircleButton {
                            YellowChatIcon(modifier = Modifier.size(22.dp))
                        }
                    }

                    // Center: Prominent Gift button (no image URL, pure yellow vector)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        RoomYellow.copy(alpha = 0.35f),
                                        Color.Black.copy(alpha = 0.35f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        YellowGiftIcon(modifier = Modifier.size(26.dp))
                    }

                    // Right group: Mail & Apps buttons
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End)
                    ) {
                        YellowFooterCircleButton {
                            YellowMailIcon(modifier = Modifier.size(22.dp))
                        }
                        YellowFooterCircleButton {
                            YellowAppsGridIcon(modifier = Modifier.size(21.dp))
                        }
                    }
                }
            }
        }
    }
}

// Seat bilkul image jaisi: Glossy translucent bubble ring + center double-slit mic icon (Yellow me)
@Composable
private fun YellowGlassMicSeat(
    seatNumber: Int,
    seatSize: Dp
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(seatSize)
    ) {
        Box(
            modifier = Modifier.size(seatSize),
            contentAlignment = Alignment.Center
        ) {
            // Outer glass bubble ring + inner reflection arcs
            Canvas(modifier = Modifier.fillMaxSize()) {
                val minDim = size.minDimension
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerRadius = minDim * 0.45f

                // Subtle yellow glass bubble interior glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            RoomYellow.copy(alpha = 0.04f),
                            RoomYellow.copy(alpha = 0.08f),
                            RoomYellowBright.copy(alpha = 0.22f)
                        ),
                        center = center,
                        radius = outerRadius
                    ),
                    radius = outerRadius,
                    center = center
                )

                // Soft outer aura
                drawCircle(
                    color = RoomYellow.copy(alpha = 0.22f),
                    radius = outerRadius + minDim * 0.02f,
                    center = center,
                    style = Stroke(width = minDim * 0.045f)
                )

                // Main glass ring
                drawCircle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            RoomYellowLight.copy(alpha = 0.85f),
                            RoomYellow.copy(alpha = 0.45f),
                            RoomYellowDeep.copy(alpha = 0.65f),
                            RoomYellowLight.copy(alpha = 0.90f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    radius = outerRadius,
                    center = center,
                    style = Stroke(width = minDim * 0.028f)
                )

                // Inner faint glass rim (double-circle bubble depth effect like image)
                val innerRimRadius = outerRadius - minDim * 0.045f
                drawCircle(
                    color = RoomYellowLight.copy(alpha = 0.18f),
                    radius = innerRimRadius,
                    center = center,
                    style = Stroke(width = minDim * 0.014f)
                )

                // Top-right glossy highlight arc
                val outerArcRect = Size(outerRadius * 2f, outerRadius * 2f)
                val outerArcTopLeft = Offset(center.x - outerRadius, center.y - outerRadius)
                drawArc(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            RoomYellowLight.copy(alpha = 0.95f),
                            RoomYellowBright.copy(alpha = 0.45f)
                        )
                    ),
                    startAngle = -82f,
                    sweepAngle = 78f,
                    useCenter = false,
                    topLeft = outerArcTopLeft,
                    size = outerArcRect,
                    style = Stroke(width = minDim * 0.036f, cap = StrokeCap.Round)
                )

                // Bottom-left glossy highlight arc
                drawArc(
                    brush = Brush.horizontalGradient(
                        listOf(
                            RoomYellowLight.copy(alpha = 0.85f),
                            RoomYellowBright.copy(alpha = 0.60f),
                            Color.Transparent
                        )
                    ),
                    startAngle = 112f,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = outerArcTopLeft,
                    size = outerArcRect,
                    style = Stroke(width = minDim * 0.032f, cap = StrokeCap.Round)
                )

                // Top-left subtle glass shimmer
                drawArc(
                    color = RoomYellowLight.copy(alpha = 0.35f),
                    startAngle = -165f,
                    sweepAngle = 45f,
                    useCenter = false,
                    topLeft = outerArcTopLeft,
                    size = outerArcRect,
                    style = Stroke(width = minDim * 0.018f, cap = StrokeCap.Round)
                )
            }

            // Center Microphone Icon (Exact silhouette from image, Yellow colored with cutout slits)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            ) {
                val s = size.minDimension
                val cx = size.width / 2f

                val capW = s * 0.22f
                val capH = s * 0.34f
                val capLeft = cx - capW / 2f
                val capTop = size.height * 0.26f

                // Solid Yellow Mic Capsule
                drawRoundRect(
                    color = RoomYellowBright,
                    topLeft = Offset(capLeft, capTop),
                    size = Size(capW, capH),
                    cornerRadius = CornerRadius(capW / 2f, capW / 2f)
                )

                // Two small horizontal slits inside the capsule head (exact like image)
                val slitStroke = s * 0.024f
                val slit1Y = capTop + capH * 0.34f
                val slit2Y = capTop + capH * 0.46f
                drawLine(
                    color = Color.Transparent,
                    start = Offset(cx - capW * 0.20f, slit1Y),
                    end = Offset(cx + capW * 0.20f, slit1Y),
                    strokeWidth = slitStroke,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Clear
                )
                drawLine(
                    color = Color.Transparent,
                    start = Offset(cx - capW * 0.14f, slit2Y),
                    end = Offset(cx + capW * 0.14f, slit2Y),
                    strokeWidth = slitStroke,
                    cap = StrokeCap.Round,
                    blendMode = BlendMode.Clear
                )

                // U-shaped Mic Cradle
                val cradleR = capW * 0.82f
                val cradleCenterY = capTop + capH - capW * 0.45f
                val cradleTopY = cradleCenterY - capH * 0.16f
                val cradleStroke = s * 0.044f

                val cradlePath = Path().apply {
                    moveTo(cx - cradleR, cradleTopY)
                    lineTo(cx - cradleR, cradleCenterY)
                    arcTo(
                        rect = Rect(
                            left = cx - cradleR,
                            top = cradleCenterY - cradleR,
                            right = cx + cradleR,
                            bottom = cradleCenterY + cradleR
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = -180f,
                        forceMoveTo = false
                    )
                    lineTo(cx + cradleR, cradleTopY)
                }
                drawPath(
                    path = cradlePath,
                    color = RoomYellowBright,
                    style = Stroke(width = cradleStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Short vertical stem below cradle (same as image)
                val stemStartY = cradleCenterY + cradleR
                val stemEndY = stemStartY + s * 0.085f
                drawLine(
                    color = RoomYellowBright,
                    start = Offset(cx, stemStartY),
                    end = Offset(cx, stemEndY),
                    strokeWidth = cradleStroke,
                    cap = StrokeCap.Round
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = seatNumber.toString(),
            color = RoomYellowLight.copy(alpha = 0.90f),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun YellowFooterCircleButton(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.30f)),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun YellowSettingsIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val outerR = size.minDimension * 0.44f
        val innerR = size.minDimension * 0.30f
        val strokeW = size.minDimension * 0.11f

        drawCircle(
            color = RoomYellow,
            radius = innerR,
            center = Offset(cx, cy),
            style = Stroke(width = strokeW)
        )
        for (i in 0 until 8) {
            val angle = (i * 45.0) * PI / 180.0
            val startX = cx + (innerR + strokeW * 0.35f) * cos(angle).toFloat()
            val startY = cy + (innerR + strokeW * 0.35f) * sin(angle).toFloat()
            val endX = cx + outerR * cos(angle).toFloat()
            val endY = cy + outerR * sin(angle).toFloat()
            drawLine(
                color = RoomYellow,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = strokeW * 1.1f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun YellowShareIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val p = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.82f)
            quadraticTo(size.width * 0.18f, size.height * 0.35f, size.width * 0.52f, size.height * 0.35f)
            lineTo(size.width * 0.52f, size.height * 0.14f)
            lineTo(size.width * 0.94f, size.height * 0.50f)
            lineTo(size.width * 0.52f, size.height * 0.86f)
            lineTo(size.width * 0.52f, size.height * 0.65f)
            quadraticTo(size.width * 0.30f, size.height * 0.65f, size.width * 0.18f, size.height * 0.82f)
        }
        drawPath(
            path = p,
            color = RoomYellow,
            style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun YellowPowerIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeW = size.minDimension * 0.12f
        val r = size.minDimension * 0.36f
        val cx = size.width / 2f
        val cy = size.height / 2f + size.minDimension * 0.04f

        drawArc(
            color = RoomYellow,
            startAngle = -52f,
            sweepAngle = 284f,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        drawLine(
            color = RoomYellow,
            start = Offset(cx, size.height * 0.12f),
            end = Offset(cx, cy - r * 0.15f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun YellowTrophyIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.11f

        val cupPath = Path().apply {
            moveTo(w * 0.24f, h * 0.16f)
            lineTo(w * 0.76f, h * 0.16f)
            lineTo(w * 0.70f, h * 0.48f)
            quadraticTo(w * 0.50f, h * 0.68f, w * 0.30f, h * 0.48f)
            close()
        }
        drawPath(cupPath, color = RoomYellow)
        drawLine(RoomYellow, Offset(w * 0.50f, h * 0.58f), Offset(w * 0.50f, h * 0.82f), strokeWidth = strokeW)
        drawLine(RoomYellow, Offset(w * 0.30f, h * 0.84f), Offset(w * 0.70f, h * 0.84f), strokeWidth = strokeW, cap = StrokeCap.Round)
        drawArc(
            color = RoomYellow,
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.10f, h * 0.20f),
            size = Size(w * 0.24f, h * 0.26f),
            style = Stroke(width = strokeW * 0.85f)
        )
        drawArc(
            color = RoomYellow,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.66f, h * 0.20f),
            size = Size(w * 0.24f, h * 0.26f),
            style = Stroke(width = strokeW * 0.85f)
        )
    }
}

@Composable
private fun YellowChatIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.09f

        val bubble = Path().apply {
            moveTo(w * 0.20f, h * 0.18f)
            lineTo(w * 0.80f, h * 0.18f)
            quadraticTo(w * 0.90f, h * 0.18f, w * 0.90f, h * 0.30f)
            lineTo(w * 0.90f, h * 0.64f)
            quadraticTo(w * 0.90f, h * 0.76f, w * 0.80f, h * 0.76f)
            lineTo(w * 0.42f, h * 0.76f)
            lineTo(w * 0.22f, h * 0.88f)
            lineTo(w * 0.26f, h * 0.76f)
            lineTo(w * 0.20f, h * 0.76f)
            quadraticTo(w * 0.10f, h * 0.76f, w * 0.10f, h * 0.64f)
            lineTo(w * 0.10f, h * 0.30f)
            quadraticTo(w * 0.10f, h * 0.18f, w * 0.20f, h * 0.18f)
            close()
        }
        drawPath(bubble, color = RoomYellow, style = Stroke(width = strokeW, join = StrokeJoin.Round))
        drawCircle(RoomYellow, radius = w * 0.055f, center = Offset(w * 0.35f, h * 0.47f))
        drawCircle(RoomYellow, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.47f))
        drawCircle(RoomYellow, radius = w * 0.055f, center = Offset(w * 0.65f, h * 0.47f))
    }
}

@Composable
private fun YellowGiftIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.085f

        // Gift lid
        drawRoundRect(
            color = RoomYellow,
            topLeft = Offset(w * 0.14f, h * 0.32f),
            size = Size(w * 0.72f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = strokeW)
        )
        // Gift body
        drawRoundRect(
            color = RoomYellow,
            topLeft = Offset(w * 0.20f, h * 0.48f),
            size = Size(w * 0.60f, h * 0.38f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = strokeW)
        )
        // Center ribbon line
        drawLine(
            color = RoomYellow,
            start = Offset(w * 0.50f, h * 0.32f),
            end = Offset(w * 0.50f, h * 0.86f),
            strokeWidth = strokeW
        )
        // Bow loops
        drawOval(
            color = RoomYellow,
            topLeft = Offset(w * 0.28f, h * 0.14f),
            size = Size(w * 0.22f, h * 0.18f),
            style = Stroke(width = strokeW * 0.9f)
        )
        drawOval(
            color = RoomYellow,
            topLeft = Offset(w * 0.50f, h * 0.14f),
            size = Size(w * 0.22f, h * 0.18f),
            style = Stroke(width = strokeW * 0.9f)
        )
    }
}

@Composable
private fun YellowMailIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.09f

        drawRoundRect(
            color = RoomYellow,
            topLeft = Offset(w * 0.12f, h * 0.22f),
            size = Size(w * 0.76f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = strokeW)
        )
        val flap = Path().apply {
            moveTo(w * 0.16f, h * 0.28f)
            lineTo(w * 0.50f, h * 0.54f)
            lineTo(w * 0.84f, h * 0.28f)
        }
        drawPath(flap, color = RoomYellow, style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun YellowAppsGridIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val boxSize = w * 0.32f
        val radius = CornerRadius(w * 0.08f, w * 0.08f)
        val positions = listOf(
            Offset(w * 0.14f, h * 0.14f),
            Offset(w * 0.54f, h * 0.14f),
            Offset(w * 0.14f, h * 0.54f),
            Offset(w * 0.54f, h * 0.54f)
        )
        positions.forEach { topLeft ->
            drawRoundRect(
                color = RoomYellow,
                topLeft = topLeft,
                size = Size(boxSize, boxSize),
                cornerRadius = radius
            )
        }
    }
}
