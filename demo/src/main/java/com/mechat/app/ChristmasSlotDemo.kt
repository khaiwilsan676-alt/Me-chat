package com.mechat.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

private const val CHRISTMAS_SLOT_BASE_URL =
    "https://raw.githubusercontent.com/khaiwilsan676-alt/khai_dev2/main/public/"

private const val CHRISTMAS_SLOT_BG_URL =
    "${CHRISTMAS_SLOT_BASE_URL}file_00000000cc1892118b3316a49554e676.png"

private const val CHRISTMAS_SLOT_LOGO_URL =
    "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_220445.png"

private const val CHRISTMAS_SLOT_TOP_FRAME_URL =
    "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_211558.png"

private const val CHRISTMAS_SLOT_MAIN_FRAME_URL =
    "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_211538.png"

private const val CHRISTMAS_SLOT_MAX_BTN_URL =
    "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_212334.png"

private const val CHRISTMAS_SLOT_MIDDLE_WIN_URL =
    "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_212426.png"

private const val CHRISTMAS_SLOT_SPIN_BTN_URL =
    "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_212354.png"

private const val CHRISTMAS_SLOT_RULES_BANNER_URL =
    "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222711.png"

private data class ChristmasSlotSymbol(
    val id: String,
    val imageUrl: String,
    val x5: String,
    val x4: String,
    val x3: String
)

private data class ChristmasSpinHistoryItem(
    val id: Long,
    val timeText: String,
    val bet: Int,
    val win: Int
)

private val ChristmasSlotSymbols = listOf(
    ChristmasSlotSymbol("Car", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_221815.png", "2.5K", "1K", "500"),
    ChristmasSlotSymbol("Money", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_221924.png", "2K", "900", "400"),
    ChristmasSlotSymbol("Diamond", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_221943.png", "1.8K", "800", "300"),
    ChristmasSlotSymbol("Lip", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222018.png", "1.6K", "600", "200"),
    ChristmasSlotSymbol("Watch", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222106.png", "1.4K", "500", "150"),
    ChristmasSlotSymbol("BeerBottle", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222130.png", "1.2K", "400", "100"),
    ChristmasSlotSymbol("K", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222157.png", "800", "300", "80"),
    ChristmasSlotSymbol("Q", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222217.png", "600", "200", "60"),
    ChristmasSlotSymbol("J", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222246.png", "400", "100", "40")
)

private val ChristmasPaylines: List<Pair<Int, Set<Pair<Int, Int>>>> = listOf(
    1 to setOf(1 to 0, 1 to 1, 1 to 2, 1 to 3, 1 to 4),
    2 to setOf(0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4),
    3 to setOf(2 to 0, 2 to 1, 2 to 2, 2 to 3, 2 to 4),
    4 to setOf(0 to 0, 1 to 1, 2 to 2, 1 to 3, 0 to 4),
    5 to setOf(2 to 0, 1 to 1, 0 to 2, 1 to 3, 2 to 4),
    6 to setOf(1 to 0, 0 to 1, 0 to 2, 0 to 3, 1 to 4),
    7 to setOf(1 to 0, 2 to 1, 2 to 2, 2 to 3, 1 to 4),
    8 to setOf(0 to 0, 0 to 1, 1 to 2, 2 to 3, 2 to 4),
    9 to setOf(2 to 0, 2 to 1, 1 to 2, 0 to 3, 0 to 4)
)

private fun initialChristmasGrid(): List<List<ChristmasSlotSymbol>> {
    fun sym(id: String) = ChristmasSlotSymbols.first { it.id == id }
    return listOf(
        listOf(sym("BeerBottle"), sym("K"), sym("BeerBottle")),
        listOf(sym("Q"), sym("BeerBottle"), sym("K")),
        listOf(sym("Diamond"), sym("Money"), sym("Diamond")),
        listOf(sym("Q"), sym("Q"), sym("Q")),
        listOf(sym("Q"), sym("Q"), sym("BeerBottle"))
    )
}

private fun formatNowTime(): String {
    val c = Calendar.getInstance()
    return String.format(
        "%02d-%02d %02d:%02d",
        c.get(Calendar.MONTH) + 1,
        c.get(Calendar.DAY_OF_MONTH),
        c.get(Calendar.HOUR_OF_DAY),
        c.get(Calendar.MINUTE)
    )
}

@Composable
private fun CsGlassTopButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color(0xFFB8C4DC).copy(alpha = 0.16f),
                        Color(0xFF1F2640).copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.26f)
                    )
                )
            )
            .border(
                width = 1.25.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.92f),
                        Color.White.copy(alpha = 0.32f),
                        Color.White.copy(alpha = 0.58f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.52f
                ),
                topLeft = Offset(size.width * 0.10f, size.height * 0.04f),
                size = Size(size.width * 0.80f, size.height * 0.44f)
            )
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.24f)
                    ),
                    startY = size.height * 0.72f,
                    endY = size.height
                ),
                topLeft = Offset(size.width * 0.16f, size.height * 0.74f),
                size = Size(size.width * 0.68f, size.height * 0.24f)
            )
        }
        content()
    }
}

