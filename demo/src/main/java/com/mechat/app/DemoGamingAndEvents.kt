package com.mechat.app

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.MediaPlayer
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.roundToLong
import kotlin.math.sin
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

// Separate MP4 audio tracks from public folder (audio-only playback)
private const val GAME_BGM_URL = "${GITHUB_RAW_BASE}public/VID_20261228_043006_822_bsl.mp4"
private const val BUTTON_CLICK_SOUND_URL = "${GITHUB_RAW_BASE}public/VID_20261228_043544_145_bsl.mp4"
private const val BIG_WIN_SOUND_URL = "${GITHUB_RAW_BASE}public/VID_20261228_043701_228_bsl.mp4"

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

private val ALL_AUDIO_ASSETS = listOf(
    GAME_BGM_URL,
    BUTTON_CLICK_SOUND_URL,
    BIG_WIN_SOUND_URL
).distinct()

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

private object RemoteAudioCache {
    private val map = ConcurrentHashMap<String, File>()

    suspend fun load(context: Context, url: String): File? {
        map[url]?.takeIf { it.exists() && it.length() > 0L }?.let { return it }
        val file = withContext(Dispatchers.IO) {
            runCatching {
                val cacheDir = File(context.cacheDir, "mechat_game_audio").apply { mkdirs() }
                val fileName = "${url.hashCode().toUInt()}.mp4"
                val targetFile = File(cacheDir, fileName)
                if (targetFile.exists() && targetFile.length() > 0L) {
                    return@runCatching targetFile
                }
                val tempFile = File(cacheDir, "$fileName.tmp")
                val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 20_000
                    doInput = true
                }
                try {
                    connection.inputStream.use { input ->
                        tempFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (tempFile.length() > 0L) {
                        tempFile.renameTo(targetFile)
                        targetFile
                    } else {
                        tempFile.delete()
                        null
                    }
                } finally {
                    connection.disconnect()
                }
            }.getOrNull()
        }
        if (file != null) {
            map[url] = file
        }
        return file
    }
}

private class GameAudioController(private val context: Context) {
    private val audioLock = Any()
    private var bgmPlayer: MediaPlayer? = null
    private var bigWinPlayer: MediaPlayer? = null
    private var clickPlayer: MediaPlayer? = null
    private var clickSourcePath: String? = null

    @Volatile
    private var muted: Boolean = false
    @Volatile
    private var released: Boolean = false

    private fun bgmAudioAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

    private fun sfxAudioAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

    fun setMuted(isMuted: Boolean) {
        muted = isMuted
        val bgmVol = if (isMuted) 0f else 0.55f
        val sfxVol = if (isMuted) 0f else 1.0f
        synchronized(audioLock) {
            runCatching { bgmPlayer?.setVolume(bgmVol, bgmVol) }
            runCatching { bigWinPlayer?.setVolume(sfxVol, sfxVol) }
            runCatching { clickPlayer?.setVolume(sfxVol, sfxVol) }
        }
    }

    suspend fun startLoopingBgm(bgmUrl: String, clickUrl: String) {
        if (released) return
        val bgmFile = RemoteAudioCache.load(context, bgmUrl)
        val clickFile = RemoteAudioCache.load(context, clickUrl)

        withContext(Dispatchers.IO) {
            if (released) return@withContext

            // Start continuous looping BGM
            if (bgmFile != null) {
                runCatching {
                    val player = MediaPlayer().apply {
                        setAudioAttributes(bgmAudioAttributes())
                        setDataSource(bgmFile.absolutePath)
                        isLooping = true
                        val v = if (muted) 0f else 0.55f
                        setVolume(v, v)
                        prepare()
                        start()
                    }
                    synchronized(audioLock) {
                        if (released) {
                            player.release()
                        } else {
                            bgmPlayer?.runCatching {
                                if (isPlaying) stop()
                                release()
                            }
                            bgmPlayer = player
                        }
                    }
                }
            }

            // Pre-prepare click MediaPlayer so the very first tap plays immediately
            if (clickFile != null) {
                runCatching {
                    val preparedClick = MediaPlayer().apply {
                        setAudioAttributes(sfxAudioAttributes())
                        setDataSource(clickFile.absolutePath)
                        isLooping = false
                        val v = if (muted) 0f else 1.0f
                        setVolume(v, v)
                        prepare()
                    }
                    synchronized(audioLock) {
                        if (released) {
                            preparedClick.release()
                        } else {
                            clickPlayer?.runCatching {
                                if (isPlaying) stop()
                                release()
                            }
                            clickPlayer = preparedClick
                            clickSourcePath = clickFile.absolutePath
                        }
                    }
                }
            }
        }
    }

