package com.mechat.app

import android.graphics.BitmapFactory
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.floor
import kotlin.math.roundToLong
import kotlin.random.Random

private const val GITHUB_RAW_BASE =
    "https://raw.githubusercontent.com/khaiwilsan676-alt/khai_dev2/main/"

private const val GRAND_JACKPOT_LOGO_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_143452.png"
private const val GRAND_JACKPOT_BG_URL = "${GITHUB_RAW_BASE}public/file_00000000ddd892a78bb665b57eba3cd9.png"
private const val MACHINE_FRAME_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_135905.png"

private const val SYMBOL_BELL_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_140834.png"
private const val SYMBOL_BAR_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_140851.png"
private const val SYMBOL_STAR_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_140910.png"
private const val SYMBOL_CHERRY_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_140930.png"
private const val SYMBOL_SEVEN_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_141712.png"

private const val HISTORY_CARD_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_141409.png"
private const val RANKING_CARD_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_141419.png"
private const val SPIN_AGAIN_BANNER_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_141245.png"

private const val SPIN_BUTTON_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_140952.png"
private const val BALANCE_CARD_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_141457.png"
private const val BET_CARD_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_141522.png"
private const val AUTO_CARD_URL = "${GITHUB_RAW_BASE}public/IMG_20261228_141544.png"

private const val BALANCE_COIN_ICON_URL =
    "https://raw.githubusercontent.com/khaiwilsan676-alt/Khai-dev/main/public/file_00000000e56882119c217d508b6733dc.png"

private val ALL_GAME_ASSETS = listOf(
    GRAND_JACKPOT_LOGO_URL,
    GRAND_JACKPOT_BG_URL,
    MACHINE_FRAME_URL,
    SYMBOL_BELL_URL,
    SYMBOL_BAR_URL,
    SYMBOL_STAR_URL,
    SYMBOL_CHERRY_URL,
    SYMBOL_SEVEN_URL,
    HISTORY_CARD_URL,
    RANKING_CARD_URL,
    SPIN_AGAIN_BANNER_URL,
    SPIN_BUTTON_URL,
    BALANCE_CARD_URL,
    BET_CARD_URL,
    AUTO_CARD_URL,
    BALANCE_COIN_ICON_URL
)

private val IpBgTop = Color(0xFF030812)
private val IpBgMid = Color(0xFF07162B)
private val IpBgBottom = Color(0xFF02060E)
private val IpCyan = Color(0xFF00E5FF)

private val IconCreamWhite = Color(0xFFFFF6EA)
private val JackpotGold = Color(0xFFFFE5A0)
private val BetSteps = listOf(100L, 200L, 500L, 1_000L, 2_000L, 5_000L, 10_000L)

private enum class SlotSymbol(
    val label: String,
    val url: String,
    val multiplier: Double,
    val payLabel: String
) {
    BELL("Bell", SYMBOL_BELL_URL, 0.4, "0.4×"),
    CHERRY("Cherries", SYMBOL_CHERRY_URL, 0.8, "0.8×"),
    BAR("BAR", SYMBOL_BAR_URL, 2.0, "2×"),
    STAR("Star", SYMBOL_STAR_URL, 4.0, "4×"),
    SEVEN("Red 7", SYMBOL_SEVEN_URL, 8.0, "8×")
}

private enum class GamePopup {
    NONE,
    HISTORY,
    RANKING,
    RULES
}

private enum class RulesTab {
    PAYOUTS,
    PAYLINES
}

private data class SpinHistoryItem(
    val bet: Long,
    val win: Long,
    val middleRow: List<SlotSymbol>
)

private data class RankingItem(
    val rank: Int,
    val name: String,
    val prize: Long
)

private data class WinEvaluation(
    val totalWin: Long,
    val winningCells: Set<Pair<Int, Int>>,
    val winningLines: List<PaylineDiagramType>
)

private object RemoteBitmapCache {
    val map = ConcurrentHashMap<String, ImageBitmap>()