@Composable
private fun CsGreenStepButton(
    isPlus: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(7.dp)
    Box(
        modifier = modifier
            .width(34.dp)
            .height(26.dp)
            .shadow(elevation = 3.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF7CF554),
                        Color(0xFF33D42C),
                        Color(0xFF15A91D),
                        Color(0xFF0C7B19)
                    )
                )
            )
            .border(
                width = 1.6.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF8B0),
                        Color(0xFFF2D45A),
                        Color(0xFF9F7E1E)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.62f),
                        Color.White.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.50f
                ),
                topLeft = Offset(2.dp.toPx(), 1.5.dp.toPx()),
                size = Size(size.width - 4.dp.toPx(), size.height * 0.44f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )

            val cx = size.width / 2f
            val cy = size.height / 2f
            val arm = 6.2.dp.toPx()
            val barThick = 3.4.dp.toPx()
            val outlineThick = 5.0.dp.toPx()

            drawLine(
                color = Color(0xFFB8FFA6),
                start = Offset(cx - arm, cy),
                end = Offset(cx + arm, cy),
                strokeWidth = outlineThick,
                cap = StrokeCap.Butt
            )
            if (isPlus) {
                drawLine(
                    color = Color(0xFFB8FFA6),
                    start = Offset(cx, cy - arm),
                    end = Offset(cx, cy + arm),
                    strokeWidth = outlineThick,
                    cap = StrokeCap.Butt
                )
            }

            drawLine(
                color = Color(0xFF28462C),
                start = Offset(cx - arm + 0.8.dp.toPx(), cy),
                end = Offset(cx + arm - 0.8.dp.toPx(), cy),
                strokeWidth = barThick,
                cap = StrokeCap.Butt
            )
            if (isPlus) {
                drawLine(
                    color = Color(0xFF28462C),
                    start = Offset(cx, cy - arm + 0.8.dp.toPx()),
                    end = Offset(cx, cy + arm - 0.8.dp.toPx()),
                    strokeWidth = barThick,
                    cap = StrokeCap.Butt
                )
            }
        }
    }
}

@Composable
private fun CsSlotBetBar(
    bet: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    val boxShape = RoundedCornerShape(4.dp)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CsGreenStepButton(isPlus = false, onClick = onDecrease)

        Box(
            modifier = Modifier
                .width(102.dp)
                .height(25.dp)
                .clip(boxShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1F1C30),
                            Color(0xFF2B2740),
                            Color(0xFF221F34)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color(0xFF12101D),
                    shape = boxShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = bet.toString(),
                color = Color(0xFF47E84A),
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.75f),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 2f
                    )
                )
            )
        }

        CsGreenStepButton(isPlus = true, onClick = onIncrease)
    }
}

