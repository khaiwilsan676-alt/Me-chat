package com.mechat.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

// =========================================================================
// ASSETS & CONSTANTS
// =========================================================================
private const val GITHUB_RAW_BASE =
    "https://raw.githubusercontent.com/khaiwilsan676-alt/khai_dev2/main/public/"

private const val ASSET_GAME_LOGO = "${GITHUB_RAW_BASE}IMG_20261228_143452.png"
private const val ASSET_GAME_BG = "${GITHUB_RAW_BASE}file_00000000ddd892a78bb665b57eba3cd9.png"
private const val ASSET_SLOT_FRAME = "${GITHUB_RAW_BASE}IMG_20261228_135905.png"
private const val ASSET_BELL = "${GITHUB_RAW_BASE}IMG_20261228_140834.png"
private const val ASSET_BAR = "${GITHUB_RAW_BASE}IMG_20261228_140851.png"
private const val ASSET_STAR = "${GITHUB_RAW_BASE}IMG_20261228_140910.png"
private const val ASSET_CHERRY = "${GITHUB_RAW_BASE}IMG_20261228_140930.png"
private const val ASSET_SEVEN = "${GITHUB_RAW_BASE}IMG_20261228_141712.png"
private const val ASSET_HISTORY = "${GITHUB_RAW_BASE}IMG_20261228_141409.png"
private const val ASSET_RANKING = "${GITHUB_RAW_BASE}IMG_20261228_141419.png"
private const val ASSET_SPIN_AGAIN = "${GITHUB_RAW_BASE}IMG_20261228_141245.png"
private const val ASSET_SPIN_BTN = "${GITHUB_RAW_BASE}IMG_20261228_140952.png"
private const val ASSET_CARD_BALANCE = "${GITHUB_RAW_BASE}IMG_20261228_141457.png"
private const val ASSET_CARD_BET = "${GITHUB_RAW_BASE}IMG_20261228_141522.png"
private const val ASSET_CARD_AUTO = "${GITHUB_RAW_BASE}IMG_20261228_141544.png"

// Protocol Theme Colors
private val IpBgTop = Color(0xFF030812)
private val IpBgMid = Color(0xFF07162B)
private val IpBgBottom = Color(0xFF02060E)
private val IpCyan = Color(0xFF00E5FF)

// Slot Cream Cell Colors
private val CreamCellBgTop = Color(0xFFFFF8E7)
private val CreamCellBgBottom = Color(0xFFF3DFBA)
private val CreamCellBorder = Color(0xFFD3A453)

// Rules Modal Exact Colors
private val RulesCardBgTop = Color(0xFF28070E)
private val RulesCardBgBottom = Color(0xFF130206)
private val RulesHeaderTop = Color(0xFF5D131D)
private val RulesHeaderBottom = Color(0xFF33080F)
private val RulesGoldLight = Color(0xFFFBE296)
private val RulesGoldMid = Color(0xFFC98B36)
private val RulesTextCream = Color(0xFFFBECC8)
private val RulesTextMuted = Color(0xFFC4A9B0)
private val RulesTabContainerBg = Color(0xFF140307)
private val RulesTabSelectedBg = Color(0xFF542C39)
private val RulesDividerColor = Color(0xFF3D1420)

// =========================================================================
// GAME MODELS
// =========================================================================
private enum class SlotSymbol(
    val displayName: String,
    val imageUrl: String,
    val multiplier: Double,
    val payoutLabel: String,
    val weight: Int
) {
    RED_7("Red 7", ASSET_SEVEN, 8.0, "8×", 10),
    STAR("Star", ASSET_STAR, 4.0, "4×", 16),
    BAR("BAR", ASSET_BAR, 2.0, "2×", 22),
    CHERRIES("Cherries", ASSET_CHERRY, 0.8, "0.8×", 26),
    BELL("Bell", ASSET_BELL, 0.4, "0.4×", 26)
}

private enum class PaylineType(
    val label: String,
    val cells: List<Pair<Int, Int>> // Pair(row, col)
) {
    TOP("TOP", listOf(0 to 0, 0 to 1, 0 to 2)),
    MIDDLE("MIDDLE", listOf(1 to 0, 1 to 1, 1 to 2)),
    BOTTOM("BOTTOM", listOf(2 to 0, 2 to 1, 2 to 2)),
    DIAG_DOWN("DIAG ↘", listOf(0 to 0, 1 to 1, 2 to 2)),
    DIAG_UP("DIAG ↗", listOf(2 to 0, 1 to 1, 0 to 2))
}

private data class WinningLineResult(
    val payline: PaylineType,
    val symbol: SlotSymbol,
    val payout: Int
)

private data class SpinHistoryRecord(
    val spinNo: Int,
    val bet: Int,
    val win: Int,
    val linesWon: Int
)