    // Plays Big Win MP4 audio strictly ONCE (does NOT interrupt or repeat BGM)
    suspend fun playBigWinOnce(url: String) {
        if (released) return
        val file = RemoteAudioCache.load(context, url) ?: return
        withContext(Dispatchers.IO) {
            if (released) return@withContext
            runCatching {
                val player = MediaPlayer().apply {
                    setAudioAttributes(sfxAudioAttributes())
                    setDataSource(file.absolutePath)
                    isLooping = false
                    val v = if (muted) 0f else 1.0f
                    setVolume(v, v)
                    setOnCompletionListener { mp ->
                        synchronized(audioLock) {
                            runCatching { mp.release() }
                            if (bigWinPlayer === mp) {
                                bigWinPlayer = null
                            }
                        }
                    }
                    prepare()
                }
                synchronized(audioLock) {
                    if (released) {
                        player.release()
                        return@synchronized
                    }
                    bigWinPlayer?.runCatching {
                        if (isPlaying) stop()
                        release()
                    }
                    bigWinPlayer = player
                    player.start()
                }
            }
        }
    }

    // Plays Click MP4 audio cleanly once per button tap (does NOT interrupt or repeat BGM)
    suspend fun playButtonClick(url: String) {
        if (released || muted) return
        val file = RemoteAudioCache.load(context, url) ?: return
        withContext(Dispatchers.IO) {
            if (released || muted) return@withContext
            synchronized(audioLock) {
                if (released || muted) return@synchronized
                val existing = clickPlayer
                val reused = if (existing != null && clickSourcePath == file.absolutePath) {
                    runCatching {
                        existing.setVolume(1.0f, 1.0f)
                        existing.seekTo(0)
                        if (!existing.isPlaying) {
                            existing.start()
                        }
                        true
                    }.getOrDefault(false)
                } else {
                    false
                }

                if (!reused) {
                    existing?.runCatching {
                        if (isPlaying) stop()
                        release()
                    }
                    clickPlayer = null
                    clickSourcePath = null
                    runCatching {
                        val player = MediaPlayer().apply {
                            setAudioAttributes(sfxAudioAttributes())
                            setDataSource(file.absolutePath)
                            isLooping = false
                            setVolume(1.0f, 1.0f)
                            prepare()
                            start()
                        }
                        if (released) {
                            player.release()
                        } else {
                            clickPlayer = player
                            clickSourcePath = file.absolutePath
                        }
                    }
                }
            }
        }
    }