    suspend fun load(url: String): ImageBitmap? {
        map[url]?.let { return it }
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    doInput = true
                }
                try {
                    connection.inputStream.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                } finally {
                    connection.disconnect()
                }
            }.getOrNull()
        }
        if (loaded != null) {
            map[url] = loaded
        }
        return loaded
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoGamingAndEventsPage(onBack: () -> Unit = {}) {
    var showMenuSheet by remember { mutableStateOf(false) }
    var showGameSheet by remember { mutableStateOf(false) }
    var isGameLoading by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }

    val menuSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(showGameSheet) {
        if (showGameSheet) {
            isGameLoading = true
            val minLoadingTime = async { delay(2_000) }
            val preloadAll = async {
                coroutineScope {
                    ALL_GAME_ASSETS.map { url -> async { RemoteBitmapCache.load(url) } }.awaitAll()
                }
            }
            minLoadingTime.await()
            preloadAll.await()
            isGameLoading = false
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val menuSheetHeight = maxHeight * 0.20f
        val gameSheetHeight = maxHeight * 0.55f

        InternetProtocolBackground(modifier = Modifier.fillMaxSize())

        FourSquareGridIcon(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 18.dp, bottom = 18.dp),
            onClick = { showMenuSheet = true }
        )

        // 20VH Black Bottom Sheet (Games Launcher)
        if (showMenuSheet) {
            ModalBottomSheet(
                onDismissRequest = { showMenuSheet = false },
                sheetState = menuSheetState,
                containerColor = Color.Black,
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                dragHandle = null
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(menuSheetHeight)
                        .background(Color.Black)
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    showMenuSheet = false
                                    showGameSheet = true
                                }
                                .padding(vertical = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            RemoteImage(
                                url = GRAND_JACKPOT_LOGO_URL,
                                contentDescription = "Grand Jackpot",
                                modifier = Modifier.size(54.dp),
                                contentScale = ContentScale.Fit,
                                placeholderColor = Color.Transparent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Grand Jackpot",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 55VH Fixed Non-Draggable Game Overlay (cannot be dragged down by hand, allows frame overflow without crop)
        if (showGameSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(20f)
            ) {
                // Scrim behind the 55VH sheet (blocks accidental clicks/drags)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.38f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                )

                // 55VH Container anchored at bottom (NO clipping on parent so slot frame is never cropped)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(gameSheetHeight)
                ) {
                    // Clipped rounded background layer ONLY
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                            .background(Color(0xFF1A0508))
                    ) {
                        RemoteImage(
                            url = GRAND_JACKPOT_BG_URL,
                            contentDescription = "Grand Jackpot Theme",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Dimmed background theme overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f))
                        )
                    }

                    // Unclipped content layer (slot machine frame can extend past 55VH top without cropping)
                    if (isGameLoading) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            RemoteImage(
                                url = GRAND_JACKPOT_LOGO_URL,
                                contentDescription = "Grand Jackpot Logo",
                                modifier = Modifier.size(112.dp),
                                contentScale = ContentScale.Fit,
                                placeholderColor = Color.Transparent
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Grand Jackpot",
                                style = TextStyle(
                                    color = Color(0xFFFFE7A8),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.85f),
                                        offset = Offset(0f, 3f),
                                        blurRadius = 8f
                                    )
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        GrandJackpotMainGame(
                            isMuted = isMuted,
                            onToggleMute = { isMuted = !isMuted },
                            onClose = { showGameSheet = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GrandJackpotMainGame(
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var reels by remember {
        mutableStateOf(
            listOf(
                listOf(SlotSymbol.CHERRY, SlotSymbol.BAR, SlotSymbol.BELL),
                listOf(SlotSymbol.BELL, SlotSymbol.STAR, SlotSymbol.BAR),
                listOf(SlotSymbol.BELL, SlotSymbol.BELL, SlotSymbol.CHERRY)
            )
        )
    }

    var spinTriggerId by remember { mutableIntStateOf(0) }
    var columnStrips by remember { mutableStateOf<List<List<SlotSymbol>>>(emptyList()) }

    var jackpotAmount by remember { mutableLongStateOf(580_447L) }
    var balance by remember { mutableLongStateOf(303_000L) }
    var betIndex by remember { mutableIntStateOf(1) } // 200 default
    var isAutoOn by remember { mutableStateOf(false) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastWinAmount by remember { mutableLongStateOf(0L) }
    var winningCells by remember { mutableStateOf<Set<Pair<Int, Int>>>(emptySet()) }
    var winningLines by remember { mutableStateOf<List<PaylineDiagramType>>(emptyList()) }
    var activePopup by remember { mutableStateOf(GamePopup.NONE) }

    val historyList = remember { mutableStateListOf<SpinHistoryItem>() }
    val rankingList = remember {
        listOf(
            RankingItem(1, "Ali Simran", 580_447L),
            RankingItem(2, "Royal King", 412_900L),
            RankingItem(3, "Lucky Star", 295_600L),
            RankingItem(4, "Golden 777", 184_200L),
            RankingItem(5, "Jackpot Pro", 120_500L)
        )
    }

    val currentBet = BetSteps[betIndex]

    fun pickWeightedSymbol(): SlotSymbol {
        val roll = Random.nextInt(100)
        return when {
            roll < 32 -> SlotSymbol.BELL
            roll < 58 -> SlotSymbol.CHERRY
            roll < 78 -> SlotSymbol.BAR
            roll < 91 -> SlotSymbol.STAR
            else -> SlotSymbol.SEVEN
        }
    }

    fun evaluateWin(grid: List<List<SlotSymbol>>, bet: Long): WinEvaluation {
        val lines = listOf(
            PaylineDiagramType.TOP to listOf(0 to 0, 0 to 1, 0 to 2),
            PaylineDiagramType.MIDDLE to listOf(1 to 0, 1 to 1, 1 to 2),
            PaylineDiagramType.BOTTOM to listOf(2 to 0, 2 to 1, 2 to 2),
            PaylineDiagramType.DIAG_DOWN to listOf(0 to 0, 1 to 1, 2 to 2),
            PaylineDiagramType.DIAG_UP to listOf(2 to 0, 1 to 1, 0 to 2)
        )
        var totalWin = 0L
        val winCoords = mutableSetOf<Pair<Int, Int>>()
        val matchedLines = mutableListOf<PaylineDiagramType>()

        lines.forEach { (lineType, line) ->
            val first = grid[line[0].first][line[0].second]
            val second = grid[line[1].first][line[1].second]
            val third = grid[line[2].first][line[2].second]
            if (first == second && second == third) {
                totalWin += (bet * first.multiplier).roundToLong()
                winCoords.addAll(line)
                matchedLines.add(lineType)
            }
        }
        return WinEvaluation(totalWin, winCoords, matchedLines)
    }

    fun triggerSpin() {
        if (isSpinning) return
        if (balance < currentBet) {
            isAutoOn = false
            return
        }

        scope.launch {
            isSpinning = true
            lastWinAmount = 0L
            winningCells = emptySet()
            winningLines = emptyList()
            balance -= currentBet
            jackpotAmount += (currentBet / 10L).coerceAtLeast(15L)

            val prevGrid = reels
            val finalGrid = List(3) { List(3) { pickWeightedSymbol() } }

            // Build downward spinning strips for each column (staggered stop: col 0 -> col 1 -> col 2)
            val newStrips = List(3) { col ->
                val steps = when (col) {
                    0 -> 14
                    1 -> 20
                    else -> 26
                }
                buildList {
                    add(pickWeightedSymbol()) // top buffer for bounce overshoot
                    add(finalGrid[0][col])
                    add(finalGrid[1][col])
                    add(finalGrid[2][col])
                    repeat(steps - 3) { add(pickWeightedSymbol()) }
                    add(prevGrid[0][col])
                    add(prevGrid[1][col])
                    add(prevGrid[2][col])
                    add(pickWeightedSymbol()) // bottom buffer
                }
            }

            columnStrips = newStrips
            reels = finalGrid
            spinTriggerId += 1

            // Wait for all 3 columns to complete downward spin + bounce settle
            delay(1_620)

            val evaluation = evaluateWin(finalGrid, currentBet)
            if (evaluation.totalWin > 0L) {
                balance += evaluation.totalWin
                lastWinAmount = evaluation.totalWin
                winningCells = evaluation.winningCells
                winningLines = evaluation.winningLines
            }

            historyList.add(
                0,
                SpinHistoryItem(
                    bet = currentBet,
                    win = evaluation.totalWin,
                    middleRow = finalGrid[1]
                )
            )
            if (historyList.size > 20) {
                historyList.removeAt(historyList.lastIndex)
            }

            isSpinning = false
        }
    }

    LaunchedEffect(isAutoOn, isSpinning) {
        if (isAutoOn && !isSpinning) {
            delay(850)
            if (isAutoOn && !isSpinning) {
                if (balance >= currentBet) {
                    triggerSpin()
                } else {
                    isAutoOn = false
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Slot Machine Frame + Cream Reels + Grand Jackpot Counter (moved slightly down; never cropped if overflowing top)
            SlotMachineStage(
                reels = reels,
                columnStrips = columnStrips,
                spinTriggerId = spinTriggerId,
                isSpinning = isSpinning,
                jackpotAmount = jackpotAmount,
                winningCells = winningCells,
                winningLines = winningLines,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .offset(y = 4.dp)
                    .zIndex(2f)
            )

            // 2. Middle Row: HISTORY (left corner) | SPIN AGAIN (slightly bigger, 8dp up) | RANKING (right corner)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 0.dp)
                    .zIndex(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.20f)
                        .fillMaxHeight()
                        .offset(x = (-3).dp)
                        .clickable { activePopup = GamePopup.HISTORY },
                    contentAlignment = Alignment.CenterStart
                ) {
                    RemoteImage(
                        url = HISTORY_CARD_URL,
                        contentDescription = "History",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 0.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        contentScale = ContentScale.Fit,
                        placeholderColor = Color.Transparent
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(0.60f)
                        .fillMaxHeight()
                        .offset(y = (-8).dp)
                        .clickable(
                            enabled = !isSpinning,
                            onClick = { triggerSpin() }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    RemoteImage(
                        url = SPIN_AGAIN_BANNER_URL,
                        contentDescription = "Spin Again",
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(1.08f),
                        contentScale = ContentScale.FillBounds,
                        placeholderColor = Color.Transparent
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(0.20f)
                        .fillMaxHeight()
                        .offset(x = 3.dp)
                        .clickable { activePopup = GamePopup.RANKING },
                    contentAlignment = Alignment.CenterEnd
                ) {
                    RemoteImage(
                        url = RANKING_CARD_URL,
                        contentDescription = "Ranking",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 6.dp, end = 0.dp, top = 10.dp, bottom = 10.dp),
                        contentScale = ContentScale.Fit,
                        placeholderColor = Color.Transparent
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // 3. Glossy 3D Crimson-Gold Card Dock: BALANCE | BET (- / +) | AUTO (OFF/ON) | SPIN
            BottomControlDock(
                balance = balance,
                bet = currentBet,
                isAutoOn = isAutoOn,
                isSpinning = isSpinning,
                canDecreaseBet = betIndex > 0 && !isSpinning,
                canIncreaseBet = betIndex < BetSteps.lastIndex && !isSpinning,
                onDecreaseBet = { if (betIndex > 0 && !isSpinning) betIndex -= 1 },
                onIncreaseBet = { if (betIndex < BetSteps.lastIndex && !isSpinning) betIndex += 1 },
                onToggleAuto = { isAutoOn = !isAutoOn },
                onSpin = { triggerSpin() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .zIndex(3f)
            )
        }

        // Floating Win Pill Overlay
        if (lastWinAmount > 0L && !isSpinning) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(8f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xE63D0610), Color(0xF2700D1C), Color(0xE63D0610))
                        )
                    )
                    .border(1.5.dp, Color(0xFFFFD873), RoundedCornerShape(20.dp))
                    .padding(horizontal = 18.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "WIN +${formatWithCommas(lastWinAmount)}",
                    color = Color(0xFFFFE99C),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Top Bar Controls overlaid on top corners (smaller icons)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .zIndex(10f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CrimsonGoldIconButton(
                iconType = if (isMuted) TopIconType.SPEAKER_MUTED else TopIconType.SPEAKER,
                onClick = onToggleMute,
                size = 28.dp
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CrimsonGoldIconButton(
                    iconType = TopIconType.QUESTION,
                    onClick = { activePopup = GamePopup.RULES },
                    size = 28.dp
                )
                CrimsonGoldIconButton(
                    iconType = TopIconType.CLOSE,
                    onClick = onClose,
                    size = 28.dp
                )
            }
        }

        // Overlays: Exact RULES Modal on ? click, plus History & Ranking
        when (activePopup) {
            GamePopup.RULES -> {
                RulesModalOverlay(
                    onDismiss = { activePopup = GamePopup.NONE }
                )
            }
            GamePopup.HISTORY, GamePopup.RANKING -> {
                HistoryRankingOverlay(
                    popup = activePopup,
                    historyList = historyList,
                    rankingList = rankingList,
                    onDismiss = { activePopup = GamePopup.NONE }
                )
            }
            GamePopup.NONE -> Unit
        }
    }
}

@Composable
private fun SlotMachineStage(
    reels: List<List<SlotSymbol>>,
    columnStrips: List<List<SlotSymbol>>,
    spinTriggerId: Int,
    isSpinning: Boolean,
    jackpotAmount: Long,
    winningCells: Set<Pair<Int, Int>>,
    winningLines: List<PaylineDiagramType>,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter
    ) {
        val frameWidth = maxWidth
        // Keep full comfortable frame height; if taller than 55VH available space, overflows upwards without cropping
        val frameHeight = maxHeight.coerceAtLeast(295.dp)

        Box(
            modifier = Modifier
                .wrapContentHeight(align = Alignment.Bottom, unbounded = true)
                .size(frameWidth, frameHeight)
        ) {
            val reelLeftPad = frameWidth * 0.088f
            val reelRightPad = frameWidth * 0.088f
            val reelTopPad = frameHeight * 0.252f
            val reelBottomPad = frameHeight * 0.072f

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = reelLeftPad,
                        end = reelRightPad,
                        top = reelTopPad,
                        bottom = reelBottomPad
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A090B))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 3.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (col in 0..2) {
                        CreamReelColumn(
                            colIndex = col,
                            symbols = listOf(reels[0][col], reels[1][col], reels[2][col]),
                            strip = columnStrips.getOrElse(col) { emptyList() },
                            spinTriggerId = spinTriggerId,
                            winRows = listOf(
                                (0 to col) in winningCells,
                                (1 to col) in winningCells,
                                (2 to col) in winningCells
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }

                // Winning Paylines Overlay (same 5 lines as Rules: TOP, MIDDLE, BOTTOM, DIAG ↘, DIAG ↗)
                if (winningLines.isNotEmpty() && !isSpinning) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(5f)
                    ) {
                        val padX = 3.dp.toPx()
                        val padY = 2.dp.toPx()
                        val colGap = 4.dp.toPx()
                        val colWidth = (size.width - padX * 2f - colGap * 2f) / 3f
                        val rowHeight = (size.height - padY * 2f) / 3f

                        fun cellCenter(row: Int, col: Int): Offset {
                            val cx = padX + col * (colWidth + colGap) + colWidth / 2f
                            val cy = padY + row * rowHeight + rowHeight / 2f
                            return Offset(cx, cy)
                        }

                        winningLines.forEach { lineType ->
                            val (startPt, endPt) = when (lineType) {
                                PaylineDiagramType.TOP -> cellCenter(0, 0) to cellCenter(0, 2)
                                PaylineDiagramType.MIDDLE -> cellCenter(1, 0) to cellCenter(1, 2)
                                PaylineDiagramType.BOTTOM -> cellCenter(2, 0) to cellCenter(2, 2)
                                PaylineDiagramType.DIAG_DOWN -> cellCenter(0, 0) to cellCenter(2, 2)
                                PaylineDiagramType.DIAG_UP -> cellCenter(2, 0) to cellCenter(0, 2)
                            }

                            drawLine(
                                color = Color(0x66FFC107),
                                start = startPt,
                                end = endPt,
                                strokeWidth = 9.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xFFFFC107),
                                start = startPt,
                                end = endPt,
                                strokeWidth = 4.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xFFFFE59E),
                                start = startPt,
                                end = endPt,
                                strokeWidth = 2.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            drawCircle(
                                color = Color(0xFFFFC107),
                                radius = 4.5.dp.toPx(),
                                center = startPt
                            )
                            drawCircle(
                                color = Color(0xFFFFF6D6),
                                radius = 2.2.dp.toPx(),
                                center = startPt
                            )
                            drawCircle(
                                color = Color(0xFFFFC107),
                                radius = 4.5.dp.toPx(),
                                center = endPt
                            )
                            drawCircle(
                                color = Color(0xFFFFF6D6),
                                radius = 2.2.dp.toPx(),
                                center = endPt
                            )
                        }
                    }
                }
            }

            RemoteImage(
                url = MACHINE_FRAME_URL,
                contentDescription = "Grand Jackpot Frame",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
                placeholderColor = Color.Transparent
            )

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = frameHeight * 0.098f)
                    .width(frameWidth * 0.56f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "GRAND JACKPOT",
                    style = TextStyle(
                        color = Color(0xFFFFF0C8),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 1.sp,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.85f),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 4f
                        )
                    ),
                    maxLines = 1
                )
                Text(
                    text = formatWithCommas(jackpotAmount),
                    style = TextStyle(
                        color = Color(0xFFFFE59E),
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        shadow = Shadow(
                            color = Color(0xFF2B070B),
                            offset = Offset(0f, 2.5f),
                            blurRadius = 6f
                        )
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CreamReelColumn(
    colIndex: Int,
    symbols: List<SlotSymbol>,
    strip: List<SlotSymbol>,
    spinTriggerId: Int,
    winRows: List<Boolean>,
    modifier: Modifier = Modifier
) {
    val reelBrush = Brush.verticalGradient(
        0.00f to Color(0xFF7B6D5F),
        0.07f to Color(0xFFD5C6B2),
        0.18f to Color(0xFFF6ECDA),
        0.50f to Color(0xFFFFFAF0),
        0.82f to Color(0xFFF6ECDA),
        0.93f to Color(0xFFD5C6B2),
        1.00f to Color(0xFF7B6D5F)
    )

    val offsetAnim = remember { Animatable(0f) }
    var activeAnimSpinId by remember { mutableIntStateOf(0) }
    var settledSpinId by remember { mutableIntStateOf(0) }

    LaunchedEffect(spinTriggerId) {
        if (spinTriggerId > 0 && strip.size >= 5) {
            val totalSteps = (strip.size - 5).toFloat()
            val spinDurationMs = when (colIndex) {
                0 -> 850
                1 -> 1_150
                else -> 1_450
            }
            offsetAnim.snapTo(0f)
            activeAnimSpinId = spinTriggerId

            // Real downward slot machine reel spin with slight overshoot + bounce settle
            offsetAnim.animateTo(
                targetValue = totalSteps + 0.22f,
                animationSpec = tween(
                    durationMillis = spinDurationMs,
                    easing = CubicBezierEasing(0.20f, 0.0f, 0.14f, 1.0f)
                )
            )
            offsetAnim.animateTo(
                targetValue = totalSteps,
                animationSpec = tween(
                    durationMillis = 130,
                    easing = FastOutSlowInEasing
                )
            )
            settledSpinId = spinTriggerId
        }
    }

    val isShowingSpinStrip = spinTriggerId > 0 && strip.size >= 5 && settledSpinId != spinTriggerId

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(reelBrush)
            .border(1.dp, Color(0x664B2B15), RoundedCornerShape(10.dp))
            .clipToBounds()
    ) {
        if (isShowingSpinStrip) {
            val cellHeight = maxHeight / 3f
            val cellHeightPx = with(LocalDensity.current) { cellHeight.toPx() }
            val currentOffset = if (activeAnimSpinId == spinTriggerId) offsetAnim.value else 0f
            val totalSteps = (strip.size - 5).coerceAtLeast(1)
            val floored = floor(currentOffset).toInt()
            val frac = currentOffset - floored
            val baseIndex = 1 + totalSteps - floored

            Box(modifier = Modifier.fillMaxSize()) {
                for (slot in -1..3) {
                    val symIndex = (baseIndex + slot).coerceIn(0, strip.lastIndex)
                    val symbol = strip[symIndex]
                    val yOffsetPx = (slot + frac) * cellHeightPx

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cellHeight)
                            .graphicsLayer { translationY = yOffsetPx },
                        contentAlignment = Alignment.Center
                    ) {
                        RemoteImage(
                            url = symbol.url,
                            contentDescription = symbol.label,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            contentScale = ContentScale.Fit,
                            placeholderColor = Color.Transparent
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0x88BFA98D))
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                symbols.forEachIndexed { rowIndex, symbol ->
                    val isWinner = winRows[rowIndex]
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .then(
                                if (isWinner) {
                                    Modifier
                                        .background(Color(0x45FFD54F))
                                        .border(2.dp, Color(0xFFFFC107))
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        RemoteImage(
                            url = symbol.url,
                            contentDescription = symbol.label,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            contentScale = ContentScale.Fit,
                            placeholderColor = Color.Transparent
                        )
                    }

                    if (rowIndex < 2) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0x88BFA98D))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomControlDock(
    balance: Long,
    bet: Long,
    isAutoOn: Boolean,
    isSpinning: Boolean,
    canDecreaseBet: Boolean,
    canIncreaseBet: Boolean,
    onDecreaseBet: () -> Unit,
    onIncreaseBet: () -> Unit,
    onToggleAuto: () -> Unit,
    onSpin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spinScale by animateFloatAsState(
        targetValue = if (isSpinning) 0.95f else 1f,
        label = "spinScale"
    )

    // Glossy 3D Crimson-Gold Card Dock matching reference image
    Box(
        modifier = modifier
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val outerCorner = CornerRadius(16.dp.toPx(), 16.dp.toPx())
            val innerCorner = CornerRadius(13.dp.toPx(), 13.dp.toPx())

            // Outer dark metallic crimson chassis
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFF7D242C),
                    0.14f to Color(0xFF470D14),
                    0.50f to Color(0xFF2B050A),
                    0.86f to Color(0xFF3E0A11),
                    1.00f to Color(0xFF1A0205)
                ),
                cornerRadius = outerCorner
            )

            // Recessed dark wine tray behind the 4 control cards
            val inset = 3.dp.toPx()
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFF1A0307),
                    0.22f to Color(0xFF2E070D),
                    0.82f to Color(0xFF1C0307),
                    1.00f to Color(0xFF110103)
                ),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                cornerRadius = innerCorner
            )

            // Outer metallic copper-gold rim border
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFFD98772),
                    0.18f to Color(0xFF7B2B28),
                    0.50f to Color(0xFF4D1418),
                    0.85f to Color(0xFF964135),
                    1.00f to Color(0xFF431113)
                ),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = CornerRadius(15.dp.toPx(), 15.dp.toPx()),
                style = Stroke(width = 1.6.dp.toPx())
            )

            // Specular bright top rim highlight across the dock bar
            drawLine(
                brush = Brush.horizontalGradient(
                    0.00f to Color.Transparent,
                    0.12f to Color(0xCCFFE0C2),
                    0.50f to Color(0xFFFFEFE0),
                    0.88f to Color(0xCCFFE0C2),
                    1.00f to Color.Transparent
                ),
                start = Offset(w * 0.04f, 1.5.dp.toPx()),
                end = Offset(w * 0.96f, 1.5.dp.toPx()),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Subtle warm bottom rim reflection
            drawLine(
                brush = Brush.horizontalGradient(
                    0.00f to Color.Transparent,
                    0.20f to Color(0x66C76C54),
                    0.50f to Color(0x99E39574),
                    0.80f to Color(0x66C76C54),
                    1.00f to Color.Transparent
                ),
                start = Offset(w * 0.08f, h - 1.8.dp.toPx()),
                end = Offset(w * 0.92f, h - 1.8.dp.toPx()),
                strokeWidth = 1.1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. BALANCE Card (with custom user coin image icon)
            Box(
                modifier = Modifier
                    .weight(1.12f)
                    .fillMaxHeight()
            ) {
                RemoteImage(
                    url = BALANCE_CARD_URL,
                    contentDescription = "Balance Card",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    placeholderColor = Color.Transparent
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = "BALANCE",
                        color = Color(0xFFF6E7D6),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        RemoteImage(
                            url = BALANCE_COIN_ICON_URL,
                            contentDescription = "Coins Icon",
                            modifier = Modifier.size(18.dp),
                            contentScale = ContentScale.Fit,
                            placeholderColor = Color.Transparent
                        )
                        Text(
                            text = formatCompactBalance(balance),
                            color = Color(0xFFFFF5DC),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 2. BET Card (- | BET & value | +)
            Box(
                modifier = Modifier
                    .weight(1.66f)
                    .fillMaxHeight()
            ) {
                RemoteImage(
                    url = BET_CARD_URL,
                    contentDescription = "Bet Card",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    placeholderColor = Color.Transparent
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 7.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BetCircleButton(
                        symbol = "−",
                        enabled = canDecreaseBet,
                        onClick = onDecreaseBet
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "BET",
                            color = Color(0xFFF4E6FF),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = formatBetValue(bet),
                            color = Color(0xFFFFF6E5),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                    }

                    BetCircleButton(
                        symbol = "+",
                        enabled = canIncreaseBet,
                        onClick = onIncreaseBet
                    )
                }
            }

            // 3. AUTO Card
            Box(
                modifier = Modifier
                    .weight(0.74f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleAuto)
            ) {
                RemoteImage(
                    url = AUTO_CARD_URL,
                    contentDescription = "Auto Card",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    placeholderColor = Color.Transparent
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = "AUTO",
                        color = Color(0xFFF6FFF2),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp,
                        maxLines = 1
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xA60E3310))
                            .border(
                                width = 0.8.dp,
                                color = if (isAutoOn) Color(0xFF9BFF7A) else Color(0x7094E282),
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(4.5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isAutoOn) Color(0xFF7CFF4F) else Color(0xFFB7D6A8)
                                )
                        )
                        Text(
                            text = if (isAutoOn) "ON" else "OFF",
                            color = Color(0xFFE9F7E4),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }

            // 4. SPIN Button
            Box(
                modifier = Modifier
                    .weight(1.28f)
                    .fillMaxHeight()
                    .scale(spinScale)
                    .clickable(
                        enabled = !isSpinning,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onSpin
                    ),
                contentAlignment = Alignment.Center
            ) {
                RemoteImage(
                    url = SPIN_BUTTON_URL,
                    contentDescription = "Spin Button",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    placeholderColor = Color.Transparent
                )
            }
        }
    }
}

@Composable
private fun BetCircleButton(
    symbol: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .shadow(elevation = 3.dp, shape = CircleShape)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val r = minOf(w, h) / 2f
            val c = Offset(w / 2f, h / 2f)

            drawCircle(
                brush = Brush.verticalGradient(
                    colors = if (enabled) {
                        listOf(Color(0xFF9F6AD9), Color(0xFF5D2599), Color(0xFF330F5E))
                    } else {
                        listOf(Color(0xFF593D7A), Color(0xFF3B2159), Color(0xFF24113A))
                    }
                ),
                radius = r,
                center = c
            )

            // Glossy top crescent highlight
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent)
                ),
                topLeft = Offset(w * 0.16f, h * 0.08f),
                size = Size(w * 0.68f, h * 0.36f)
            )

            // Subtle metallic violet rim
            drawCircle(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFD6B4FF), Color(0xFF4E1B85))
                ),
                radius = r - 0.8.dp.toPx(),
                center = c,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Text(
            text = symbol,
            color = if (enabled) Color.White else Color.White.copy(alpha = 0.45f),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 18.sp
        )
    }
}