private enum class ActiveSheet {
    NONE,
    GAME_MENU_20VH,
    LOADING_60VH,
    GRAND_JACKPOT_60VH
}

private fun pickWeightedSymbol(): SlotSymbol {
    val entries = SlotSymbol.entries
    val totalWeight = entries.sumOf { it.weight }
    var roll = Random.nextInt(totalWeight)
    for (s in entries) {
        roll -= s.weight
        if (roll < 0) return s
    }
    return SlotSymbol.BELL
}

private fun generateSlotGrid(): List<List<SlotSymbol>> {
    // 3 rows x 3 cols
    return List(3) { List(3) { pickWeightedSymbol() } }
}

private fun evaluatePaylines(
    grid: List<List<SlotSymbol>>,
    betAmount: Int
): List<WinningLineResult> {
    val wins = mutableListOf<WinningLineResult>()
    for (line in PaylineType.entries) {
        val c0 = line.cells[0]
        val c1 = line.cells[1]
        val c2 = line.cells[2]
        val s0 = grid[c0.first][c0.second]
        val s1 = grid[c1.first][c1.second]
        val s2 = grid[c2.first][c2.second]
        if (s0 == s1 && s1 == s2) {
            val payout = (betAmount * s0.multiplier).roundToInt()
            wins.add(WinningLineResult(line, s0, payout))
        }
    }
    return wins
}

// =========================================================================
// MAIN SCREEN: DemoGamingAndEventsPage
// =========================================================================
@Composable
fun DemoGamingAndEventsPage(onBack: () -> Unit = {}) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp

    var activeSheet by remember { mutableStateOf(ActiveSheet.NONE) }
    var isSoundOn by remember { mutableStateOf(true) }

    // Coins & Game State (Preserved across sheet open/close)
    var balance by remember { mutableIntStateOf(10_000) }
    val betSteps = remember { listOf(50, 100, 250, 500, 1000, 2500) }
    var betIndex by remember { mutableIntStateOf(1) } // Default 100
    val currentBet = betSteps[betIndex]

    val spinHistory = remember { mutableStateListOf<SpinHistoryRecord>() }
    var spinCounter by remember { mutableIntStateOf(0) }

    // Auto-transition from 60VH Loading Screen to Grand Jackpot Game
    LaunchedEffect(activeSheet) {
        if (activeSheet == ActiveSheet.LOADING_60VH) {
            delay(1600L)
            if (activeSheet == ActiveSheet.LOADING_60VH) {
                activeSheet = ActiveSheet.GRAND_JACKPOT_60VH
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Default Full-Screen Internet Protocol Background Theme
        InternetProtocolBackground(modifier = Modifier.fillMaxSize())

        // 2. Bottom-Right White 4-Square Grid Icon (Opens 20VH Black Sheet)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 18.dp, bottom = 22.dp)
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                .clickable { activeSheet = ActiveSheet.GAME_MENU_20VH },
            contentAlignment = Alignment.Center
        ) {
            WhiteFourSquareGridIcon(modifier = Modifier.size(24.dp))
        }

        // Dim Scrim when any sheet is open (Clicking outside ONLY closes 20VH menu, NOT game)
        AnimatedVisibility(
            visible = activeSheet != ActiveSheet.NONE,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .pointerInput(activeSheet) {
                        // Consume vertical drags so dragging anywhere never pulls the game down
                        detectVerticalDragGestures { change, _ -> change.consume() }
                    }
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        if (activeSheet == ActiveSheet.GAME_MENU_20VH) {
                            activeSheet = ActiveSheet.NONE
                        }
                    }
            )
        }

        // 3. 20VH Black Bottom Sheet (Non-draggable, 4-column single row, Fit logo)
        AnimatedVisibility(
            visible = activeSheet == ActiveSheet.GAME_MENU_20VH,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(240)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200))
        ) {
            GameMenuBottomSheet20VH(
                sheetHeight = maxOf(screenHeight * 0.20f, 152.dp),
                onOpenGrandJackpot = { activeSheet = ActiveSheet.LOADING_60VH }
            )
        }

        // 4. 60VH Loading Bottom Sheet (Non-draggable, Dimmed BG, No loading bar, Fit logo)
        AnimatedVisibility(
            visible = activeSheet == ActiveSheet.LOADING_60VH,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(260)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200))
        ) {
            GrandJackpotLoadingSheet60VH(
                sheetHeight = screenHeight * 0.60f,
                isSoundOn = isSoundOn,
                onToggleSound = { isSoundOn = !isSoundOn },
                onClose = { activeSheet = ActiveSheet.NONE }
            )
        }

        // 5. 60VH Grand Jackpot Main Game Bottom Sheet (Non-draggable!)
        AnimatedVisibility(
            visible = activeSheet == ActiveSheet.GRAND_JACKPOT_60VH,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(260)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200))
        ) {
            GrandJackpotGameSheet60VH(
                sheetHeight = screenHeight * 0.60f,
                balance = balance,
                currentBet = currentBet,
                canDecreaseBet = betIndex > 0,
                canIncreaseBet = betIndex < betSteps.lastIndex,
                isSoundOn = isSoundOn,
                spinHistory = spinHistory,
                onToggleSound = { isSoundOn = !isSoundOn },
                onDecreaseBet = { if (betIndex > 0) betIndex-- },
                onIncreaseBet = { if (betIndex < betSteps.lastIndex) betIndex++ },
                onDeductBet = { amount ->
                    if (balance >= amount) {
                        balance -= amount
                        true
                    } else {
                        false
                    }
                },
                onAddWin = { bet, winAmount, linesWon ->
                    balance += winAmount
                    spinCounter++
                    spinHistory.add(0, SpinHistoryRecord(spinCounter, bet, winAmount, linesWon))
                    if (spinHistory.size > 40) spinHistory.removeAt(spinHistory.lastIndex)
                },
                onClose = { activeSheet = ActiveSheet.NONE }
            )
        }
    }
}