    fun releaseAll() {
        released = true
        synchronized(audioLock) {
            listOf(bgmPlayer, bigWinPlayer, clickPlayer).forEach { mp ->
                mp?.runCatching {
                    if (isPlaying) stop()
                    release()
                }
            }
            bgmPlayer = null
            bigWinPlayer = null
            clickPlayer = null
            clickSourcePath = null
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoGamingAndEventsPage(onBack: () -> Unit = {}) {
    val context = LocalContext.current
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
                    val imageJobs = ALL_GAME_ASSETS.map { url -> async { RemoteBitmapCache.load(url) } }
                    val audioJobs = ALL_AUDIO_ASSETS.map { url -> async { RemoteAudioCache.load(context, url) } }
                    imageJobs.awaitAll()
                    audioJobs.awaitAll()
                }
            }
            minLoadingTime.await()
            preloadAll.await()
            isGameLoading = false
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val menuSheetHeight = maxHeight * 0.20f
        val gameSheetHeight = maxHeight * 0.60f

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

        // 60VH Fixed Non-Draggable Game Overlay (cannot be dragged down by hand, allows frame overflow without crop)
        if (showGameSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(20f)
            ) {
                // Scrim behind the 60VH sheet (blocks accidental clicks/drags)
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

                // 60VH Container anchored at bottom (NO clipping on parent so slot frame is never cropped)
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

                    // Unclipped content layer (slot machine frame can extend past top without cropping)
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audioController = remember(context) { GameAudioController(context.applicationContext) }

    LaunchedEffect(Unit) {
        audioController.setMuted(isMuted)
        audioController.startLoopingBgm(
            bgmUrl = GAME_BGM_URL,
            clickUrl = BUTTON_CLICK_SOUND_URL
        )
    }

    LaunchedEffect(isMuted) {
        audioController.setMuted(isMuted)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioController.releaseAll()
        }
    }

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
    var showBigWinOverlay by remember { mutableStateOf(false) }
    var bigWinAmount by remember { mutableLongStateOf(0L) }
    var bigWinTriggerId by remember { mutableIntStateOf(0) }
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

    fun playClickSound() {
        scope.launch {
            audioController.playButtonClick(BUTTON_CLICK_SOUND_URL)
        }
    }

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

    fun triggerSpin(fromButtonClick: Boolean = false) {
        if (isSpinning) return
        if (fromButtonClick) {
            playClickSound()
        }
        if (balance < currentBet) {
            isAutoOn = false
            return
        }

        scope.launch {
            isSpinning = true
            lastWinAmount = 0L
            showBigWinOverlay = false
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

                // Big Win celebration when win >= 2,000 (2K, 3K, or more) + play Big Win sound strictly ONCE
                if (evaluation.totalWin >= 2_000L) {
                    bigWinAmount = evaluation.totalWin
                    bigWinTriggerId += 1
                    showBigWinOverlay = true
                    launch {
                        audioController.playBigWinOnce(BIG_WIN_SOUND_URL)
                    }
                }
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

    LaunchedEffect(isAutoOn, isSpinning, showBigWinOverlay) {
        if (isAutoOn && !isSpinning && !showBigWinOverlay) {
            delay(850)
            if (isAutoOn && !isSpinning && !showBigWinOverlay) {
                if (balance >= currentBet) {
                    triggerSpin(fromButtonClick = false)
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
            // 1. Slot Machine Frame + Cream Reels + Grand Jackpot Counter (exact original image aspect ratio, never squished or cropped)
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
                            onClick = { triggerSpin(fromButtonClick = true) }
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
                onDecreaseBet = {
                    if (betIndex > 0 && !isSpinning) {
                        playClickSound()
                        betIndex -= 1
                    }
                },
                onIncreaseBet = {
                    if (betIndex < BetSteps.lastIndex && !isSpinning) {
                        playClickSound()
                        betIndex += 1
                    }
                },
                onToggleAuto = {
                    playClickSound()
                    isAutoOn = !isAutoOn
                },
                onSpin = { triggerSpin(fromButtonClick = true) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .zIndex(3f)
            )
        }

        // Standard Floating Win Pill Overlay (for wins below 2,000)
        if (lastWinAmount in 1L until 2_000L && !isSpinning) {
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

        // BIG WIN Celebration Overlay (for 2K, 3K or more — 3D BIG WIN + Real Crackers + Glossy Metallic Fountain $ Coins + Counter Banner)
        if (showBigWinOverlay && bigWinAmount >= 2_000L) {
            BigWinCelebrationOverlay(
                winAmount = bigWinAmount,
                triggerId = bigWinTriggerId,
                onDismiss = { showBigWinOverlay = false }
            )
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

private data class FlyingGoldCoin(
    val startXFrac: Float,
    val startYFrac: Float,
    val vx: Float,
    val vy: Float,
    val delaySec: Float,
    val radiusDp: Float,
    val spinSpeed: Float,
    val spinPhase: Float,
    val tiltDeg: Float,
    val tiltSpeed: Float
)

private data class CrackerSpark(
    val angleRad: Float,
    val speed: Float,
    val color: Color,
    val lengthFactor: Float,
    val lifeSec: Float,
    val hasCrackle: Boolean
)

private data class RealCrackerBurst(
    val centerXFrac: Float,
    val centerYFrac: Float,
    val startDelaySec: Float,
    val sparks: List<CrackerSpark>
)

private class MetallicDollarPaints {
    private val serifBold: Typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)

    val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = serifBold
        textAlign = Paint.Align.CENTER
        style = Paint.Style.FILL
        color = android.graphics.Color.argb(215, 92, 42, 0)
    }

    val bevelLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = serifBold
        textAlign = Paint.Align.CENTER
        style = Paint.Style.FILL
        color = android.graphics.Color.argb(245, 255, 252, 224)
    }

    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = serifBold
        textAlign = Paint.Align.CENTER
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        color = android.graphics.Color.argb(185, 134, 70, 2)
    }

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = serifBold
        textAlign = Paint.Align.CENTER
        style = Paint.Style.FILL
        color = android.graphics.Color.rgb(255, 222, 92)
    }
}

@Composable
private fun BigWinCelebrationOverlay(
    winAmount: Long,
    triggerId: Int,
    onDismiss: () -> Unit
) {
    var elapsedSec by remember(triggerId) { mutableFloatStateOf(0f) }

    val titleScale = remember(triggerId) { Animatable(0.25f) }
    val counterProgress = remember(triggerId) { Animatable(0f) }
    val coinPaints = remember { MetallicDollarPaints() }

    // All coins erupt upward from lower-center fountain (NO coins dropping from top)
    val coins = remember(triggerId) {
        val rng = Random(triggerId * 7919 + winAmount.toInt())
        List(36) {
            val sideSpread = rng.nextFloat() * 2f - 1f
            FlyingGoldCoin(
                startXFrac = 0.50f + sideSpread * 0.16f,
                startYFrac = 0.66f + rng.nextFloat() * 0.14f,
                vx = sideSpread * (290f + rng.nextFloat() * 340f),
                vy = -(520f + rng.nextFloat() * 440f),
                delaySec = rng.nextFloat() * 1.15f,
                radiusDp = 13.5f + rng.nextFloat() * 9.5f,
                spinSpeed = 5.2f + rng.nextFloat() * 6.0f,
                spinPhase = rng.nextFloat() * (2f * PI.toFloat()),
                tiltDeg = (rng.nextFloat() - 0.5f) * 50f,
                tiltSpeed = (rng.nextFloat() - 0.5f) * 105f
            )
        }
    }

    val crackerBursts = remember(triggerId) {
        val rng = Random(triggerId * 3571 + 42)
        val paletteSets = listOf(
            listOf(Color(0xFFFFF7D6), Color(0xFFFFD86B), Color(0xFFFFA938)),
            listOf(Color(0xFFFFFFFF), Color(0xFFFFE599), Color(0xFFFF8A4C)),
            listOf(Color(0xFFFFF4CC), Color(0xFFFFCC4D), Color(0xFFFFE8A3)),
            listOf(Color(0xFFFFFFFF), Color(0xFFFFD166), Color(0xFFFFB5D8)),
            listOf(Color(0xFFFFF8DC), Color(0xFFFFC93C), Color(0xFFFF7F3F))
        )
        val origins = listOf(
            Triple(0.24f, 0.20f, 0.04f),
            Triple(0.76f, 0.18f, 0.24f),
            Triple(0.50f, 0.14f, 0.48f),
            Triple(0.18f, 0.34f, 0.85f),
            Triple(0.82f, 0.32f, 1.12f),
            Triple(0.36f, 0.22f, 1.55f),
            Triple(0.66f, 0.22f, 1.92f),
            Triple(0.50f, 0.26f, 2.35f)
        )
        origins.mapIndexed { idx, (cx, cy, delayStart) ->
            val colors = paletteSets[idx % paletteSets.size]
            val sparkCount = 46
            val sparks = List(sparkCount) { s ->
                val baseAngle = (s.toFloat() / sparkCount) * (2f * PI.toFloat())
                val jitterAngle = baseAngle + (rng.nextFloat() - 0.5f) * 0.14f
                val isOuterRing = s % 3 != 0
                RealCrackerBurstSpark(
                    angleRad = jitterAngle,
                    speed = if (isOuterRing) 190f + rng.nextFloat() * 195f else 90f + rng.nextFloat() * 115f,
                    color = colors[rng.nextInt(colors.size)],
                    lengthFactor = 0.055f + rng.nextFloat() * 0.045f,
                    lifeSec = 0.82f + rng.nextFloat() * 0.48f,
                    hasCrackle = rng.nextFloat() < 0.35f
                )
            }
            RealCrackerBurst(cx, cy, delayStart, sparks)
        }
    }

    LaunchedEffect(triggerId) {
        launch {
            titleScale.snapTo(0.25f)
            titleScale.animateTo(
                targetValue = 1.12f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
            titleScale.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
            )
        }
        launch {
            counterProgress.snapTo(0f)
            counterProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1_450, easing = FastOutSlowInEasing)
            )
        }
        launch {
            var startNanos = 0L
            while (elapsedSec < 4.1f) {
                withFrameNanos { frameNanos ->
                    if (startNanos == 0L) startNanos = frameNanos
                    elapsedSec = (frameNanos - startNanos) / 1_000_000_000f
                }
            }
            onDismiss()
        }
    }

    val displayedWin = (winAmount * counterProgress.value).roundToLong().coerceAtMost(winAmount)
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.34f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .zIndex(18f)
    ) {
        // Layer 1: Real Physics Firework / Cracker Bursts (behind BIG WIN text)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val gravity = 260f

            crackerBursts.forEach { burst ->
                val t = elapsedSec - burst.startDelaySec
                if (t < 0f || t > 1.55f) return@forEach

                val origin = Offset(w * burst.centerXFrac, h * burst.centerYFrac)

                // Initial hot flash core right as cracker pops
                if (t < 0.14f) {
                    val flashAlpha = (1f - t / 0.14f).coerceIn(0f, 1f)
                    val flashR = (14.dp.toPx() + t * 220f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = flashAlpha * 0.95f),
                                Color(0xFFFFE58F).copy(alpha = flashAlpha * 0.55f),
                                Color.Transparent
                            ),
                            center = origin,
                            radius = flashR
                        ),
                        radius = flashR,
                        center = origin
                    )
                }