@Composable
private fun CsSlotReelGrid(
    columns: List<List<ChristmasSlotSymbol>>,
    modifier: Modifier = Modifier
) {
    val reelBgBrush = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF8C5318),
                0.14f to Color(0xFFD29834),
                0.34f to Color(0xFFF6DC8D),
                0.50f to Color(0xFFFFF8D6),
                0.68f to Color(0xFFF3CE74),
                0.86f to Color(0xFFC58223),
                1.00f to Color(0xFF7B4411)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clipToBounds()
            .background(Color(0xFF6B3A0E))
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            columns.forEachIndexed { colIndex, columnSymbols ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(reelBgBrush)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        columnSymbols.forEach { symbol ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = symbol.imageUrl,
                                    contentDescription = symbol.id,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                if (colIndex < columns.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.6.dp)
                            .background(Color(0xFF7B4614))
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Black.copy(alpha = 0.45f),
                            0.14f to Color.Transparent,
                            0.86f to Color.Transparent,
                            1.00f to Color.Black.copy(alpha = 0.45f)
                        )
                    )
                )
        )
    }
}

@Composable
private fun CsPurplePopupShell(
    bannerTitle: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val outerShape = RoundedCornerShape(18.dp)
    val innerShape = RoundedCornerShape(13.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(50f)
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            // Outer Purple-Gold Card (Exact 3rd image style, NO bottom tabs)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 18.dp)
                    .shadow(elevation = 10.dp, shape = outerShape, clip = false)
                    .clip(outerShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF5D26F5),
                                Color(0xFF4214C7),
                                Color(0xFF340CA8)
                            )
                        )
                    )
                    .border(
                        width = 2.5.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFEA8A),
                                Color(0xFFF3B83A),
                                Color(0xFFD6901C),
                                Color(0xFFFFDF76)
                            )
                        ),
                        shape = outerShape
                    )
                    .padding(start = 10.dp, end = 10.dp, top = 30.dp, bottom = 10.dp)
            ) {
                // Dark Royal Purple Inner Content Container
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(innerShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF3306B8),
                                    Color(0xFF2B04A6),
                                    Color(0xFF23028E)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = Color(0xFF7D54FF).copy(alpha = 0.45f),
                            shape = innerShape
                        )
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    content = content
                )
            }

            // Top-Right Crisp X Close Button
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 24.dp, end = 10.dp)
                    .size(26.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(18.dp)) {
                    val pad = 3.dp.toPx()
                    val end = size.width - pad
                    drawLine(
                        color = Color(0xFF1F1240),
                        start = Offset(pad, pad),
                        end = Offset(end, end),
                        strokeWidth = 6.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFF1F1240),
                        start = Offset(end, pad),
                        end = Offset(pad, end),
                        strokeWidth = 6.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFE5EAFF),
                        start = Offset(pad, pad),
                        end = Offset(end, end),
                        strokeWidth = 3.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFE5EAFF),
                        start = Offset(end, pad),
                        end = Offset(pad, end),
                        strokeWidth = 3.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Overhanging Ribbon Banner (Public/IMG_20261228_222711.png) + English Title
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(210.dp)
                    .height(44.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = CHRISTMAS_SLOT_RULES_BANNER_URL,
                    contentDescription = bannerTitle,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = bannerTitle,
                    color = Color(0xFFFFE57F),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.offset(y = (-2).dp),
                    style = TextStyle(
                        shadow = Shadow(
                            color = Color(0xFF5A0A26),
                            offset = Offset(0f, 2f),
                            blurRadius = 3f
                        )
                    )
                )
            }
        }
    }
}