// =========================================================================
// DEFAULT FULL-SCREEN INTERNET PROTOCOL BACKGROUND
// =========================================================================
@Composable
private fun InternetProtocolBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(IpBgTop, IpBgMid, IpBgBottom)
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSpacing = 44.dp.toPx()

            // Vertical grid lines
            var x = 0f
            while (x <= size.width) {
                drawLine(
                    color = IpCyan.copy(alpha = 0.08f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                x += gridSpacing
            }

            // Horizontal grid lines
            var y = 0f
            while (y <= size.height) {
                drawLine(
                    color = IpCyan.copy(alpha = 0.08f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += gridSpacing
            }

            // Protocol network nodes & connecting vectors
            val nodes = listOf(
                Offset(size.width * 0.14f, size.height * 0.16f),
                Offset(size.width * 0.48f, size.height * 0.12f),
                Offset(size.width * 0.84f, size.height * 0.22f),
                Offset(size.width * 0.24f, size.height * 0.42f),
                Offset(size.width * 0.68f, size.height * 0.38f),
                Offset(size.width * 0.88f, size.height * 0.56f),
                Offset(size.width * 0.18f, size.height * 0.70f),
                Offset(size.width * 0.54f, size.height * 0.64f),
                Offset(size.width * 0.78f, size.height * 0.82f),
                Offset(size.width * 0.30f, size.height * 0.88f)
            )

            val connections = listOf(
                0 to 1, 1 to 2, 0 to 3, 1 to 4, 2 to 4,
                3 to 4, 4 to 5, 3 to 6, 3 to 7, 4 to 7,
                5 to 8, 6 to 7, 7 to 8, 6 to 9, 7 to 9, 8 to 9
            )

            connections.forEach { (a, b) ->
                drawLine(
                    color = IpCyan.copy(alpha = 0.18f),
                    start = nodes[a],
                    end = nodes[b],
                    strokeWidth = 1.2.dp.toPx()
                )
            }

            nodes.forEach { pt ->
                drawCircle(
                    color = IpCyan.copy(alpha = 0.20f),
                    radius = 8.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = IpCyan.copy(alpha = 0.85f),
                    radius = 3.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}

// =========================================================================
// PURE WHITE 4-SQUARE GRID ICON
// =========================================================================
@Composable
private fun WhiteFourSquareGridIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val gap = size.width * 0.16f
        val sq = (size.width - gap) / 2f
        val radius = CornerRadius(sq * 0.26f, sq * 0.26f)
        val positions = listOf(
            Offset(0f, 0f),
            Offset(sq + gap, 0f),
            Offset(0f, sq + gap),
            Offset(sq + gap, sq + gap)
        )
        positions.forEach { pos ->
            drawRoundRect(
                color = Color.White,
                topLeft = pos,
                size = Size(sq, sq),
                cornerRadius = radius
            )
        }
    }
}

// =========================================================================
// CUSTOM SPEAKER ICON (No material-icons-extended needed)
// =========================================================================
@Composable
private fun SpeakerVectorIcon(
    isSoundOn: Boolean,
    tint: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val speakerPath = Path().apply {
            moveTo(w * 0.14f, h * 0.36f)
            lineTo(w * 0.34f, h * 0.36f)
            lineTo(w * 0.56f, h * 0.16f)
            lineTo(w * 0.56f, h * 0.84f)
            lineTo(w * 0.34f, h * 0.64f)
            lineTo(w * 0.14f, h * 0.64f)
            close()
        }
        drawPath(path = speakerPath, color = tint)

        if (isSoundOn) {
            drawArc(
                color = tint,
                startAngle = -42f,
                sweepAngle = 84f,
                useCenter = false,
                topLeft = Offset(w * 0.50f, h * 0.28f),
                size = Size(w * 0.26f, h * 0.44f),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = tint,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(w * 0.58f, h * 0.16f),
                size = Size(w * 0.34f, h * 0.68f),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            )
        } else {
            drawLine(
                color = Color(0xFFFF6B6B),
                start = Offset(w * 0.66f, h * 0.32f),
                end = Offset(w * 0.90f, h * 0.68f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFF6B6B),
                start = Offset(w * 0.90f, h * 0.32f),
                end = Offset(w * 0.66f, h * 0.68f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

// =========================================================================
// 20VH BLACK BOTTOM SHEET (4-Column Single Row, FIT Logo - No Crop!)
// =========================================================================
@Composable
private fun GameMenuBottomSheet20VH(
    sheetHeight: Dp,
    onOpenGrandJackpot: () -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(sheetHeight)
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color(0xFF0A0A0C))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            )
            // Block drag-down completely
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ -> change.consume() }
            }
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Row 1, Column 1: Grand Jackpot (Full FIT logo, zero cutting/cropping)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenGrandJackpot)
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF17171D))
                        .border(1.dp, Color(0x44FFD54F), RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(ASSET_GAME_LOGO)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Grand Jackpot",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Grand Jackpot",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            // Columns 2, 3, 4 (Empty single-row grid slots)
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

// =========================================================================
// 60VH LOADING BOTTOM SHEET (Dimmed BG, No Loading Bar, FIT Logo, No Drag)
// =========================================================================
@Composable
private fun GrandJackpotLoadingSheet60VH(
    sheetHeight: Dp,
    isSoundOn: Boolean,
    onToggleSound: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(sheetHeight)
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(Color(0xFF0E0509))
            // Block drag-down completely
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ -> change.consume() }
            }
    ) {
        // Dimmed Background Image
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(ASSET_GAME_BG)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
        )

        // Top Bar: Left Speaker, Right Close
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleGlassIconButton(onClick = onToggleSound) {
                SpeakerVectorIcon(
                    isSoundOn = isSoundOn,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            CircleGlassIconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Centered FIT Logo (Zero crop/cut) + Name Below (No loading bar)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(ASSET_GAME_LOGO)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Grand Jackpot Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Grand Jackpot",
                color = RulesTextCream,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
        }
    }
}