// Exact RULES Modal matching reference screenshots (Payouts & Paylines tabs)
@Composable
private fun RulesModalOverlay(onDismiss: () -> Unit) {
    var selectedTab by remember { mutableStateOf(RulesTab.PAYOUTS) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .zIndex(25f),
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
            val headerHeightDp = 52.dp

            // Card Background + Gold Frame + Corner Glow Flares + Bottom Center Glowing Diamond
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val radius = 18.dp.toPx()
                val headerY = headerHeightDp.toPx()

                // Deep wine-maroon card body
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.00f to Color(0xFF33060F),
                        0.26f to Color(0xFF1F0309),
                        1.00f to Color(0xFF130105)
                    ),
                    cornerRadius = CornerRadius(radius, radius)
                )

                // Soft outer golden aura around card
                drawRoundRect(
                    color = Color(0x30FFD27D),
                    topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                    size = Size(w - 1.dp.toPx(), h - 1.dp.toPx()),
                    cornerRadius = CornerRadius(radius, radius),
                    style = Stroke(width = 3.dp.toPx())
                )

                // Outer golden metallic border
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.00f to Color(0xFFFFE5A6),
                        0.15f to Color(0xFFDAA052),
                        0.50f to Color(0xFFA87136),
                        0.86f to Color(0xFFDFA85B),
                        1.00f to Color(0xFFFFE5A6)
                    ),
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                    cornerRadius = CornerRadius(radius, radius),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                // Left & Right golden corner sparkle flares at header divider junctions
                val flareRadius = 11.dp.toPx()
                listOf(Offset(2.dp.toPx(), headerY), Offset(w - 2.dp.toPx(), headerY)).forEach { pt ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xE6FFF4CA), Color(0x66FFBE55), Color.Transparent),
                            center = pt,
                            radius = flareRadius
                        ),
                        radius = flareRadius,
                        center = pt
                    )
                }

                // Bottom center glowing golden diamond + tiny flanking dots
                val cx = w / 2f
                val cy = h - 1.2.dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xB3FFE9A8), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = 12.dp.toPx()
                    ),
                    radius = 12.dp.toPx(),
                    center = Offset(cx, cy)
                )
                val d = 4.2.dp.toPx()
                val diamond = Path().apply {
                    moveTo(cx, cy - d)
                    lineTo(cx + d, cy)
                    lineTo(cx, cy + d)
                    lineTo(cx - d, cy)
                    close()
                }
                drawPath(path = diamond, color = Color(0xFFFFF0BE))
                drawCircle(
                    color = Color(0xFFFFE29A),
                    radius = 1.5.dp.toPx(),
                    center = Offset(cx - 10.dp.toPx(), cy)
                )
                drawCircle(
                    color = Color(0xFFFFE29A),
                    radius = 1.5.dp.toPx(),
                    center = Offset(cx + 10.dp.toPx(), cy)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.5.dp)
                    .clip(RoundedCornerShape(17.dp))
            ) {
                // Header Bar: Crimson gradient + Centered RULES + Right X Circle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(headerHeightDp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF70121D), Color(0xFF3E060E))
                            )
                        )
                        .padding(horizontal = 14.dp)
                ) {
                    Text(
                        text = "RULES",
                        color = Color(0xFFFFF2D2),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF26050A))
                            .border(1.2.dp, Color(0xFFE3B66A), CircleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(12.dp)) {
                            drawLine(
                                color = Color(0xFFFFF5DF),
                                start = Offset(1f, 1f),
                                end = Offset(size.width - 1f, size.height - 1f),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xFFFFF5DF),
                                start = Offset(size.width - 1f, 1f),
                                end = Offset(1f, size.height - 1f),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Glowing Gold Header Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.8.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFFFF0BF),
                                    Color(0xFFD89B49),
                                    Color(0xFFFFF4CC),
                                    Color(0xFFD89B49),
                                    Color(0xFFFFF0BF)
                                )
                            )
                        )
                )

                // Body Area
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Five lines. One bet. Every spin.",
                        color = Color(0xFFCBB6B8),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Segmented Tab Control: Payouts | Paylines
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF140207))
                            .border(1.dp, Color(0xFF5D2D38), RoundedCornerShape(10.dp))
                            .padding(3.dp)
                    ) {
                        RulesSegmentTab(
                            title = "Payouts",
                            selected = selectedTab == RulesTab.PAYOUTS,
                            onClick = { selectedTab = RulesTab.PAYOUTS },
                            modifier = Modifier.weight(1f)
                        )
                        RulesSegmentTab(
                            title = "Paylines",
                            selected = selectedTab == RulesTab.PAYLINES,
                            onClick = { selectedTab = RulesTab.PAYLINES },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tab Content
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        when (selectedTab) {
                            RulesTab.PAYOUTS -> RulesPayoutsContent()
                            RulesTab.PAYLINES -> RulesPaylinesContent()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RulesSegmentTab(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .then(
                if (selected) {
                    Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF542834), Color(0xFF401B26))
                            )
                        )
                        .border(1.dp, Color(0xFF8C5B66), RoundedCornerShape(8.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (selected) Color(0xFFFFF5E2) else Color(0xFFD4BEBC),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RulesPayoutsContent() {
    val payoutsOrder = listOf(
        SlotSymbol.SEVEN,
        SlotSymbol.STAR,
        SlotSymbol.BAR,
        SlotSymbol.CHERRY,
        SlotSymbol.BELL
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "MATCH 3 ON ANY LINE",
                color = Color(0xFFB89EA0),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "PAYS",
                color = Color(0xFFB89EA0),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            )
        }

        payoutsOrder.forEachIndexed { index, symbol ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.width(96.dp)
                ) {
                    repeat(3) {
                        RemoteImage(
                            url = symbol.url,
                            contentDescription = symbol.label,
                            modifier = Modifier.size(27.dp),
                            contentScale = ContentScale.Fit,
                            placeholderColor = Color.Transparent
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = symbol.label,
                    color = Color(0xFFEEE0DC),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = symbol.payLabel,
                    color = Color(0xFFFFF3D8),
                    fontSize = 18.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            if (index < payoutsOrder.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.8.dp)
                        .background(Color(0x28D4A26A))
                )
            }
        }
    }
}

private enum class PaylineDiagramType(val label: String) {
    TOP("TOP"),
    MIDDLE("MIDDLE"),
    BOTTOM("BOTTOM"),
    DIAG_DOWN("DIAG ↘"),
    DIAG_UP("DIAG ↗")
}

@Composable
private fun RulesPaylinesContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "ALL FIVE LINES ARE ALWAYS ACTIVE",
            color = Color(0xFFFFEFCA),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // 5 Mini 3x3 Payline Grid Diagrams
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            PaylineDiagramType.entries.forEach { diagram ->
                PaylineMiniGrid(
                    type = diagram,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Numbered Rules List
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            RuleNumberedRow(
                number = "1.",
                text = "Match three identical symbols on a line."
            )
            RuleNumberedRow(
                number = "2.",
                text = "Your bet is charged once and covers all five lines."
            )
            RuleNumberedRow(
                number = "3.",
                text = "Winning lines are added together. One symbol can be part of more than one winning line."
            )
            RuleNumberedRow(
                number = "4.",
                text = "Vertical columns and mixed symbols do not pay."
            )
        }

        // Example Card Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF25060E))
                .border(1.dp, Color(0xFFA47C4C), RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "EXAMPLE · TOTAL BET 100",
                color = Color(0xFFD6B486),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
            Text(
                text = "Bell 40 + Cherries 80 = WIN 120",
                color = Color(0xFFFFF3D9),
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Only 100 coins are charged.",
                color = Color(0xFFD2BCBA),
                fontSize = 13.sp
            )
        }

        Text(
            text = "Grand is triggered only by three Red 7s on a payline.",
            color = Color(0xFFEAE0DC),
            fontSize = 14.sp,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun PaylineMiniGrid(
    type: PaylineDiagramType,
    modifier: Modifier = Modifier
) {
    val activeCells = when (type) {
        PaylineDiagramType.TOP -> setOf(0 to 0, 0 to 1, 0 to 2)
        PaylineDiagramType.MIDDLE -> setOf(1 to 0, 1 to 1, 1 to 2)
        PaylineDiagramType.BOTTOM -> setOf(2 to 0, 2 to 1, 2 to 2)
        PaylineDiagramType.DIAG_DOWN -> setOf(0 to 0, 1 to 1, 2 to 2)
        PaylineDiagramType.DIAG_UP -> setOf(2 to 0, 1 to 1, 0 to 2)
    }

    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Canvas(modifier = Modifier.size(50.dp)) {
            val gap = 3.dp.toPx()
            val cellSize = (size.width - gap * 2f) / 3f
            val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

            fun cellCenter(row: Int, col: Int): Offset {
                val left = col * (cellSize + gap)
                val top = row * (cellSize + gap)
                return Offset(left + cellSize / 2f, top + cellSize / 2f)
            }

            for (r in 0..2) {
                for (c in 0..2) {
                    val left = c * (cellSize + gap)
                    val top = r * (cellSize + gap)
                    val isActive = (r to c) in activeCells

                    if (isActive) {
                        drawRoundRect(
                            color = Color(0x55D9A54A),
                            topLeft = Offset(left, top),
                            size = Size(cellSize, cellSize),
                            cornerRadius = corner
                        )
                        drawRoundRect(
                            color = Color(0xFFF2CA7A),
                            topLeft = Offset(left, top),
                            size = Size(cellSize, cellSize),
                            cornerRadius = corner,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    } else {
                        drawRoundRect(
                            color = Color(0xFF6D464C),
                            topLeft = Offset(left, top),
                            size = Size(cellSize, cellSize),
                            cornerRadius = corner,
                            style = Stroke(width = 0.9.dp.toPx())
                        )
                    }
                }
            }

            val (startPt, endPt) = when (type) {
                PaylineDiagramType.TOP -> cellCenter(0, 0) to cellCenter(0, 2)
                PaylineDiagramType.MIDDLE -> cellCenter(1, 0) to cellCenter(1, 2)
                PaylineDiagramType.BOTTOM -> cellCenter(2, 0) to cellCenter(2, 2)
                PaylineDiagramType.DIAG_DOWN -> cellCenter(0, 0) to cellCenter(2, 2)
                PaylineDiagramType.DIAG_UP -> cellCenter(2, 0) to cellCenter(0, 2)
            }

            drawLine(
                color = Color(0x66FFE294),
                start = startPt,
                end = endPt,
                strokeWidth = 4.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFFEBB0),
                start = startPt,
                end = endPt,
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        Text(
            text = type.label,
            color = Color(0xFFFFF1D0),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RuleNumberedRow(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = number,
            color = Color(0xFFD8BCB7),
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 21.sp
        )
        Text(
            text = text,
            color = Color(0xFFEFE2DE),
            fontSize = 14.5.sp,
            lineHeight = 21.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HistoryRankingOverlay(
    popup: GamePopup,
    historyList: List<SpinHistoryItem>,
    rankingList: List<RankingItem>,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(onClick = onDismiss)
            .zIndex(20f),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF3E0812), Color(0xFF1F0308))
                    )
                )
                .border(1.5.dp, Color(0xFFE5B35C), RoundedCornerShape(18.dp))
                .clickable(enabled = false) {}
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (popup == GamePopup.HISTORY) "SPIN HISTORY" else "TOP RANKING",
                    color = JackpotGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                CrimsonGoldIconButton(
                    iconType = TopIconType.CLOSE,
                    onClick = onDismiss,
                    size = 28.dp
                )
            }

            if (popup == GamePopup.HISTORY) {
                if (historyList.isEmpty()) {
                    Text(
                        text = "No spins yet. Tap SPIN to play!",
                        color = Color(0xFFDDCBB5),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(190.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(historyList) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x44000000))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bet: ${formatWithCommas(item.bet)}",
                                    color = Color(0xFFEBD9C3),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (item.win > 0) "+${formatWithCommas(item.win)}" else "0",
                                    color = if (item.win > 0) Color(0xFF7BFF6B) else Color(0xFFB59A9A),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rankingList.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x44000000))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${entry.rank}  ${entry.name}",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatWithCommas(entry.prize),
                                color = JackpotGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatWithCommas(value: Long): String =
    String.format(Locale.US, "%,d", value)

private fun formatCompactBalance(value: Long): String {
    return when {
        value >= 1_000_000L -> {
            val m = value / 1_000_000.0
            if (value % 1_000_000L == 0L) "${value / 1_000_000L}M"
            else String.format(Locale.US, "%.1fM", m)
        }
        value >= 1_000L -> {
            val k = value / 1_000.0
            if (value % 1_000L == 0L) "${value / 1_000L}K"
            else String.format(Locale.US, "%.1fK", k)
        }
        else -> value.toString()
    }
}

private fun formatBetValue(value: Long): String {
    return if (value >= 10_000L) "${value / 1_000L}K" else value.toString()
}

private enum class TopIconType {
    SPEAKER,
    SPEAKER_MUTED,
    QUESTION,
    CLOSE
}

@Composable
private fun CrimsonGoldIconButton(
    iconType: TopIconType,
    onClick: () -> Unit,
    size: Dp = 36.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .shadow(elevation = 4.dp, shape = CircleShape)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)
            val radius = minOf(w, h) / 2f

            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFF0C2),
                        Color(0xFFE3A84B),
                        Color(0xFF8C5318),
                        Color(0xFFFFD885)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                radius = radius,
                center = center
            )

            drawCircle(
                color = Color(0xFF3E0509),
                radius = radius * 0.89f,
                center = center
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFB81E2B),
                        Color(0xFF7B0B14),
                        Color(0xFF3F0207)
                    ),
                    center = Offset(w * 0.48f, h * 0.28f),
                    radius = radius * 0.98f
                ),
                radius = radius * 0.84f,
                center = center
            )

            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.32f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(w * 0.22f, h * 0.11f),
                size = Size(w * 0.56f, h * 0.28f)
            )

            drawArc(
                color = Color(0xFFD64545).copy(alpha = 0.40f),
                startAngle = 35f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(w * 0.14f, h * 0.14f),
                size = Size(w * 0.72f, h * 0.72f),
                style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
            )

            val strokeWidth = w * 0.075f
            val iconStroke = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            when (iconType) {
                TopIconType.SPEAKER, TopIconType.SPEAKER_MUTED -> {
                    val speakerPath = Path().apply {
                        moveTo(w * 0.25f, h * 0.42f)
                        lineTo(w * 0.36f, h * 0.42f)
                        lineTo(w * 0.51f, h * 0.29f)
                        lineTo(w * 0.51f, h * 0.71f)
                        lineTo(w * 0.36f, h * 0.58f)
                        lineTo(w * 0.25f, h * 0.58f)
                        close()
                    }
                    drawPath(
                        path = speakerPath,
                        color = IconCreamWhite,
                        style = iconStroke
                    )

                    if (iconType == TopIconType.SPEAKER) {
                        drawArc(
                            color = IconCreamWhite,
                            startAngle = -42f,
                            sweepAngle = 84f,
                            useCenter = false,
                            topLeft = Offset(w * 0.44f, h * 0.36f),
                            size = Size(w * 0.22f, h * 0.28f),
                            style = iconStroke
                        )
                        drawArc(
                            color = IconCreamWhite,
                            startAngle = -46f,
                            sweepAngle = 92f,
                            useCenter = false,
                            topLeft = Offset(w * 0.43f, h * 0.27f),
                            size = Size(w * 0.34f, h * 0.46f),
                            style = iconStroke
                        )
                    } else {
                        drawLine(
                            color = IconCreamWhite,
                            start = Offset(w * 0.62f, h * 0.42f),
                            end = Offset(w * 0.76f, h * 0.58f),
                            strokeWidth = strokeWidth,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = IconCreamWhite,
                            start = Offset(w * 0.76f, h * 0.42f),
                            end = Offset(w * 0.62f, h * 0.58f),
                            strokeWidth = strokeWidth,
                            cap = StrokeCap.Round
                        )
                    }
                }

                TopIconType.QUESTION -> {
                    val qPath = Path().apply {
                        moveTo(w * 0.38f, h * 0.38f)
                        cubicTo(
                            w * 0.38f, h * 0.25f,
                            w * 0.63f, h * 0.25f,
                            w * 0.63f, h * 0.39f
                        )
                        cubicTo(
                            w * 0.63f, h * 0.48f,
                            w * 0.50f, h * 0.50f,
                            w * 0.50f, h * 0.58f
                        )
                    }
                    drawPath(
                        path = qPath,
                        color = IconCreamWhite,
                        style = iconStroke
                    )
                    drawCircle(
                        color = IconCreamWhite,
                        radius = strokeWidth * 0.62f,
                        center = Offset(w * 0.50f, h * 0.71f)
                    )
                }

                TopIconType.CLOSE -> {
                    drawLine(
                        color = IconCreamWhite,
                        start = Offset(w * 0.35f, h * 0.35f),
                        end = Offset(w * 0.65f, h * 0.65f),
                        strokeWidth = strokeWidth * 1.05f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = IconCreamWhite,
                        start = Offset(w * 0.65f, h * 0.35f),
                        end = Offset(w * 0.35f, h * 0.65f),
                        strokeWidth = strokeWidth * 1.05f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun InternetProtocolBackground(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(IpBgTop, IpBgMid, IpBgBottom))
        )
    ) {
        val gridSpacing = 44.dp.toPx()
        val lineColor = IpCyan.copy(alpha = 0.08f)

        var x = 0f
        while (x <= size.width) {
            drawLine(
                color = lineColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f
            )
            x += gridSpacing
        }

        var y = 0f
        while (y <= size.height) {
            drawLine(
                color = lineColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
            y += gridSpacing
        }

        val nodes = listOf(
            Offset(size.width * 0.18f, size.height * 0.22f),
            Offset(size.width * 0.78f, size.height * 0.16f),
            Offset(size.width * 0.52f, size.height * 0.42f),
            Offset(size.width * 0.24f, size.height * 0.68f),
            Offset(size.width * 0.82f, size.height * 0.62f),
            Offset(size.width * 0.50f, size.height * 0.82f)
        )

        val links = listOf(0 to 1, 0 to 2, 1 to 2, 2 to 3, 2 to 4, 3 to 5, 4 to 5)
        links.forEach { (from, to) ->
            drawLine(
                color = IpCyan.copy(alpha = 0.22f),
                start = nodes[from],
                end = nodes[to],
                strokeWidth = 1.5f
            )
        }

        nodes.forEach { point ->
            drawCircle(color = IpCyan.copy(alpha = 0.16f), radius = 14f, center = point)
            drawCircle(color = IpCyan.copy(alpha = 0.75f), radius = 4.5f, center = point)
        }
    }
}

@Composable
private fun FourSquareGridIcon(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xCC06101F))
            .border(1.dp, IpCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                SmallGridSquare()
                SmallGridSquare()
            }
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                SmallGridSquare()
                SmallGridSquare()
            }
        }
    }
}

@Composable
private fun SmallGridSquare() {
    Box(
        modifier = Modifier
            .size(7.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(IpCyan)
    )
}

@Composable
private fun RemoteImage(
    url: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderColor: Color = Color(0xFF1A0A0D)
) {
    var bitmap by remember(url) { mutableStateOf(RemoteBitmapCache.map[url]) }

    LaunchedEffect(url) {
        if (bitmap == null) {
            bitmap = RemoteBitmapCache.load(url)
        }
    }

    val loadedBitmap = bitmap
    if (loadedBitmap != null) {
        Image(
            bitmap = loadedBitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else if (placeholderColor != Color.Transparent) {
        Box(modifier = modifier.background(placeholderColor))
    } else {
        Box(modifier = modifier)
    }
}