@Composable
private fun CsPayoutCard(
    symbol: ChristmasSlotSymbol,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(10.dp)
    val iconShape = RoundedCornerShape(8.dp)
    Row(
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF9333FF),
                        Color(0xFF7922F2),
                        Color(0xFF6418DF)
                    )
                )
            )
            .border(1.2.dp, Color(0xFFBB7BFF), cardShape)
            .padding(horizontal = 7.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(iconShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF7B21D9),
                            Color(0xFF470B8A)
                        )
                    )
                )
                .border(1.5.dp, Color(0xFFFFD55A), iconShape)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = symbol.imageUrl,
                contentDescription = symbol.id,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            listOf("X5" to symbol.x5, "X4" to symbol.x4, "X3" to symbol.x3).forEach { (mult, payout) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = mult,
                        color = Color(0xFFFFD85A),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = payout,
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CsPaylineMiniCard(
    lineNumber: Int,
    activeCells: Set<Pair<Int, Int>>,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(7.dp)
    Row(
        modifier = modifier
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF832DF7),
                        Color(0xFF691CE0)
                    )
                )
            )
            .border(1.dp, Color(0xFFA96BFF), cardShape)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .width(15.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFBA68FF)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = lineNumber.toString(),
                color = Color(0xFF3E0B82),
                fontSize = 10.sp,
                fontWeight = FontWeight.Black
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    for (c in 0 until 5) {
                        val isActive = (r to c) in activeCells
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.15f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (isActive) {
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF8BFF7B), Color(0xFF20D838))
                                        )
                                    } else {
                                        Brush.verticalGradient(
                                            listOf(Color(0xFF3A128A), Color(0xFF2C0B6E))
                                        )
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CsPaylineExampleCard(
    highlightedCols: Set<Int>,
    isValid: Boolean,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(7.dp)
    Row(
        modifier = modifier
            .clip(cardShape)
            .background(Color(0xFF6719DE))
            .border(1.dp, Color(0xFF9F60FF), cardShape)
            .padding(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    for (c in 0 until 5) {
                        val lit = r == 1 && c in highlightedCols
                        val brush = when {
                            lit && isValid -> Brush.verticalGradient(listOf(Color(0xFF8BFF7B), Color(0xFF1ED636)))
                            lit && !isValid -> Brush.verticalGradient(listOf(Color(0xFFFF6E6E), Color(0xFFD92626)))
                            else -> Brush.verticalGradient(listOf(Color(0xFF3A128A), Color(0xFF2B0A6B)))
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.15f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(brush)
                        )
                    }
                }
            }
        }

        Text(
            text = if (isValid) "✓" else "✕",
            color = if (isValid) Color(0xFF45FF59) else Color(0xFFFF6448),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun CsRulesPopup(onDismiss: () -> Unit) {
    CsPurplePopupShell(
        bannerTitle = "Rules",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section 1: Game Rules (Screenshot 3 - Pure English)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Initial bet and bonus are special bets, which include active winning paylines.",
                    color = Color.White,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Minimum Bet : 10",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Maximum Bet : 10,000",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Malfunction voids all pays and plays.",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            HorizontalDivider(color = Color(0xFF8C62FF).copy(alpha = 0.45f), thickness = 1.dp)

            // Section 2: Payout Table (Screenshot 1 - Exact Cards & Values)
            val car = ChristmasSlotSymbols[0]
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CsPayoutCard(
                    symbol = car,
                    modifier = Modifier.fillMaxWidth(0.56f)
                )
            }

            val gridSymbols = ChristmasSlotSymbols.drop(1).chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                gridSymbols.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        CsPayoutCard(symbol = pair[0], modifier = Modifier.weight(1f))
                        if (pair.size > 1) {
                            CsPayoutCard(symbol = pair[1], modifier = Modifier.weight(1f))
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF8C62FF).copy(alpha = 0.45f), thickness = 1.dp)

            // Section 3: 9 Paylines + Rule Note + Valid/Invalid Examples (Screenshot 2 - Pure English)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ChristmasPaylines.chunked(3).forEach { rowLines ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowLines.forEach { (num, cells) ->
                            CsPaylineMiniCard(
                                lineNumber = num,
                                activeCells = cells,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Winning combinations must start from the leftmost reel and appear on consecutive reels, except for Bonus and Jackpot.",
                color = Color.White,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 2.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CsPaylineExampleCard(
                    highlightedCols = setOf(1, 2, 3),
                    isValid = false,
                    modifier = Modifier.weight(1f)
                )
                CsPaylineExampleCard(
                    highlightedCols = setOf(2, 3, 4),
                    isValid = false,
                    modifier = Modifier.weight(1f)
                )
                CsPaylineExampleCard(
                    highlightedCols = setOf(0, 1, 2),
                    isValid = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun CsHistoryPopup(
    history: List<ChristmasSpinHistoryItem>,
    onDismiss: () -> Unit
) {
    CsPurplePopupShell(
        bannerTitle = "History",
        onDismiss = onDismiss
    ) {
        // Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF5418D8))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Time",
                modifier = Modifier.weight(1.25f),
                color = Color(0xFFFFE57F),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Bet",
                modifier = Modifier.weight(0.9f),
                color = Color(0xFFFFE57F),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Win Amount",
                modifier = Modifier.weight(1f),
                color = Color(0xFFFFE57F),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End
            )
        }

        Spacer(Modifier.height(6.dp))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No spin history yet",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.timeText,
                            modifier = Modifier.weight(1.25f),
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = item.bet.toString(),
                            modifier = Modifier.weight(0.9f),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = item.win.toString(),
                            modifier = Modifier.weight(1f),
                            color = if (item.win > 0) Color(0xFF47E84A) else Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.End
                        )
                    }
                    HorizontalDivider(
                        color = Color(0xFF8C62FF).copy(alpha = 0.30f),
                        thickness = 0.7.dp
                    )
                }
            }
        }
    }
}