                // Expanding smoke/light halo
                if (t < 0.45f) {
                    val glowAlpha = ((1f - t / 0.45f) * 0.28f).coerceIn(0f, 0.28f)
                    val glowR = 46.dp.toPx() + t * 140f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFD873).copy(alpha = glowAlpha),
                                Color.Transparent
                            ),
                            center = origin,
                            radius = glowR
                        ),
                        radius = glowR,
                        center = origin
                    )
                }

                // Real ballistic spark streaks with air drag + gravity droop
                burst.sparks.forEach { sp ->
                    if (t > sp.lifeSec) return@forEach
                    val norm = (t / sp.lifeSec).coerceIn(0f, 1f)
                    val drag = 2.35f

                    fun posAt(time: Float): Offset {
                        val safeT = time.coerceAtLeast(0f)
                        val distFactor = (1f - exp(-drag * safeT)) / drag
                        val dx = cos(sp.angleRad) * sp.speed * distFactor * density.density * 0.52f
                        val dy = (sin(sp.angleRad) * sp.speed * distFactor + 0.5f * gravity * safeT * safeT) *
                            density.density * 0.52f
                        return Offset(origin.x + dx, origin.y + dy)
                    }

                    val head = posAt(t)
                    val tail = posAt(t - sp.lengthFactor)
                    val flicker = if (sp.hasCrackle && norm > 0.58f) {
                        if (((t * 36f).toInt() % 2) == 0) 1f else 0.18f
                    } else {
                        1f
                    }
                    val alpha = ((1f - norm * norm) * flicker).coerceIn(0f, 1f)
                    if (alpha <= 0.02f) return@forEach

                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                sp.color.copy(alpha = alpha * 0.85f),
                                Color.White.copy(alpha = alpha)
                            ),
                            start = tail,
                            end = head
                        ),
                        start = tail,
                        end = head,
                        strokeWidth = (2.4f - norm * 1.3f).coerceAtLeast(0.8f).dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    drawCircle(
                        color = Color.White.copy(alpha = alpha),
                        radius = (1.6f - norm * 0.8f).coerceAtLeast(0.6f).dp.toPx(),
                        center = head
                    )
                }
            }
        }

        // Layer 2: Bold 3D Metallic Gold "BIG WIN" Banner (matching reference screenshot)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp)
                .fillMaxWidth()
                .height(84.dp)
                .scale(titleScale.value),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val text = "BIG WIN"
                val textSizePx = (w * 0.165f).coerceIn(44.dp.toPx(), 68.dp.toPx())

                val baseTypeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                val cx = w / 2f
                val baselineY = h * 0.72f

                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x88FFD95A),
                            Color(0x33FF9800),
                            Color.Transparent
                        ),
                        center = Offset(cx, h * 0.50f),
                        radius = w * 0.45f
                    ),
                    topLeft = Offset(w * 0.05f, 0f),
                    size = Size(w * 0.90f, h)
                )

                val nativeCanvas = drawContext.canvas.nativeCanvas

                val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = baseTypeface
                    textSize = textSizePx
                    textAlign = Paint.Align.CENTER
                    letterSpacing = 0.04f
                    style = Paint.Style.FILL_AND_STROKE
                    strokeWidth = textSizePx * 0.22f
                    strokeJoin = Paint.Join.ROUND
                    color = android.graphics.Color.argb(190, 42, 16, 4)
                }
                nativeCanvas.drawText(text, cx, baselineY + 5.dp.toPx(), shadowPaint)

                val outerStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = baseTypeface
                    textSize = textSizePx
                    textAlign = Paint.Align.CENTER
                    letterSpacing = 0.04f
                    style = Paint.Style.STROKE
                    strokeWidth = textSizePx * 0.18f
                    strokeJoin = Paint.Join.ROUND
                    strokeCap = Paint.Cap.ROUND
                    color = android.graphics.Color.rgb(92, 42, 8)
                }
                nativeCanvas.drawText(text, cx, baselineY, outerStrokePaint)

                val midStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = baseTypeface
                    textSize = textSizePx
                    textAlign = Paint.Align.CENTER
                    letterSpacing = 0.04f
                    style = Paint.Style.STROKE
                    strokeWidth = textSizePx * 0.09f
                    strokeJoin = Paint.Join.ROUND
                    color = android.graphics.Color.rgb(212, 132, 18)
                }
                nativeCanvas.drawText(text, cx, baselineY, midStrokePaint)

                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = baseTypeface
                    textSize = textSizePx
                    textAlign = Paint.Align.CENTER
                    letterSpacing = 0.04f
                    style = Paint.Style.FILL
                    shader = LinearGradient(
                        0f,
                        baselineY - textSizePx * 0.85f,
                        0f,
                        baselineY + textSizePx * 0.08f,
                        intArrayOf(
                            android.graphics.Color.rgb(255, 252, 220),
                            android.graphics.Color.rgb(255, 224, 102),
                            android.graphics.Color.rgb(255, 186, 36),
                            android.graphics.Color.rgb(224, 134, 12),
                            android.graphics.Color.rgb(255, 215, 86)
                        ),
                        floatArrayOf(0f, 0.28f, 0.56f, 0.80f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                nativeCanvas.drawText(text, cx, baselineY, fillPaint)
            }
        }

        // Layer 3: Real Glossy 3D Metallic Golden "$" Coins erupting upward from center fountain
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val coinGravity = 1_120f

            coins.forEach { coin ->
                val t = elapsedSec - coin.delaySec
                if (t < 0f) return@forEach

                val px = w * coin.startXFrac + coin.vx * t * density.density * 0.36f
                val py = h * coin.startYFrac + (coin.vy * t + 0.5f * coinGravity * t * t) * density.density * 0.36f

                val radiusPx = coin.radiusDp.dp.toPx()
                if (py > h + radiusPx * 2f || px < -radiusPx * 2f || px > w + radiusPx * 2f) {
                    return@forEach
                }

                val flipScaleX = cos(coin.spinPhase + t * coin.spinSpeed).let { v ->
                    if (abs(v) < 0.14f) if (v >= 0f) 0.14f else -0.14f else v
                }
                val rotDeg = coin.tiltDeg + t * coin.tiltSpeed

                drawRealisticGoldDollarCoin(
                    center = Offset(px, py),
                    radius = radiusPx,
                    flipScaleX = flipScaleX,
                    rotationDeg = rotDeg,
                    paints = coinPaints
                )
            }
        }

        // Layer 4: Bottom Navy-Blue Gold-Framed Win Counter Banner (uses user's own Coins image icon)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 78.dp)
                .fillMaxWidth(0.72f)
                .height(62.dp)
                .shadow(elevation = 12.dp, shape = RoundedCornerShape(10.dp))
                .zIndex(5f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val outerCorner = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                val innerInset = 3.5.dp.toPx()
                val innerCorner = CornerRadius(7.dp.toPx(), 7.dp.toPx())

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.00f to Color(0xFFFFF4B8),
                        0.28f to Color(0xFFFFCA3A),
                        0.60f to Color(0xFFC87F0E),
                        0.85f to Color(0xFFFFD864),
                        1.00f to Color(0xFF9E5A06)
                    ),
                    cornerRadius = outerCorner
                )

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.00f to Color(0xFF28558F),
                        0.32f to Color(0xFF173666),
                        0.72f to Color(0xFF0E2347),
                        1.00f to Color(0xFF1A3A6E)
                    ),
                    topLeft = Offset(innerInset, innerInset),
                    size = Size(w - innerInset * 2f, h - innerInset * 2f),
                    cornerRadius = innerCorner
                )

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.22f), Color.Transparent)
                    ),
                    topLeft = Offset(innerInset, innerInset),
                    size = Size(w - innerInset * 2f, (h - innerInset * 2f) * 0.45f),
                    cornerRadius = innerCorner
                )

                drawRoundRect(
                    color = Color(0xAAFFE48A),
                    topLeft = Offset(innerInset, innerInset),
                    size = Size(w - innerInset * 2f, h - innerInset * 2f),
                    cornerRadius = innerCorner,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                RemoteImage(
                    url = BALANCE_COIN_ICON_URL,
                    contentDescription = "Coins Icon",
                    modifier = Modifier.size(32.dp),
                    contentScale = ContentScale.Fit,
                    placeholderColor = Color.Transparent
                )

                Text(
                    text = formatWithCommas(displayedWin),
                    style = TextStyle(
                        color = Color(0xFFF7FAFF),
                        fontSize = 31.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp,
                        shadow = Shadow(
                            color = Color(0xD9051228),
                            offset = Offset(0f, 3f),
                            blurRadius = 6f
                        )
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

private fun RealCrackerBurstSpark(
    angleRad: Float,
    speed: Float,
    color: Color,
    lengthFactor: Float,
    lifeSec: Float,
    hasCrackle: Boolean
): CrackerSpark = CrackerSpark(angleRad, speed, color, lengthFactor, lifeSec, hasCrackle)

// Authentic Glossy 3D Minted Metallic Gold "$" Coin
private fun DrawScope.drawRealisticGoldDollarCoin(
    center: Offset,
    radius: Float,
    flipScaleX: Float,
    rotationDeg: Float,
    paints: MetallicDollarPaints
) {
    withTransform({
        translate(left = center.x, top = center.y)
        rotate(degrees = rotationDeg, pivot = Offset.Zero)
    }) {
        val absFlip = abs(flipScaleX).coerceIn(0.14f, 1f)
        val thicknessPx = (1f - absFlip) * radius * 0.36f + radius * 0.09f
        val edgeShiftX = if (flipScaleX >= 0f) -thicknessPx else thicknessPx
        val sheenOffset = flipScaleX * radius * 0.42f

        // 1. Real 3D Milled Cylinder Edge (back face + connecting metal band + reeded ridges)
        val edgeLeft = minOf(0f, edgeShiftX)
        val edgeWidth = abs(edgeShiftX)
        drawRect(
            brush = Brush.verticalGradient(
                0.00f to Color(0xFF7C4602),
                0.22f to Color(0xFFE0A42A),
                0.45f to Color(0xFFFFF0A8),
                0.68f to Color(0xFF9E5B05),
                0.88f to Color(0xFF5D3100),
                1.00f to Color(0xFFA86A0E),
                startY = -radius,
                endY = radius
            ),
            topLeft = Offset(edgeLeft, -radius),
            size = Size(edgeWidth, radius * 2f)
        )

        withTransform({
            translate(left = edgeShiftX, top = 0f)
            scale(scaleX = absFlip, scaleY = 1f, pivot = Offset.Zero)
        }) {
            drawCircle(
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFF6B3900),
                    0.35f to Color(0xFFD6951E),
                    0.65f to Color(0xFF8B4E02),
                    1.00f to Color(0xFF4F2700),
                    startY = -radius,
                    endY = radius
                ),
                radius = radius,
                center = Offset.Zero
            )
        }

        // Subtle milled edge reeding marks visible on coin thickness
        if (edgeWidth > 1.5f) {
            val ridgeCount = 7
            for (rIdx in 1..ridgeCount) {
                val ry = -radius * 0.78f + (rIdx.toFloat() / (ridgeCount + 1)) * (radius * 1.56f)
                drawLine(
                    color = if (rIdx % 2 == 0) Color(0x70FFF6C8) else Color(0x804A2400),
                    start = Offset(edgeLeft, ry),
                    end = Offset(edgeLeft + edgeWidth, ry),
                    strokeWidth = (radius * 0.055f).coerceAtLeast(0.8f)
                )
            }
        }

        // 2. Front Polished Metallic Coin Face
        withTransform({
            scale(scaleX = absFlip, scaleY = 1f, pivot = Offset.Zero)
        }) {
            // Outer machined 24K gold bevel rim (dynamic anisotropic metallic gradient)
            drawCircle(
                brush = Brush.linearGradient(
                    0.00f to Color(0xFFFFFDE6),
                    0.20f to Color(0xFFFFD84D),
                    0.46f to Color(0xFFA66004),
                    0.72f to Color(0xFFFFE574),
                    0.90f to Color(0xFF8C4C02),
                    1.00f to Color(0xFFFFF2AE),
                    start = Offset(-radius + sheenOffset, -radius),
                    end = Offset(radius + sheenOffset, radius)
                ),
                radius = radius,
                center = Offset.Zero
            )

            // Crisp dark metallic outer contour for realism
            drawCircle(
                color = Color(0xCC613200),
                radius = radius - radius * 0.025f,
                center = Offset.Zero,
                style = Stroke(width = radius * 0.05f)
            )

            // Raised rim specular catchlight (top-left) + shadow bevel (bottom-right)
            drawArc(
                color = Color(0xEEFFFDE8),
                startAngle = 195f,
                sweepAngle = 105f,
                useCenter = false,
                topLeft = Offset(-radius * 0.93f, -radius * 0.93f),
                size = Size(radius * 1.86f, radius * 1.86f),
                style = Stroke(width = radius * 0.06f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xAA6A3700),
                startAngle = 15f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(-radius * 0.93f, -radius * 0.93f),
                size = Size(radius * 1.86f, radius * 1.86f),
                style = Stroke(width = radius * 0.055f, cap = StrokeCap.Round)
            )

            // Inner stamped recessed gold medallion surface
            drawCircle(
                brush = Brush.linearGradient(
                    0.00f to Color(0xFFB36B06),
                    0.24f to Color(0xFFF6C230),
                    0.48f to Color(0xFFFFF7BF),
                    0.70f to Color(0xFFD98B0A),
                    1.00f to Color(0xFF8F4F03),
                    start = Offset(-radius * 0.85f + sheenOffset * 0.7f, -radius * 0.85f),
                    end = Offset(radius * 0.85f + sheenOffset * 0.7f, radius * 0.85f)
                ),
                radius = radius * 0.79f,
                center = Offset.Zero
            )

            // Recessed inner ring groove (dark inner shadow + sharp bright inner lip)
            drawCircle(
                color = Color(0xCC753B00),
                radius = radius * 0.79f,
                center = Offset.Zero,
                style = Stroke(width = radius * 0.075f)
            )
            drawCircle(
                color = Color(0xCCFFF9CF),
                radius = radius * 0.735f,
                center = Offset.Zero,
                style = Stroke(width = radius * 0.035f)
            )

            // Sweeping glossy mirror reflection across the metal face
            drawOval(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.56f),
                        Color(0x66FFF6C2),
                        Color.Transparent
                    ),
                    start = Offset(-radius * 0.75f + sheenOffset * 0.8f, -radius * 0.75f),
                    end = Offset(radius * 0.55f + sheenOffset * 0.8f, radius * 0.25f)
                ),
                topLeft = Offset(-radius * 0.68f, -radius * 0.72f),
                size = Size(radius * 1.36f, radius * 0.86f)
            )

            // Die-struck 3D embossed bold serif "$" stamp
            val dollarTextSize = radius * 1.16f
            paints.shadowPaint.textSize = dollarTextSize
            paints.bevelLightPaint.textSize = dollarTextSize
            paints.strokePaint.textSize = dollarTextSize
            paints.strokePaint.strokeWidth = (radius * 0.06f).coerceAtLeast(1f)
            paints.fillPaint.textSize = dollarTextSize

            val fm = paints.fillPaint.fontMetrics
            val baselineY = -(fm.ascent + fm.descent) / 2f
            val nc = drawContext.canvas.nativeCanvas

            // Bottom-right dark bronze cast shadow
            nc.drawText("$", radius * 0.055f, baselineY + radius * 0.065f, paints.shadowPaint)
            // Top-left bright metallic bevel highlight
            nc.drawText("$", -radius * 0.032f, baselineY - radius * 0.032f, paints.bevelLightPaint)
            // Crisp dark gold edge contour + polished gold fill
            nc.drawText("$", 0f, baselineY, paints.strokePaint)
            nc.drawText("$", 0f, baselineY, paints.fillPaint)

            // Crisp specular glint sparkle on upper-left rim when coin catches light
            if (absFlip > 0.58f) {
                val glintAlpha = ((absFlip - 0.58f) / 0.42f * 0.85f).coerceIn(0f, 0.85f)
                val glintPos = Offset(-radius * 0.46f, -radius * 0.52f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = glintAlpha),
                            Color(0xFFFFF4B8).copy(alpha = glintAlpha * 0.45f),
                            Color.Transparent
                        ),
                        center = glintPos,
                        radius = radius * 0.28f
                    ),
                    radius = radius * 0.28f,
                    center = glintPos
                )
            }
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
    var frameBitmap by remember { mutableStateOf(RemoteBitmapCache.map[MACHINE_FRAME_URL]) }

    LaunchedEffect(MACHINE_FRAME_URL) {
        if (frameBitmap == null) {
            frameBitmap = RemoteBitmapCache.load(MACHINE_FRAME_URL)
        }
    }

    val imageAspectRatio = frameBitmap?.let { bmp ->
        if (bmp.height > 0) bmp.width.toFloat() / bmp.height.toFloat() else null
    } ?: 1f

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter
    ) {
        val frameWidth = maxWidth
        // Exact original image height based on natural aspect ratio (no squishing; overflows top cleanly without cropping)
        val frameHeight = frameWidth / imageAspectRatio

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
                contentScale = ContentScale.Fit,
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

            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent)
                ),
                topLeft = Offset(w * 0.16f, h * 0.08f),
                size = Size(w * 0.68f, h * 0.36f)
            )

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

// Clean RULES Modal (no left/right corner shining, no bottom diamond, no outer glow)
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

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val radius = 18.dp.toPx()

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0.00f to Color(0xFF33060F),
                        0.26f to Color(0xFF1F0309),
                        1.00f to Color(0xFF130105)
                    ),
                    cornerRadius = CornerRadius(radius, radius)
                )

                drawRoundRect(
                    color = Color(0xFFD59B4E),
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                    cornerRadius = CornerRadius(radius, radius),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.5.dp)
                    .clip(RoundedCornerShape(17.dp))
            ) {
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

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.2.dp)
                        .background(Color(0xFFD59B4E))
                )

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