// =========================================================================
// 60VH GRAND JACKPOT MAIN GAME SHEET
// =========================================================================
@Composable
private fun GrandJackpotGameSheet60VH(
    sheetHeight: Dp,
    balance: Int,
    currentBet: Int,
    canDecreaseBet: Boolean,
    canIncreaseBet: Boolean,
    isSoundOn: Boolean,
    spinHistory: List<SpinHistoryRecord>,
    onToggleSound: () -> Unit,
    onDecreaseBet: () -> Unit,
    onIncreaseBet: () -> Unit,
    onDeductBet: (Int) -> Boolean,
    onAddWin: (bet: Int, winAmount: Int, linesWon: Int) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Current visible 3x3 grid (rows x cols)
    var currentGrid by remember {
        mutableStateOf(
            listOf(
                listOf(SlotSymbol.RED_7, SlotSymbol.STAR, SlotSymbol.BAR),
                listOf(SlotSymbol.CHERRIES, SlotSymbol.BELL, SlotSymbol.CHERRIES),
                listOf(SlotSymbol.BAR, SlotSymbol.RED_7, SlotSymbol.STAR)
            )
        )
    }

    // Per-column reel strips & downward scroll progress Animatables
    val reelStrips = remember {
        mutableStateListOf(
            listOf(currentGrid[0][0], currentGrid[1][0], currentGrid[2][0]),
            listOf(currentGrid[0][1], currentGrid[1][1], currentGrid[2][1]),
            listOf(currentGrid[0][2], currentGrid[1][2], currentGrid[2][2])
        )
    }
    val colScrollProgress = remember {
        listOf(Animatable(0f), Animatable(0f), Animatable(0f))
    }

    var isSpinning by remember { mutableStateOf(false) }
    var isAutoSpin by remember { mutableStateOf(false) }
    var winningLines by remember { mutableStateOf<List<WinningLineResult>>(emptyList()) }
    var lastWinAmount by remember { mutableIntStateOf(0) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Popups inside the Game Sheet
    var showRulesModal by remember { mutableStateOf(false) }
    var showHistoryModal by remember { mutableStateOf(false) }
    var showRankingModal by remember { mutableStateOf(false) }

    // Trigger a single downward Jackpot Spin
    fun performSpin() {
        if (isSpinning) return
        if (!onDeductBet(currentBet)) {
            isAutoSpin = false
            statusMessage = "Insufficient coins!"
            return
        }

        statusMessage = null
        winningLines = emptyList()
        lastWinAmount = 0
        isSpinning = true

        val prevGrid = currentGrid
        val targetGrid = generateSlotGrid()

        // Build vertical strips for each column:
        // Top [0, 1, 2] = target column symbols
        // Middle = random spinning symbols
        // Bottom [N-3, N-2, N-1] = previous visible column symbols
        // Animating scrollIndex from (N - 3) DOWN to 0 moves all symbols DOWNWARD (+Y)!
        for (col in 0..2) {
            val spinCount = 12 + col * 5 // Staggered reel length
            val strip = buildList {
                add(targetGrid[0][col])
                add(targetGrid[1][col])
                add(targetGrid[2][col])
                repeat(spinCount) { add(pickWeightedSymbol()) }
                add(prevGrid[0][col])
                add(prevGrid[1][col])
                add(prevGrid[2][col])
            }
            reelStrips[col] = strip
        }

        scope.launch {
            val jobs = List(3) { col ->
                launch {
                    val startIdx = (reelStrips[col].size - 3).toFloat()
                    colScrollProgress[col].snapTo(startIdx)
                    // Smooth downward spin with staggered stop
                    val durationMs = 1050 + col * 360
                    colScrollProgress[col].animateTo(
                        targetValue = -0.14f, // slight downward overshoot for mechanical feel
                        animationSpec = tween(
                            durationMillis = durationMs,
                            easing = FastOutSlowInEasing
                        )
                    )
                    // Settle cleanly back to exact row alignment (0f)
                    colScrollProgress[col].animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = 120,
                            easing = FastOutLinearInEasing
                        )
                    )
                }
            }
            jobs.forEach { it.join() }

            currentGrid = targetGrid
            val wins = evaluatePaylines(targetGrid, currentBet)
            val totalWin = wins.sumOf { it.payout }
            winningLines = wins
            lastWinAmount = totalWin
            onAddWin(currentBet, totalWin, wins.size)
            isSpinning = false
        }
    }

    // Auto-Spin Loop
    LaunchedEffect(isAutoSpin, isSpinning) {
        if (isAutoSpin && !isSpinning) {
            delay(if (winningLines.isNotEmpty()) 1100L else 550L)
            if (isAutoSpin && !isSpinning) {
                performSpin()
            }
        }
    }

    // Pulsing glow animation for winning paylines
    val winPulseTransition = rememberInfiniteTransition(label = "winLinePulse")
    val winGlowAlpha by winPulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "winGlowAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(sheetHeight)
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(Color(0xFF100408))
            // Completely disable finger drag-down
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ -> change.consume() }
            }
    ) {
        // 1. Dimmed Main Game Background Theme
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(ASSET_GAME_BG)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Dim overlay on Main Game Theme
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.46f))
        )

        // 2. Main Vertical Game Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Controls Row: Left (Speaker + Small History/Ranking), Right (? Rules + Close)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CircleGlassIconButton(
                        size = 30.dp,
                        onClick = onToggleSound
                    ) {
                        SpeakerVectorIcon(
                            isSoundOn = isSoundOn,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    // Compact / Smaller History Image
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(ASSET_HISTORY)
                            .crossfade(true)
                            .build(),
                        contentDescription = "History",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { showHistoryModal = true }
                    )
                    // Compact / Smaller Ranking Image
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(ASSET_RANKING)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Ranking",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { showRankingModal = true }
                    )
                }

                // Live Win Badge in Top Center (if won)
                if (lastWinAmount > 0 && !isSpinning) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF6B1422), Color(0xFFB52538), Color(0xFF6B1422))
                                )
                            )
                            .border(1.dp, RulesGoldLight, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "WIN +$lastWinAmount",
                            color = RulesGoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else if (statusMessage != null) {
                    Text(
                        text = statusMessage!!,
                        color = Color(0xFFFF8A80),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // ? Rules Button
                    CircleGlassIconButton(
                        size = 30.dp,
                        onClick = { showRulesModal = true }
                    ) {
                        Text(
                            text = "?",
                            color = RulesGoldLight,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    // Close Button (Only way to close game)
                    CircleGlassIconButton(
                        size = 30.dp,
                        onClick = {
                            isAutoSpin = false
                            onClose()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 3. Jackpot Slot Machine Frame + Cream 3x3 Grid (Shifted slightly UPWARD)
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .weight(1f)
                    .offset(y = (-12).dp),
                contentAlignment = Alignment.Center
            ) {
                // Inner 3x3 Cream Squares + Downward Reels + Win Lines
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth(0.77f)
                        .fillMaxHeight(0.74f)
                        .offset(y = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF421C09))
                        .padding(4.dp)
                ) {
                    val gridWidth = maxWidth
                    val gridHeight = maxHeight
                    val cellHeight = gridHeight / 3f

                    val winningCellSet = remember(winningLines) {
                        winningLines.flatMap { it.payline.cells }.toSet()
                    }

                    // 3 Independent Columns for Downward Jackpot Reel Animation
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0..2) {
                            val strip = reelStrips[col]
                            val scrollIdx = colScrollProgress[col].value

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clipToBounds()
                            ) {
                                // Static Cream Slot Squares Behind Symbols
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (row in 0..2) {
                                        val isWinCell =
                                            !isSpinning && winningCellSet.contains(row to col)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = if (isWinCell) {
                                                            listOf(
                                                                Color(0xFFFFF3C4),
                                                                Color(0xFFFFDE82)
                                                            )
                                                        } else {
                                                            listOf(
                                                                CreamCellBgTop,
                                                                CreamCellBgBottom
                                                            )
                                                        }
                                                    )
                                                )
                                                .border(
                                                    width = if (isWinCell) 2.dp else 1.dp,
                                                    color = if (isWinCell) {
                                                        Color(0xFFFFB300)
                                                    } else {
                                                        CreamCellBorder
                                                    },
                                                    shape = RoundedCornerShape(7.dp)
                                                )
                                        )
                                    }
                                }

                                // Moving Reel Symbols (Moves DOWNWARD when scrollIdx decreases -> 0)
                                strip.forEachIndexed { idx, symbol ->
                                    val relativePos = idx - scrollIdx
                                    // Render only visible & adjacent buffer symbols for smooth FPS
                                    if (relativePos in -1.2f..3.6f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(cellHeight)
                                                .offset(y = cellHeight * relativePos)
                                                .padding(5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(context)
                                                    .data(symbol.imageUrl)
                                                    .build(),
                                                contentDescription = symbol.displayName,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Winning Paylines Overlay (Drawn EXACTLY per Rules paylines!)
                    if (!isSpinning && winningLines.isNotEmpty()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cellW = size.width / 3f
                            val cellH = size.height / 3f

                            fun cellCenter(row: Int, col: Int): Offset {
                                return Offset(
                                    x = (col + 0.5f) * cellW,
                                    y = (row + 0.5f) * cellH
                                )
                            }

                            winningLines.forEach { win ->
                                val startCell = win.payline.cells.first()
                                val endCell = win.payline.cells.last()
                                val startPt = cellCenter(startCell.first, startCell.second)
                                val endPt = cellCenter(endCell.first, endCell.second)

                                // Outer Golden Glow
                                drawLine(
                                    color = Color(0xFFFFD54F).copy(alpha = 0.45f * winGlowAlpha),
                                    start = startPt,
                                    end = endPt,
                                    strokeWidth = 11.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                // Mid Gold Beam
                                drawLine(
                                    color = Color(0xFFFFA000).copy(alpha = winGlowAlpha),
                                    start = startPt,
                                    end = endPt,
                                    strokeWidth = 5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                // Crisp Inner Cream-White Core
                                drawLine(
                                    color = Color(0xFFFFFBE6).copy(alpha = winGlowAlpha),
                                    start = startPt,
                                    end = endPt,
                                    strokeWidth = 2.2.dp.toPx(),
                                    cap = StrokeCap.Round
                                )

                                // Glowing Anchor Dots on each of the 3 winning symbols
                                win.payline.cells.forEach { (r, c) ->
                                    val pt = cellCenter(r, c)
                                    drawCircle(
                                        color = Color(0xFFFFD54F).copy(alpha = 0.5f * winGlowAlpha),
                                        radius = 6.dp.toPx(),
                                        center = pt
                                    )
                                    drawCircle(
                                        color = Color(0xFFFFFBE6),
                                        radius = 2.8.dp.toPx(),
                                        center = pt
                                    )
                                }
                            }
                        }
                    }
                }

                // Slot Machine Frame Overlay
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(ASSET_SLOT_FRAME)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Jackpot Frame",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 4. Spin Again Banner (Shifted 7.dp UPWARD!) + Spin Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Spin Again Image shifted 7dp upward
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(ASSET_SPIN_AGAIN)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Spin Again",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .height(26.dp)
                            .offset(y = (-7).dp)
                    )

                    // Main Spin Button
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(ASSET_SPIN_BTN)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Spin",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .height(54.dp)
                            .offset(y = (-4).dp)
                            .clickable(enabled = !isSpinning) { performSpin() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // 5. Bottom Control Card Bar: Balance | Bet (- / +) | Auto
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // BALANCE CARD
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(ASSET_CARD_BALANCE)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Balance Card",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "BALANCE",
                            color = Color(0xFFEBD2A0),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "%,d".format(balance),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }

                // BET CARD WITH - AND +
                Box(
                    modifier = Modifier
                        .weight(1.12f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(ASSET_CARD_BET)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Bet Card",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.35f))
                                .clickable(enabled = !isSpinning && canDecreaseBet) {
                                    onDecreaseBet()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "−",
                                color = if (canDecreaseBet) RulesGoldLight else Color.Gray,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "BET",
                                color = Color(0xFFEBD2A0),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$currentBet",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.35f))
                                .clickable(enabled = !isSpinning && canIncreaseBet) {
                                    onIncreaseBet()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+",
                                color = if (canIncreaseBet) RulesGoldLight else Color.Gray,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // AUTO CARD
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { isAutoSpin = !isAutoSpin },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(ASSET_CARD_AUTO)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Auto Card",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "AUTO",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isAutoSpin) "ON" else "OFF",
                            color = if (isAutoSpin) Color(0xFF9BFF9B) else Color(0xFFEBD2A0),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // =========================================================================
        // RULES MODAL OVERLAY (EXACT SCREENSHOT UI!)
        // =========================================================================
        if (showRulesModal) {
            GrandJackpotRulesModal(
                onDismiss = { showRulesModal = false }
            )
        }

        // =========================================================================
        // HISTORY MODAL OVERLAY
        // =========================================================================
        if (showHistoryModal) {
            SimpleGoldModal(
                title = "HISTORY",
                onDismiss = { showHistoryModal = false }
            ) {
                if (spinHistory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No spins yet. Tap SPIN to start!",
                            color = RulesTextMuted,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        itemsIndexed(spinHistory) { idx, rec ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${rec.spinNo} · Bet ${rec.bet}",
                                    color = RulesTextCream,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (rec.win > 0) "+${rec.win} (${rec.linesWon}L)" else "0",
                                    color = if (rec.win > 0) RulesGoldLight else RulesTextMuted,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (idx < spinHistory.lastIndex) {
                                HorizontalDivider(color = RulesDividerColor, thickness = 0.8.dp)
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // RANKING MODAL OVERLAY
        // =========================================================================
        if (showRankingModal) {
            val sampleRankers = remember {
                listOf(
                    "Simran" to 48_500,
                    "Aarav" to 32_100,
                    "Kabir" to 24_800,
                    "Zoya" to 18_400,
                    "Rohan" to 12_950
                )
            }
            SimpleGoldModal(
                title = "RANKING",
                onDismiss = { showRankingModal = false }
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 6.dp)
                ) {
                    itemsIndexed(sampleRankers) { idx, (name, coins) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 9.dp, horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}. $name",
                                color = RulesTextCream,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "%,d".format(coins),
                                color = RulesGoldLight,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (idx < sampleRankers.lastIndex) {
                            HorizontalDivider(color = RulesDividerColor, thickness = 0.8.dp)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// EXACT RULES MODAL UI (MATCHING ALL 3 SCREENSHOTS!)
// =========================================================================
@Composable
private fun GrandJackpotRulesModal(
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Payouts, 1 = Paylines
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ -> change.consume() }
            }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(RulesCardBgTop, RulesCardBgBottom)
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(RulesGoldLight, RulesGoldMid, RulesGoldLight)
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header Bar ("RULES" + Right Circular X)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(RulesHeaderTop, RulesHeaderBottom)
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = "RULES",
                        color = RulesTextCream,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2B070E))
                            .border(1.2.dp, RulesGoldMid, CircleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Rules",
                            tint = RulesTextCream,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Glowing Gold Header Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    RulesGoldLight,
                                    RulesGoldMid,
                                    RulesGoldLight,
                                    RulesGoldMid,
                                    RulesGoldLight
                                )
                            )
                        )
                )

                // Body Area
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Subtitle
                    Text(
                        text = "Five lines. One bet. Every spin.",
                        color = RulesTextMuted,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Segmented Tab Switcher: Payouts | Paylines
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(RulesTabContainerBg)
                            .border(1.dp, Color(0xFF4A202B), RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tabs = listOf("Payouts", "Paylines")
                        tabs.forEachIndexed { idx, title ->
                            val isSelected = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) RulesTabSelectedBg else Color.Transparent)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                0.8.dp,
                                                Color(0xFF7D4B5A),
                                                RoundedCornerShape(8.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { selectedTab = idx },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    color = if (isSelected) RulesTextCream else RulesTextMuted,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // TAB CONTENT
                    if (selectedTab == 0) {
                        // ================= PAYOUTS TAB =================
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "MATCH 3 ON ANY LINE",
                                color = RulesTextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = "PAYS",
                                color = RulesTextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.6.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            val payoutSymbols = listOf(
                                SlotSymbol.RED_7,
                                SlotSymbol.STAR,
                                SlotSymbol.BAR,
                                SlotSymbol.CHERRIES,
                                SlotSymbol.BELL
                            )
                            payoutSymbols.forEachIndexed { idx, sym ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // 3 Identical Symbols Row
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        repeat(3) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(context)
                                                    .data(sym.imageUrl)
                                                    .crossfade(true)
                                                    .build(),
                                                contentDescription = sym.displayName,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Text(
                                        text = sym.displayName,
                                        color = Color(0xFFEBD9DD),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Text(
                                        text = sym.payoutLabel,
                                        color = RulesTextCream,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                if (idx < payoutSymbols.lastIndex) {
                                    HorizontalDivider(
                                        color = RulesDividerColor,
                                        thickness = 0.9.dp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    } else {
                        // ================= PAYLINES TAB =================
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "ALL FIVE LINES ARE ALWAYS ACTIVE",
                                color = RulesTextCream,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // 5 Mini 3x3 Payline Diagrams
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                PaylineType.entries.forEach { payline ->
                                    MiniPaylineDiagram(
                                        payline = payline,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Numbered Rules List (Exact from screenshots)
                            val rulesList = listOf(
                                "1." to "Match three identical symbols on a line.",
                                "2." to "Your bet is charged once and covers all five lines.",
                                "3." to "Winning lines are added together. One symbol can be part of more than one winning line.",
                                "4." to "Vertical columns and mixed symbols do not pay."
                            )

                            rulesList.forEach { (num, body) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 9.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = num,
                                        color = RulesTextMuted,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.width(22.dp)
                                    )
                                    Text(
                                        text = body,
                                        color = Color(0xFFEAD7DC),
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // EXAMPLE · TOTAL BET 100 Box
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF24090F))
                                    .border(1.dp, Color(0xFF7B573A), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "EXAMPLE · TOTAL BET 100",
                                    color = Color(0xFFC8A682),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = "Bell 40 + Cherries 80 = WIN 120",
                                    color = RulesTextCream,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Only 100 coins are charged.",
                                    color = RulesTextMuted,
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Grand is triggered only by three Red 7s on an active payline.",
                                color = RulesTextMuted,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }

            // Bottom Center Golden Diamond Accent on Card Border
            Canvas(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(width = 36.dp, height = 10.dp)
                    .offset(y = 4.dp)
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val diamond = Path().apply {
                    moveTo(cx, cy - 4.dp.toPx())
                    lineTo(cx + 4.dp.toPx(), cy)
                    lineTo(cx, cy + 4.dp.toPx())
                    lineTo(cx - 4.dp.toPx(), cy)
                    close()
                }
                drawPath(diamond, color = RulesGoldLight)
            }
        }
    }
}

// =========================================================================
// MINI 3x3 PAYLINE DIAGRAM (EXACT SCREENSHOT STYLE)
// =========================================================================
@Composable
private fun MiniPaylineDiagram(
    payline: PaylineType,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(48.dp)) {
            val gap = 2.5.dp.toPx()
            val cellSize = (size.width - gap * 2f) / 3f
            val corner = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
            val activeCells = payline.cells.toSet()

            fun topLeft(row: Int, col: Int): Offset =
                Offset(col * (cellSize + gap), row * (cellSize + gap))

            fun center(row: Int, col: Int): Offset {
                val tl = topLeft(row, col)
                return Offset(tl.x + cellSize / 2f, tl.y + cellSize / 2f)
            }

            for (r in 0..2) {
                for (c in 0..2) {
                    val isActive = activeCells.contains(r to c)
                    val tl = topLeft(r, c)
                    drawRoundRect(
                        color = if (isActive) Color(0xFF7B5723) else Color(0xFF230A11),
                        topLeft = tl,
                        size = Size(cellSize, cellSize),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        color = if (isActive) Color(0xFFECC672) else Color(0xFF67473C),
                        topLeft = tl,
                        size = Size(cellSize, cellSize),
                        cornerRadius = corner,
                        style = Stroke(width = if (isActive) 1.2.dp.toPx() else 0.8.dp.toPx())
                    )
                }
            }

            val startPt = center(payline.cells.first().first, payline.cells.first().second)
            val endPt = center(payline.cells.last().first, payline.cells.last().second)

            drawLine(
                color = RulesTextCream,
                start = startPt,
                end = endPt,
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = payline.label,
            color = RulesTextCream,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

// =========================================================================
// REUSABLE SIMPLE GOLD MODAL (HISTORY & RANKING)
// =========================================================================
@Composable
private fun SimpleGoldModal(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ -> change.consume() }
            }
            .padding(horizontal = 18.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(RulesCardBgTop, RulesCardBgBottom)
                    )
                )
                .border(
                    width = 1.4.dp,
                    brush = Brush.verticalGradient(listOf(RulesGoldLight, RulesGoldMid)),
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(RulesHeaderTop, RulesHeaderBottom))
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = title,
                    color = RulesTextCream,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2B070E))
                        .border(1.dp, RulesGoldMid, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = RulesTextCream,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.2.dp)
                    .background(RulesGoldMid)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                content()
            }
        }
    }
}

// =========================================================================
// GLASS CIRCLE ICON BUTTON
// =========================================================================
@Composable
private fun CircleGlassIconButton(
    size: Dp = 34.dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