@Composable
fun ChristmasSlotDemo(
    onClose: () -> Unit,
    onMinimize: () -> Unit = {},
    onRulesClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()

    // Existing coins & game logic same rakha hai
    var balance by remember { mutableIntStateOf(10_000) }
    var bet by remember { mutableIntStateOf(100) }
    var reelGrid by remember { mutableStateOf(initialChristmasGrid()) }
    var result by remember { mutableStateOf("Tap SPIN to play") }
    var lastWin by remember { mutableIntStateOf(0) }
    var isSpinning by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var rulesOpen by remember { mutableStateOf(false) }
    var historyOpen by remember { mutableStateOf(false) }
    var spinHistory by remember { mutableStateOf<List<ChristmasSpinHistoryItem>>(emptyList()) }

    LaunchedEffect(Unit) {
        delay(1500L)
        isLoading = false
    }

    fun spinSlots() {
        if (isSpinning) return
        if (balance < bet) {
            result = "Not enough demo coins"
            return
        }
        val currentBet = bet
        isSpinning = true
        balance -= currentBet
        lastWin = 0

        scope.launch {
            val finalGrid = List(5) { List(3) { ChristmasSlotSymbols.random() } }
            val currentGrid = reelGrid.map { it.toMutableList() }.toMutableList()

            for (step in 0 until 14) {
                for (col in 0 until 5) {
                    val stopStep = 6 + col * 2
                    if (step < stopStep) {
                        currentGrid[col] = MutableList(3) { ChristmasSlotSymbols.random() }
                    } else if (step == stopStep) {
                        currentGrid[col] = finalGrid[col].toMutableList()
                    }
                }
                reelGrid = currentGrid.map { it.toList() }
                delay(55L)
            }
            reelGrid = finalGrid

            val middleRow = finalGrid.map { it[1].id }
            val matches = middleRow.groupingBy { it }.eachCount().values.maxOrNull() ?: 0
            val multiplier = when {
                matches >= 4 -> 8
                matches == 3 -> 4
                matches == 2 -> 2
                else -> 0
            }
            val win = currentBet * multiplier
            lastWin = win
            balance += win
            result = when {
                multiplier >= 8 -> "🎉 JACKPOT! +$win"
                multiplier > 0 -> "✨ NICE WIN! +$win"
                else -> "Try again — good luck!"
            }
            spinHistory = (listOf(
                ChristmasSpinHistoryItem(
                    id = System.currentTimeMillis(),
                    timeText = formatNowTime(),
                    bet = currentBet,
                    win = win
                )
            ) + spinHistory).take(20)
            isSpinning = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.60f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = Color(0xFF14070B)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Same Background Theme Image (Loading + Game dono me)
                AsyncImage(
                    model = CHRISTMAS_SLOT_BG_URL,
                    contentDescription = "Christmas Slot background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Background ko dim rakhne ke liye overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.62f))
                )

                if (isLoading) {
                    // Loading Page: Center Logo + Christmas Slot name
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = CHRISTMAS_SLOT_LOGO_URL,
                            contentDescription = "Christmas Slot logo",
                            modifier = Modifier.size(120.dp),
                            contentScale = ContentScale.Fit
                        )
                        Text(
                            text = "Christmas Slot",
                            color = Color(0xFFFFE7A8),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    // Main Game Screen
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp, bottom = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Header: Same Wild Party Icons + Christmas Slot Heading
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 2.dp)
                        ) {
                            // Left Icons: Sound/Mute + Rules (?)
                            Row(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CsGlassTopButton(onClick = { muted = !muted }) {
                                    Canvas(Modifier.size(15.dp)) {
                                        val p = Path().apply {
                                            moveTo(1.5.dp.toPx(), 5.dp.toPx())
                                            lineTo(5.dp.toPx(), 5.dp.toPx())
                                            lineTo(9.5.dp.toPx(), 1.8.dp.toPx())
                                            lineTo(9.5.dp.toPx(), 13.2.dp.toPx())
                                            lineTo(5.dp.toPx(), 10.dp.toPx())
                                            lineTo(1.5.dp.toPx(), 10.dp.toPx())
                                            close()
                                        }
                                        drawPath(p, Color.White.copy(alpha = if (muted) 0.55f else 1f), style = Fill)
                                        drawPath(
                                            p,
                                            Color.White.copy(alpha = if (muted) 0.55f else 1f),
                                            style = Stroke(1.2.dp.toPx(), join = StrokeJoin.Round)
                                        )
                                        if (muted) {
                                            drawLine(
                                                Color.White,
                                                Offset(2.dp.toPx(), 2.dp.toPx()),
                                                Offset(13.dp.toPx(), 13.dp.toPx()),
                                                2.2.dp.toPx(),
                                                cap = StrokeCap.Round
                                            )
                                        } else {
                                            drawArc(
                                                Color.White,
                                                -52f,
                                                104f,
                                                false,
                                                topLeft = Offset(7.2.dp.toPx(), 2.5.dp.toPx()),
                                                size = Size(7.2.dp.toPx(), 10.dp.toPx()),
                                                style = Stroke(1.9.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                        }
                                    }
                                }

                                CsGlassTopButton(
                                    onClick = {
                                        historyOpen = false
                                        rulesOpen = true
                                        onRulesClick()
                                    }
                                ) {
                                    Text(
                                        text = "?",
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        style = TextStyle(
                                            shadow = Shadow(Color.White.copy(alpha = 0.55f), Offset.Zero, 6f)
                                        )
                                    )
                                }
                            }

                            // Middle Heading: Christmas Slot
                            Text(
                                text = "Christmas Slot",
                                modifier = Modifier.align(Alignment.Center),
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.55f),
                                        offset = Offset(0f, 3f),
                                        blurRadius = 4f
                                    )
                                )
                            )

                            // Right Icons: History (3-line) + Minimize + Close
                            Row(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CsGlassTopButton(
                                    onClick = {
                                        rulesOpen = false
                                        historyOpen = true
                                        onHistoryClick()
                                    }
                                ) {
                                    Canvas(Modifier.size(14.dp)) {
                                        val hBar = 2.4.dp.toPx()
                                        val r = CornerRadius(hBar / 2f, hBar / 2f)
                                        drawRoundRect(Color.White, Offset(0.5.dp.toPx(), 2.dp.toPx()), Size(13.dp.toPx(), hBar), r)
                                        drawRoundRect(Color.White, Offset(0.5.dp.toPx(), 6.dp.toPx()), Size(13.dp.toPx(), hBar), r)
                                        drawRoundRect(Color.White, Offset(0.5.dp.toPx(), 10.dp.toPx()), Size(8.5.dp.toPx(), hBar), r)
                                        drawRoundRect(Color.White, Offset(10.5.dp.toPx(), 10.dp.toPx()), Size(3.dp.toPx(), hBar), r)
                                    }
                                }

                                CsGlassTopButton(onClick = onMinimize) {
                                    Canvas(Modifier.size(14.dp)) {
                                        val tri = Path().apply {
                                            moveTo(2.2.dp.toPx(), 4.2.dp.toPx())
                                            lineTo(11.8.dp.toPx(), 4.2.dp.toPx())
                                            lineTo(7.dp.toPx(), 10.8.dp.toPx())
                                            close()
                                        }
                                        drawPath(tri, Color.White.copy(alpha = 0.35f), style = Stroke(3.6.dp.toPx(), join = StrokeJoin.Round))
                                        drawPath(
                                            tri,
                                            Brush.verticalGradient(listOf(Color(0xFFDDE3EE), Color.White)),
                                            style = Fill
                                        )
                                        drawPath(
                                            tri,
                                            Brush.verticalGradient(listOf(Color(0xFFDDE3EE), Color.White)),
                                            style = Stroke(2.2.dp.toPx(), join = StrokeJoin.Round)
                                        )
                                    }
                                }

                                CsGlassTopButton(onClick = onClose) {
                                    Canvas(Modifier.size(14.dp)) {
                                        val a = 3.1.dp.toPx()
                                        val b = 10.9.dp.toPx()
                                        drawLine(Color.White.copy(alpha = 0.35f), Offset(a, a), Offset(b, b), 4.6.dp.toPx(), cap = StrokeCap.Round)
                                        drawLine(Color.White.copy(alpha = 0.35f), Offset(b, a), Offset(a, b), 4.6.dp.toPx(), cap = StrokeCap.Round)
                                        drawLine(Color.White, Offset(a, a), Offset(b, b), 3.0.dp.toPx(), cap = StrokeCap.Round)
                                        drawLine(Color.White, Offset(b, a), Offset(a, b), 3.0.dp.toPx(), cap = StrokeCap.Round)
                                    }
                                }
                            }
                        }

                        // Slot Top Frame + Slot Main Frame (Bilkul Join + Middle 5x3 Slot + -, 100, +)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            AsyncImage(
                                model = CHRISTMAS_SLOT_TOP_FRAME_URL,
                                contentDescription = "Slot Top Frame",
                                contentScale = ContentScale.Fit,
                                alignment = Alignment.BottomCenter,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.24f)
                            )

                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.76f)
                                    .offset(y = (-1).dp),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                val frameW = maxWidth
                                val frameH = maxHeight

                                // 5x3 Golden Cylinder Reels
                                CsSlotReelGrid(
                                    columns = reelGrid,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(
                                            top = frameH * 0.04f,
                                            start = frameW * 0.085f,
                                            end = frameW * 0.085f
                                        )
                                        .fillMaxWidth()
                                        .height(frameH * 0.65f)
                                )

                                // Main Frame image
                                AsyncImage(
                                    model = CHRISTMAS_SLOT_MAIN_FRAME_URL,
                                    contentDescription = "Slot Main Frame",
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // [ - ] [ 100 ] [ + ] Bet Bar
                                CsSlotBetBar(
                                    bet = bet,
                                    onDecrease = {
                                        if (!isSpinning) bet = (bet - 100).coerceAtLeast(100)
                                    },
                                    onIncrease = {
                                        if (!isSpinning) bet = (bet + 100).coerceAtMost(1_000)
                                    },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = frameH * 0.075f)
                                )
                            }
                        }

                        // Bottom Controls: Max Button | Middle Win | Spin Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = CHRISTMAS_SLOT_MAX_BTN_URL,
                                contentDescription = "Max Bet Button",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (!isSpinning) bet = 1_000
                                    }
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(52.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = CHRISTMAS_SLOT_MIDDLE_WIN_URL,
                                    contentDescription = "Middle Win",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            AsyncImage(
                                model = CHRISTMAS_SLOT_SPIN_BTN_URL,
                                contentDescription = "Spin Button",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .weight(1.1f)
                                    .height(58.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        spinSlots()
                                    }
                            )
                        }
                    }

                    // Rules Popup (? icon click par)
                    if (rulesOpen) {
                        CsRulesPopup(onDismiss = { rulesOpen = false })
                    }

                    // History Popup (3-line icon click par, exact 3rd image style)
                    if (historyOpen) {
                        CsHistoryPopup(
                            history = spinHistory,
                            onDismiss = { historyOpen = false }
                        )
                    }
                }
            }
        }
    }
}
