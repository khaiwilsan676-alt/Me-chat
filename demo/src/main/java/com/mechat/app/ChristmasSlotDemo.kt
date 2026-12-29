package com.mechat.app

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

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

private const val CHRISTMAS_BIG_WIN_IMAGE_URL =
    "${CHRISTMAS_SLOT_BASE_URL}IMG_20261229_152820.png"

private const val CHRISTMAS_DIAMOND_IMAGE_URL =
    "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_221943.png"

private const val CHRISTMAS_WALLET_COIN_ICON_URL =
    "https://raw.githubusercontent.com/khaiwilsan676-alt/Khai-dev/main/public/file_00000000e56882119c217d508b6733dc.png"

private const val CHRISTMAS_BGM_URL =
    "${CHRISTMAS_SLOT_BASE_URL}VID_20261228_103613_062_bsl.mp4"

private const val CHRISTMAS_CLICK_SOUND_URL =
    "${CHRISTMAS_SLOT_BASE_URL}VID_20261228_043701_228_bsl.mp4"

private const val CHRISTMAS_WIN_SOUND_URL =
    "${CHRISTMAS_SLOT_BASE_URL}VID_20261229_162754.mp4"

private const val CHRISTMAS_BIG_WIN_SOUND_URL =
    "${CHRISTMAS_SLOT_BASE_URL}VID_20261228_043544_145_bsl.mp4"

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

private data class ChristmasWinLine(
    val lineNumber: Int,
    val points: List<Pair<Int, Int>>,
    val winningCells: Set<Pair<Int, Int>>,
    val color: Color
)

private data class CsVolcanoParticle(
    val label: String,
    val imageUrl: String,
    val phaseOffsetSec: Float,
    val cycleDurationSec: Float,
    val vxPerSec: Float,
    val vyPerSec: Float,
    val gravityPerSec2: Float,
    val rotSpeedDegPerSec: Float,
    val baseRotDeg: Float,
    val sizeDp: Float
)

private val ChristmasSlotSymbols = listOf(
    ChristmasSlotSymbol("Car", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_221815.png", "2.5K", "1K", "500"),
    ChristmasSlotSymbol("Money", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_221924.png", "2K", "900", "400"),
    ChristmasSlotSymbol("Diamond", CHRISTMAS_DIAMOND_IMAGE_URL, "1.8K", "800", "300"),
    ChristmasSlotSymbol("Lip", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222018.png", "1.6K", "600", "200"),
    ChristmasSlotSymbol("Watch", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222106.png", "1.4K", "500", "150"),
    ChristmasSlotSymbol("BeerBottle", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222130.png", "1.2K", "400", "100"),
    ChristmasSlotSymbol("K", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222157.png", "800", "300", "80"),
    ChristmasSlotSymbol("Q", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222217.png", "600", "200", "60"),
    ChristmasSlotSymbol("J", "${CHRISTMAS_SLOT_BASE_URL}IMG_20261228_222246.png", "400", "100", "40")
)

private val ChristmasPaylinePaths: List<Pair<Int, List<Pair<Int, Int>>>> = listOf(
    1 to listOf(1 to 0, 1 to 1, 1 to 2, 1 to 3, 1 to 4),
    2 to listOf(0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4),
    3 to listOf(2 to 0, 2 to 1, 2 to 2, 2 to 3, 2 to 4),
    4 to listOf(0 to 0, 1 to 1, 2 to 2, 1 to 3, 0 to 4),
    5 to listOf(2 to 0, 1 to 1, 0 to 2, 1 to 3, 2 to 4),
    6 to listOf(1 to 0, 0 to 1, 0 to 2, 0 to 3, 1 to 4),
    7 to listOf(1 to 0, 2 to 1, 2 to 2, 2 to 3, 1 to 4),
    8 to listOf(0 to 0, 0 to 1, 1 to 2, 2 to 3, 2 to 4),
    9 to listOf(2 to 0, 2 to 1, 1 to 2, 0 to 3, 0 to 4)
)

private val ChristmasPaylines: List<Pair<Int, Set<Pair<Int, Int>>>> =
    ChristmasPaylinePaths.map { (num, coords) -> num to coords.toSet() }

// Win line colors strictly: Green, Orange, Golden, Red, White, Pink
private val ChristmasWinLineColors = listOf(
    Color(0xFF2BFF4B), // Green
    Color(0xFFFF8C1A), // Orange
    Color(0xFFFFD53D), // Golden
    Color(0xFFFF2B3A), // Red
    Color(0xFFFFFFFF), // White
    Color(0xFFFF4DA6)  // Pink
)

private object ChristmasAudioCache {
    private val map = ConcurrentHashMap<String, File>()

    suspend fun load(context: Context, url: String): File? {
        map[url]?.takeIf { it.exists() && it.length() > 0L }?.let { return it }
        val file = withContext(Dispatchers.IO) {
            runCatching {
                val cacheDir = File(context.cacheDir, "christmas_slot_audio").apply { mkdirs() }
                val fileName = "${url.hashCode().toUInt()}.mp4"
                val targetFile = File(cacheDir, fileName)
                if (targetFile.exists() && targetFile.length() > 0L) {
                    return@runCatching targetFile
                }
                val tempFile = File(cacheDir, "$fileName.tmp")
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 20_000
                    doInput = true
                }
                try {
                    conn.inputStream.use { input ->
                        tempFile.outputStream().use { output -> input.copyTo(output) }
                    }
                    if (tempFile.length() > 0L) {
                        tempFile.renameTo(targetFile)
                        targetFile
                    } else {
                        tempFile.delete()
                        null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        }
        if (file != null) map[url] = file
        return file
    }
}

private class ChristmasAudioController(private val context: Context) {
    private val audioLock = Any()
    private var bgmPlayer: MediaPlayer? = null
    private var clickPlayer: MediaPlayer? = null
    private var clickSourcePath: String? = null
    private var winPlayer: MediaPlayer? = null
    private var winSourcePath: String? = null
    private var bigWinPlayer: MediaPlayer? = null
    private var bigWinSourcePath: String? = null

    @Volatile
    private var muted: Boolean = false

    @Volatile
    private var released: Boolean = false

    private fun bgmAttrs(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

    private fun sfxAttrs(): AudioAttributes =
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
            runCatching { clickPlayer?.setVolume(sfxVol, sfxVol) }
            runCatching { winPlayer?.setVolume(sfxVol, sfxVol) }
            runCatching { bigWinPlayer?.setVolume(sfxVol, sfxVol) }
        }
    }

    suspend fun startLoopingBgmAndPrepareSfx(
        bgmUrl: String,
        clickUrl: String,
        winUrl: String,
        bigWinUrl: String
    ) {
        if (released) return
        val bgmFile = ChristmasAudioCache.load(context, bgmUrl)
        val clickFile = ChristmasAudioCache.load(context, clickUrl)
        val winFile = ChristmasAudioCache.load(context, winUrl)
        val bigWinFile = ChristmasAudioCache.load(context, bigWinUrl)

        withContext(Dispatchers.IO) {
            if (released) return@withContext
            if (bgmFile != null) {
                runCatching {
                    val player = MediaPlayer().apply {
                        setAudioAttributes(bgmAttrs())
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
            if (clickFile != null) {
                runCatching {
                    val prepared = MediaPlayer().apply {
                        setAudioAttributes(sfxAttrs())
                        setDataSource(clickFile.absolutePath)
                        isLooping = false
                        val v = if (muted) 0f else 1.0f
                        setVolume(v, v)
                        prepare()
                    }
                    synchronized(audioLock) {
                        if (released) {
                            prepared.release()
                        } else {
                            clickPlayer?.runCatching {
                                if (isPlaying) stop()
                                release()
                            }
                            clickPlayer = prepared
                            clickSourcePath = clickFile.absolutePath
                        }
                    }
                }
            }
            if (winFile != null) {
                runCatching {
                    val prepared = MediaPlayer().apply {
                        setAudioAttributes(sfxAttrs())
                        setDataSource(winFile.absolutePath)
                        isLooping = false
                        val v = if (muted) 0f else 1.0f
                        setVolume(v, v)
                        prepare()
                    }
                    synchronized(audioLock) {
                        if (released) {
                            prepared.release()
                        } else {
                            winPlayer?.runCatching {
                                if (isPlaying) stop()
                                release()
                            }
                            winPlayer = prepared
                            winSourcePath = winFile.absolutePath
                        }
                    }
                }
            }
            if (bigWinFile != null) {
                runCatching {
                    val prepared = MediaPlayer().apply {
                        setAudioAttributes(sfxAttrs())
                        setDataSource(bigWinFile.absolutePath)
                        isLooping = false
                        val v = if (muted) 0f else 1.0f
                        setVolume(v, v)
                        prepare()
                    }
                    synchronized(audioLock) {
                        if (released) {
                            prepared.release()
                        } else {
                            bigWinPlayer?.runCatching {
                                if (isPlaying) stop()
                                release()
                            }
                            bigWinPlayer = prepared
                            bigWinSourcePath = bigWinFile.absolutePath
                        }
                    }
                }
            }
        }
    }

    suspend fun playClick(url: String) {
        if (released || muted) return
        val file = ChristmasAudioCache.load(context, url) ?: return
        withContext(Dispatchers.IO) {
            if (released || muted) return@withContext
            synchronized(audioLock) {
                if (released || muted) return@synchronized
                val existing = clickPlayer
                val reused = if (existing != null && clickSourcePath == file.absolutePath) {
                    runCatching {
                        existing.setVolume(1.0f, 1.0f)
                        existing.seekTo(0)
                        if (!existing.isPlaying) existing.start()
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
                            setAudioAttributes(sfxAttrs())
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

    suspend fun playWinOnce(url: String) {
        if (released || muted) return
        val file = ChristmasAudioCache.load(context, url) ?: return
        withContext(Dispatchers.IO) {
            if (released || muted) return@withContext
            synchronized(audioLock) {
                if (released || muted) return@synchronized
                val existing = winPlayer
                val reused = if (existing != null && winSourcePath == file.absolutePath) {
                    runCatching {
                        existing.isLooping = false
                        existing.setVolume(1.0f, 1.0f)
                        existing.seekTo(0)
                        if (!existing.isPlaying) existing.start()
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
                    winPlayer = null
                    winSourcePath = null
                    runCatching {
                        val player = MediaPlayer().apply {
                            setAudioAttributes(sfxAttrs())
                            setDataSource(file.absolutePath)
                            isLooping = false
                            setVolume(1.0f, 1.0f)
                            prepare()
                            start()
                        }
                        if (released) {
                            player.release()
                        } else {
                            winPlayer = player
                            winSourcePath = file.absolutePath
                        }
                    }
                }
            }
        }
    }

    fun stopWin() {
        synchronized(audioLock) {
            runCatching {
                winPlayer?.let { mp ->
                    if (mp.isPlaying) mp.pause()
                    mp.seekTo(0)
                }
            }
        }
    }

    suspend fun playBigWinOnce(url: String) {
        if (released || muted) return
        val file = ChristmasAudioCache.load(context, url) ?: return
        withContext(Dispatchers.IO) {
            if (released || muted) return@withContext
            synchronized(audioLock) {
                if (released || muted) return@synchronized
                val existing = bigWinPlayer
                val reused = if (existing != null && bigWinSourcePath == file.absolutePath) {
                    runCatching {
                        existing.isLooping = false
                        existing.setVolume(1.0f, 1.0f)
                        existing.seekTo(0)
                        if (!existing.isPlaying) existing.start()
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
                    bigWinPlayer = null
                    bigWinSourcePath = null
                    runCatching {
                        val player = MediaPlayer().apply {
                            setAudioAttributes(sfxAttrs())
                            setDataSource(file.absolutePath)
                            isLooping = false
                            setVolume(1.0f, 1.0f)
                            prepare()
                            start()
                        }
                        if (released) {
                            player.release()
                        } else {
                            bigWinPlayer = player
                            bigWinSourcePath = file.absolutePath
                        }
                    }
                }
            }
        }
    }

    fun stopBigWin() {
        synchronized(audioLock) {
            runCatching {
                bigWinPlayer?.let { mp ->
                    if (mp.isPlaying) mp.pause()
                    mp.seekTo(0)
                }
            }
        }
    }

    fun releaseAll() {
        released = true
        synchronized(audioLock) {
            listOf(bgmPlayer, clickPlayer, winPlayer, bigWinPlayer).forEach { mp ->
                mp?.runCatching {
                    if (isPlaying) stop()
                    release()
                }
            }
            bgmPlayer = null
            clickPlayer = null
            clickSourcePath = null
            winPlayer = null
            winSourcePath = null
            bigWinPlayer = null
            bigWinSourcePath = null
        }
    }
}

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
        Locale.US,
        "%02d-%02d %02d:%02d",
        c.get(Calendar.MONTH) + 1,
        c.get(Calendar.DAY_OF_MONTH),
        c.get(Calendar.HOUR_OF_DAY),
        c.get(Calendar.MINUTE)
    )
}

private fun formatWalletBalance(value: Int): String =
    String.format(Locale.US, "%,d", value)

private fun formatJackpotNumber(value: Long): String =
    String.format(Locale.US, "%,d", value)

@Composable
private fun CsNeonJackpotText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    val outerPinkStrokePx = (fontSizePx * 0.24f).coerceAtLeast(3.4f)
    val whiteStrokePx = (fontSizePx * 0.14f).coerceAtLeast(2.1f)

    val neonFillBrush = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFFFF72F5),
                0.50f to Color(0xFFF028EA),
                1.00f to Color(0xFFD60AE0)
            )
        )
    }

    Box(
        modifier = modifier.padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.6.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                color = Color(0xFFE014F0),
                drawStyle = Stroke(
                    width = outerPinkStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                ),
                shadow = Shadow(
                    color = Color(0xFFFF1CF7).copy(alpha = 0.95f),
                    offset = Offset.Zero,
                    blurRadius = fontSizePx * 0.65f
                )
            )
        )

        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.6.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                color = Color.White,
                drawStyle = Stroke(
                    width = whiteStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                ),
                shadow = Shadow(
                    color = Color(0xFFFF4CF8).copy(alpha = 0.85f),
                    offset = Offset.Zero,
                    blurRadius = fontSizePx * 0.28f
                )
            )
        )

        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.6.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                brush = neonFillBrush
            )
        )
    }
}

@Composable
private fun CsSlotWin3DText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    val outerStrokePx = (fontSizePx * 0.24f).coerceAtLeast(3.5f)
    val innerStrokePx = (fontSizePx * 0.075f).coerceAtLeast(1.2f)
    val depthDp = (fontSize.value * 0.085f).dp
    val letterSpace = (fontSize.value * 0.02f).sp

    val faceBrush = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFFFFFF9E),
                0.28f to Color(0xFFFFF226),
                0.68f to Color(0xFFFFC107),
                1.00f to Color(0xFFFF8A00)
            )
        )
    }

    val outerPurpleBrush = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF4C22D8),
                0.45f to Color(0xFF6A16E0),
                1.00f to Color(0xFF9C12EC)
            )
        )
    }

    Box(
        modifier = modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = letterSpace,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.offset(y = depthDp),
            style = TextStyle(
                color = Color(0xFF830EE0),
                drawStyle = Stroke(
                    width = outerStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                ),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.78f),
                    offset = Offset(0f, fontSizePx * 0.08f),
                    blurRadius = fontSizePx * 0.14f
                )
            )
        )

        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = letterSpace,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.offset(y = depthDp * 0.55f),
            style = TextStyle(
                color = Color(0xFF6E12D6),
                drawStyle = Stroke(
                    width = outerStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
        )

        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = letterSpace,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                brush = outerPurpleBrush,
                drawStyle = Stroke(
                    width = outerStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
        )

        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = letterSpace,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                color = Color(0xFF2B0A7A),
                drawStyle = Stroke(
                    width = innerStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
        )

        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = letterSpace,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                brush = faceBrush
            )
        )
    }
}

@Composable
private fun CsBigWinGoldText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    val outerStrokePx = (fontSizePx * 0.11f).coerceAtLeast(2.6f)
    val rimStrokePx = (fontSizePx * 0.045f).coerceAtLeast(1.2f)
    val depthDp = (fontSize.value * 0.045f).dp

    val goldFaceBrush = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFFFFFCE0),
                0.22f to Color(0xFFFFF36B),
                0.44f to Color(0xFFFFCA1A),
                0.56f to Color(0xFFD98700),
                0.78f to Color(0xFFFFDA3D),
                1.00f to Color(0xFFFFA900)
            )
        )
    }

    val goldRimBrush = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFFFFF8B8),
                0.50f to Color(0xFFCC7A00),
                1.00f to Color(0xFF6E3500)
            )
        )
    }

    Box(
        modifier = modifier.padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.offset(y = depthDp),
            style = TextStyle(
                color = Color(0xFF421E00),
                drawStyle = Stroke(
                    width = outerStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                ),
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.88f),
                    offset = Offset(0f, fontSizePx * 0.08f),
                    blurRadius = fontSizePx * 0.16f
                )
            )
        )

        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                brush = goldRimBrush,
                drawStyle = Stroke(
                    width = rimStrokePx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
        )

        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                brush = goldFaceBrush
            )
        )
    }
}

@Composable
private fun CsBigWinOverlay(
    winAmount: Int,
    onDismiss: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "big_win_rays")
    val rayRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ray_angle"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val popScale = remember { Animatable(0.28f) }
    val countAnim = remember { Animatable(0f) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var bigWinRatio by remember { mutableFloatStateOf(1.25f) }

    LaunchedEffect(winAmount) {
        popScale.snapTo(0.28f)
        popScale.animateTo(
            targetValue = 1.10f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        )
        popScale.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(winAmount) {
        countAnim.snapTo(0f)
        countAnim.animateTo(
            targetValue = winAmount.toFloat(),
            animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(Unit) {
        val startNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            elapsedSec = (now - startNanos) / 1_000_000_000f
        }
    }

    // Sirf Coins aur Diamond volcano ki tarah Big Win image ke piche se bikhrenge
    val particles = remember(winAmount) {
        val rng = Random(winAmount.toLong() + 991L)
        val burstAssets = listOf(
            "Coin" to CHRISTMAS_WALLET_COIN_ICON_URL,
            "Diamond" to CHRISTMAS_DIAMOND_IMAGE_URL
        )
        List(28) { idx ->
            val (label, url) = burstAssets[idx % burstAssets.size]
            val spreadSign = if (idx % 2 == 0) 1f else -1f
            val vxMag = 0.18f + rng.nextFloat() * 0.72f
            CsVolcanoParticle(
                label = label,
                imageUrl = url,
                phaseOffsetSec = (idx * 0.11f) + rng.nextFloat() * 0.16f,
                cycleDurationSec = 1.65f + rng.nextFloat() * 0.75f,
                vxPerSec = spreadSign * vxMag,
                vyPerSec = -(0.95f + rng.nextFloat() * 0.65f),
                gravityPerSec2 = 1.65f + rng.nextFloat() * 0.45f,
                rotSpeedDegPerSec = (if (rng.nextBoolean()) 1f else -1f) * (120f + rng.nextFloat() * 210f),
                baseRotDeg = rng.nextFloat() * 360f,
                sizeDp = 32f + rng.nextFloat() * 16f
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(45f)
            .background(Color.Black.copy(alpha = 0.76f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val imgW = minOf(maxWidth * 0.92f, 370.dp, (maxHeight * 0.78f) * bigWinRatio)
        val imgH = imgW / bigWinRatio
        val imgWPx = with(density) { imgW.toPx() }
        val imgHPx = with(density) { imgH.toPx() }

        // 1) Compact Shining Rays — puri screen par nahi, bas Big Win image se thodi si badi
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = maxOf(imgWPx, imgHPx) * 0.62f

            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to Color(0xFFFFF49C).copy(alpha = 0.72f),
                        0.38f to Color(0xFFFFC107).copy(alpha = 0.40f),
                        0.75f to Color(0xFFFF8F00).copy(alpha = 0.12f),
                        1.00f to Color.Transparent
                    ),
                    center = center,
                    radius = maxR * 0.85f * glowPulse
                ),
                radius = maxR * 0.85f * glowPulse,
                center = center
            )

            val rayCount = 16
            val stepDeg = 360f / rayCount
            val halfRayDeg = stepDeg * 0.26f
            val rayBrush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to Color(0xFFFFF9C4).copy(alpha = 0.68f),
                    0.45f to Color(0xFFFFD54F).copy(alpha = 0.30f),
                    0.82f to Color(0xFFFFA000).copy(alpha = 0.08f),
                    1.00f to Color.Transparent
                ),
                center = center,
                radius = maxR
            )

            for (i in 0 until rayCount) {
                val baseAngle = rayRotation + i * stepDeg
                val a1 = ((baseAngle - halfRayDeg) * PI / 180.0).toFloat()
                val a2 = ((baseAngle + halfRayDeg) * PI / 180.0).toFloat()

                val p = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(center.x + cos(a1) * maxR, center.y + sin(a1) * maxR)
                    lineTo(center.x + cos(a2) * maxR, center.y + sin(a2) * maxR)
                    close()
                }
                drawPath(path = p, brush = rayBrush)
            }
        }

        // 2) Volcano Eruption — Sirf Coins & Diamond
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(2f),
            contentAlignment = Alignment.Center
        ) {
            particles.forEach { p ->
                val raw = elapsedSec - p.phaseOffsetSec
                if (raw >= 0f) {
                    val t = raw % p.cycleDurationSec
                    val lifeFrac = (t / p.cycleDurationSec).coerceIn(0f, 1f)

                    val dxPx = p.vxPerSec * t * widthPx * 0.52f
                    val dyPx = (p.vyPerSec * t + 0.5f * p.gravityPerSec2 * t * t) * heightPx * 0.52f
                    val scale = when {
                        lifeFrac < 0.18f -> 0.35f + (lifeFrac / 0.18f) * 0.70f
                        lifeFrac > 0.78f -> (1.05f * (1f - (lifeFrac - 0.78f) / 0.22f)).coerceAtLeast(0.15f)
                        else -> 1.05f
                    }
                    val alpha = when {
                        lifeFrac < 0.10f -> (lifeFrac / 0.10f).coerceIn(0f, 1f)
                        lifeFrac > 0.78f -> (1f - (lifeFrac - 0.78f) / 0.22f).coerceIn(0f, 1f)
                        else -> 1f
                    }
                    val rot = p.baseRotDeg + p.rotSpeedDegPerSec * t

                    AsyncImage(
                        model = p.imageUrl,
                        contentDescription = p.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(p.sizeDp.dp)
                            .graphicsLayer {
                                translationX = dxPx
                                translationY = dyPx
                                scaleX = scale
                                scaleY = scale
                                rotationZ = rot
                                this.alpha = alpha
                            }
                    )
                }
            }
        }

        // 3) Badi Big Win Image + 6dp niche shifted Golden Win Amount
        Box(
            modifier = Modifier
                .zIndex(3f)
                .width(imgW)
                .height(imgH)
                .graphicsLayer {
                    scaleX = popScale.value
                    scaleY = popScale.value
                },
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = CHRISTMAS_BIG_WIN_IMAGE_URL,
                contentDescription = "Big Win",
                contentScale = ContentScale.Fit,
                onSuccess = { state ->
                    val s = state.painter.intrinsicSize
                    if (s != Size.Unspecified && s.width > 0f && s.height > 0f && s.width.isFinite() && s.height.isFinite()) {
                        bigWinRatio = (s.width / s.height).coerceIn(0.6f, 2.6f)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            val displayedAmt = countAnim.value.roundToInt().coerceAtMost(winAmount)
            CsBigWinGoldText(
                text = displayedAmt.toString(),
                fontSize = 36.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = imgH * 0.085f)
                    .offset(y = 6.dp)
            )
        }
    }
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
private fun CsWalletBalancePill(
    balance: Int,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(pillShape)
            .background(Color.Black.copy(alpha = 0.70f))
            .border(
                width = 0.9.dp,
                color = Color.White.copy(alpha = 0.24f),
                shape = pillShape
            )
            .padding(horizontal = 8.dp, vertical = 3.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        AsyncImage(
            model = CHRISTMAS_WALLET_COIN_ICON_URL,
            contentDescription = "Coins",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = formatWalletBalance(balance),
            color = Color(0xFFFFF4D2),
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            style = TextStyle(
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.8f),
                    offset = Offset(0f, 1f),
                    blurRadius = 2f
                )
            )
        )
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
                text = formatWalletBalance(bet),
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
private fun CsReelColumn(
    colIndex: Int,
    symbols: List<ChristmasSlotSymbol>,
    strip: List<ChristmasSlotSymbol>,
    spinTriggerId: Int,
    reelBgBrush: Brush,
    modifier: Modifier = Modifier
) {
    val offsetAnim = remember { Animatable(0f) }
    var activeAnimSpinId by remember { mutableIntStateOf(0) }
    var settledSpinId by remember { mutableIntStateOf(0) }

    LaunchedEffect(spinTriggerId) {
        if (spinTriggerId > 0 && strip.size >= 5) {
            val totalSteps = (strip.size - 5).toFloat()
            val spinDurationMs = 740 + colIndex * 180
            offsetAnim.snapTo(0f)
            activeAnimSpinId = spinTriggerId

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
            .background(reelBgBrush)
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
                            .graphicsLayer { translationY = yOffsetPx }
                            .padding(horizontal = 7.dp, vertical = 6.dp),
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
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                symbols.forEach { symbol ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 5.dp, vertical = 4.dp),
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
    }
}

@Composable
private fun CsSlotReelGrid(
    columns: List<List<ChristmasSlotSymbol>>,
    columnStrips: List<List<ChristmasSlotSymbol>>,
    spinTriggerId: Int,
    isSpinning: Boolean,
    winningLines: List<ChristmasWinLine>,
    currentSpinWin: Int,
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

    val hasWin = !isSpinning && winningLines.isNotEmpty()
    val winningCells = remember(winningLines) {
        winningLines.flatMap { it.winningCells }.toSet()
    }

    val lineDrawProgress = remember { Animatable(0f) }
    val winSymbolScale = remember { Animatable(1f) }
    val winAmountScale = remember { Animatable(0f) }
    val winCountAnim = remember { Animatable(0f) }

    val shineTransition = rememberInfiniteTransition(label = "reel_win_shine")
    val winShineRotation by shineTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "reel_shine_angle"
    )
    val winShinePulse by shineTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "reel_shine_pulse"
    )

    // Win line ko baar-baar draw karne ka loop
    LaunchedEffect(hasWin, spinTriggerId, winningLines) {
        if (hasWin) {
            while (true) {
                lineDrawProgress.snapTo(0f)
                lineDrawProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
                )
                delay(420L)
            }
        } else {
            lineDrawProgress.snapTo(0f)
        }
    }

    // Jeetne wale symbols ka continuous pop-up animation
    LaunchedEffect(hasWin, spinTriggerId, winningCells) {
        if (hasWin && winningCells.isNotEmpty()) {
            winSymbolScale.snapTo(1f)
            while (true) {
                winSymbolScale.animateTo(
                    targetValue = 1.20f,
                    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                )
                winSymbolScale.animateTo(
                    targetValue = 1.03f,
                    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                )
            }
        } else {
            winSymbolScale.snapTo(1f)
        }
    }

    // Slot roll ke upar dikhne wale win amount ka pop-in + count-up animation
    LaunchedEffect(hasWin, currentSpinWin, spinTriggerId) {
        if (hasWin && currentSpinWin > 0) {
            winAmountScale.snapTo(0.30f)
            winCountAnim.snapTo(0f)

            launch {
                winAmountScale.animateTo(
                    targetValue = 1.16f,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                )
                winAmountScale.animateTo(
                    targetValue = 1.0f,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                )
            }

            winCountAnim.animateTo(
                targetValue = currentSpinWin.toFloat(),
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
            )
        } else {
            winAmountScale.snapTo(0f)
            winCountAnim.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clipToBounds()
            .background(Color(0xFF6B3A0E))
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            columns.forEachIndexed { colIndex, columnSymbols ->
                CsReelColumn(
                    colIndex = colIndex,
                    symbols = columnSymbols,
                    strip = columnStrips.getOrElse(colIndex) { emptyList() },
                    spinTriggerId = spinTriggerId,
                    reelBgBrush = reelBgBrush,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )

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

        // Win hone par pura machine roll aur non-winning symbols dim ho jayenge
        if (hasWin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(4f)
                    .background(Color.Black.copy(alpha = 0.60f))
            )
        }

        // Sirf winning symbols original bright color mein aur pop-up karte hue
        if (hasWin && winningCells.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(5f)
            ) {
                columns.forEachIndexed { colIndex, columnSymbols ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        columnSymbols.forEachIndexed { rowIndex, symbol ->
                            val isWinningCell = (rowIndex to colIndex) in winningCells
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(horizontal = 5.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isWinningCell) {
                                    AsyncImage(
                                        model = symbol.imageUrl,
                                        contentDescription = symbol.id,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                scaleX = winSymbolScale.value
                                                scaleY = winSymbolScale.value
                                            }
                                    )
                                }
                            }
                        }
                    }

                    if (colIndex < columns.lastIndex) {
                        Spacer(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.6.dp)
                        )
                    }
                }
            }
        }

        // Baar-baar draw hone wali winning line
        if (hasWin) {
            val drawProgress = lineDrawProgress.value
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(6f)
            ) {
                val dividerW = 1.6.dp.toPx()
                val colWidth = (size.width - dividerW * 4f) / 5f
                val padY = 2.dp.toPx()
                val rowHeight = (size.height - padY * 2f) / 3f

                fun cellCenter(row: Int, col: Int): Offset {
                    val cx = col * (colWidth + dividerW) + colWidth / 2f
                    val cy = padY + row * rowHeight + rowHeight / 2f
                    return Offset(cx, cy)
                }

                winningLines.forEach { winLine ->
                    if (winLine.points.size < 2 || drawProgress <= 0.001f) return@forEach
                    val offsets = winLine.points.map { (r, c) -> cellCenter(r, c) }
                    val segLengths = FloatArray(offsets.lastIndex) { i ->
                        hypot(
                            offsets[i + 1].x - offsets[i].x,
                            offsets[i + 1].y - offsets[i].y
                        )
                    }
                    val totalLen = segLengths.sum()
                    if (totalLen <= 0f) return@forEach

                    val targetLen = totalLen * drawProgress.coerceIn(0f, 1f)
                    var drawnLen = 0f
                    var tipPoint = offsets.first()

                    val partialPath = Path().apply {
                        moveTo(offsets[0].x, offsets[0].y)
                        for (i in segLengths.indices) {
                            val segLen = segLengths[i]
                            val nextPt = offsets[i + 1]
                            if (drawnLen + segLen <= targetLen) {
                                lineTo(nextPt.x, nextPt.y)
                                drawnLen += segLen
                                tipPoint = nextPt
                            } else {
                                val frac = if (segLen > 0f) (targetLen - drawnLen) / segLen else 0f
                                val ix = offsets[i].x + (nextPt.x - offsets[i].x) * frac
                                val iy = offsets[i].y + (nextPt.y - offsets[i].y) * frac
                                lineTo(ix, iy)
                                tipPoint = Offset(ix, iy)
                                break
                            }
                        }
                    }

                    drawPath(
                        path = partialPath,
                        color = winLine.color.copy(alpha = 0.42f),
                        style = Stroke(
                            width = 8.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    drawPath(
                        path = partialPath,
                        color = winLine.color,
                        style = Stroke(
                            width = 3.8.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                    drawPath(
                        path = partialPath,
                        color = Color.White.copy(alpha = 0.78f),
                        style = Stroke(
                            width = 1.3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    if (drawProgress < 0.99f) {
                        drawCircle(
                            color = winLine.color.copy(alpha = 0.55f),
                            radius = 6.dp.toPx(),
                            center = tipPoint
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.6.dp.toPx(),
                            center = tipPoint
                        )
                    }
                }
            }
        }

        // Win Amount ke piche halki aur compact shining glow + rays
        if (hasWin && currentSpinWin > 0) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(7f)
                    .graphicsLayer {
                        scaleX = winAmountScale.value
                        scaleY = winAmountScale.value
                    }
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = minOf(size.width, size.height) * 0.42f * winShinePulse

                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to Color(0xFFFFF9C4).copy(alpha = 0.44f),
                            0.38f to Color(0xFFFFD54F).copy(alpha = 0.22f),
                            0.74f to Color(0xFFFF8F00).copy(alpha = 0.06f),
                            1.00f to Color.Transparent
                        ),
                        center = center,
                        radius = maxR * 0.80f
                    ),
                    radius = maxR * 0.80f,
                    center = center
                )

                val rayCount = 12
                val stepDeg = 360f / rayCount
                val halfRayDeg = stepDeg * 0.20f
                val rayBrush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to Color.White.copy(alpha = 0.40f),
                        0.42f to Color(0xFFFFE066).copy(alpha = 0.18f),
                        0.82f to Color(0xFFFFA000).copy(alpha = 0.04f),
                        1.00f to Color.Transparent
                    ),
                    center = center,
                    radius = maxR
                )

                for (i in 0 until rayCount) {
                    val baseAngle = winShineRotation + i * stepDeg
                    val a1 = ((baseAngle - halfRayDeg) * PI / 180.0).toFloat()
                    val a2 = ((baseAngle + halfRayDeg) * PI / 180.0).toFloat()
                    val rayPath = Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(center.x + cos(a1) * maxR, center.y + sin(a1) * maxR)
                        lineTo(center.x + cos(a2) * maxR, center.y + sin(a2) * maxR)
                        close()
                    }
                    drawPath(path = rayPath, brush = rayBrush)
                }
            }

            // Slot roll ke upar increasing win amount (3D yellow-orange-purple text)
            val animatedWin = winCountAnim.value.roundToInt().coerceIn(0, currentSpinWin)
            CsSlotWin3DText(
                text = animatedWin.toString(),
                fontSize = 44.sp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(8f)
                    .graphicsLayer {
                        scaleX = winAmountScale.value
                        scaleY = winAmountScale.value
                    }
            )
        }
    }
}

@Composable
private fun CsPurpleBottomDock(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val outerCorner = CornerRadius(16.dp.toPx(), 16.dp.toPx())
            val innerCorner = CornerRadius(13.dp.toPx(), 13.dp.toPx())

            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFF7B35C9),
                    0.14f to Color(0xFF4B148C),
                    0.50f to Color(0xFF2B0759),
                    0.86f to Color(0xFF3F0F7A),
                    1.00f to Color(0xFF1A0338)
                ),
                cornerRadius = outerCorner
            )

            val inset = 3.dp.toPx()
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFF1A0438),
                    0.22f to Color(0xFF300B63),
                    0.82f to Color(0xFF1E0540),
                    1.00f to Color(0xFF120229)
                ),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                cornerRadius = innerCorner
            )

            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFFD69EFF),
                    0.18f to Color(0xFF7D38C4),
                    0.50f to Color(0xFF4D1A85),
                    0.85f to Color(0xFF9F56E6),
                    1.00f to Color(0xFF3E126E)
                ),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
                cornerRadius = CornerRadius(15.dp.toPx(), 15.dp.toPx()),
                style = Stroke(width = 1.6.dp.toPx())
            )

            drawLine(
                brush = Brush.horizontalGradient(
                    0.00f to Color.Transparent,
                    0.12f to Color(0xCCEDD6FF),
                    0.50f to Color(0xFFF8EEFF),
                    0.88f to Color(0xCCEDD6FF),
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
                    0.20f to Color(0x66A962F0),
                    0.50f to Color(0x99CA91FF),
                    0.80f to Color(0x66A962F0),
                    1.00f to Color.Transparent
                ),
                start = Offset(w * 0.08f, h - 1.8.dp.toPx()),
                end = Offset(w * 0.92f, h - 1.8.dp.toPx()),
                strokeWidth = 1.1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        content()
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
            .padding(horizontal = 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.78f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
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
                    .padding(start = 10.dp, end = 10.dp, top = 28.dp, bottom = 10.dp)
            ) {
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

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .width(200.dp)
                    .height(42.dp),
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
                    fontSize = 17.sp,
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audioController = remember(context) { ChristmasAudioController(context.applicationContext) }

    // Existing coins & game logic same rakha hai
    var balance by remember { mutableIntStateOf(10_000) }
    var bet by remember { mutableIntStateOf(100) }
    var jackpotAmount by remember { mutableLongStateOf(3_013_763L) }
    var reelGrid by remember { mutableStateOf(initialChristmasGrid()) }
    var columnStrips by remember { mutableStateOf<List<List<ChristmasSlotSymbol>>>(emptyList()) }
    var spinTriggerId by remember { mutableIntStateOf(0) }
    var winningLines by remember { mutableStateOf<List<ChristmasWinLine>>(emptyList()) }
    var result by remember { mutableStateOf("Tap SPIN to play") }
    var lastWin by remember { mutableIntStateOf(0) }
    var currentSpinWin by remember { mutableIntStateOf(0) }
    var showBigWinOverlay by remember { mutableStateOf(false) }
    var bigWinAmount by remember { mutableIntStateOf(0) }
    var isSpinning by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var rulesOpen by remember { mutableStateOf(false) }
    var historyOpen by remember { mutableStateOf(false) }
    var spinHistory by remember { mutableStateOf<List<ChristmasSpinHistoryItem>>(emptyList()) }

    val maxPopScale = remember { Animatable(1f) }
    val spinPopScale = remember { Animatable(1f) }

    fun triggerButtonPop(anim: Animatable<Float, *>) {
        scope.launch {
            anim.stop()
            anim.animateTo(
                targetValue = 0.86f,
                animationSpec = tween(durationMillis = 55, easing = FastOutSlowInEasing)
            )
            anim.animateTo(
                targetValue = 1.18f,
                animationSpec = tween(durationMillis = 95, easing = FastOutSlowInEasing)
            )
            anim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing)
            )
        }
    }

    // Natural image aspect ratios
    var topFrameRatio by remember { mutableFloatStateOf(3.10f) }
    var mainFrameRatio by remember { mutableFloatStateOf(1.18f) }
    var maxBtnRatio by remember { mutableFloatStateOf(1.65f) }
    var midWinRatio by remember { mutableFloatStateOf(3.25f) }
    var spinBtnRatio by remember { mutableFloatStateOf(1.75f) }

    LaunchedEffect(Unit) {
        audioController.setMuted(muted)
        audioController.startLoopingBgmAndPrepareSfx(
            bgmUrl = CHRISTMAS_BGM_URL,
            clickUrl = CHRISTMAS_CLICK_SOUND_URL,
            winUrl = CHRISTMAS_WIN_SOUND_URL,
            bigWinUrl = CHRISTMAS_BIG_WIN_SOUND_URL
        )
    }

    LaunchedEffect(muted) {
        audioController.setMuted(muted)
    }

    DisposableEffect(Unit) {
        onDispose { audioController.releaseAll() }
    }

    fun playClick() {
        scope.launch { audioController.playClick(CHRISTMAS_CLICK_SOUND_URL) }
    }

    LaunchedEffect(Unit) {
        delay(1500L)
        isLoading = false
    }

    fun findWinningLines(grid: List<List<ChristmasSlotSymbol>>, hadMiddleWin: Boolean): List<ChristmasWinLine> {
        val matched = mutableListOf<ChristmasWinLine>()
        ChristmasPaylinePaths.forEachIndexed { idx, (lineNum, coords) ->
            val counts = coords.groupingBy { (r, c) -> grid[c][r].id }.eachCount()
            val bestEntry = counts.maxByOrNull { it.value }
            if (bestEntry != null && bestEntry.value >= 3) {
                val winCells = coords.filter { (r, c) -> grid[c][r].id == bestEntry.key }.toSet()
                matched.add(
                    ChristmasWinLine(
                        lineNumber = lineNum,
                        points = coords,
                        winningCells = winCells,
                        color = ChristmasWinLineColors[idx % ChristmasWinLineColors.size]
                    )
                )
            }
        }
        if (matched.isEmpty() && hadMiddleWin) {
            val middleCoords = ChristmasPaylinePaths[0].second
            val counts = middleCoords.groupingBy { (r, c) -> grid[c][r].id }.eachCount()
            val bestEntry = counts.maxByOrNull { it.value }
            val winCells = if (bestEntry != null) {
                middleCoords.filter { (r, c) -> grid[c][r].id == bestEntry.key }.toSet()
            } else {
                middleCoords.toSet()
            }
            matched.add(
                ChristmasWinLine(
                    lineNumber = 1,
                    points = middleCoords,
                    winningCells = winCells,
                    color = ChristmasWinLineColors[spinTriggerId % ChristmasWinLineColors.size]
                )
            )
        }
        return matched
    }

    fun spinSlots() {
        if (isSpinning || showBigWinOverlay) return
        playClick()
        audioController.stopWin()
        triggerButtonPop(spinPopScale)
        if (balance < bet) {
            result = "Not enough demo coins"
            return
        }
        val currentBet = bet
        isSpinning = true
        winningLines = emptyList()
        currentSpinWin = 0
        balance -= currentBet
        jackpotAmount += (currentBet / 10L).coerceAtLeast(15L)

        scope.launch {
            val prevGrid = reelGrid
            val finalGrid = List(5) { List(3) { ChristmasSlotSymbols.random() } }

            val newStrips = List(5) { col ->
                val steps = 12 + col * 4
                buildList {
                    add(ChristmasSlotSymbols.random())
                    add(finalGrid[col][0])
                    add(finalGrid[col][1])
                    add(finalGrid[col][2])
                    repeat(steps - 3) { add(ChristmasSlotSymbols.random()) }
                    add(prevGrid[col][0])
                    add(prevGrid[col][1])
                    add(prevGrid[col][2])
                    add(ChristmasSlotSymbols.random())
                }
            }

            columnStrips = newStrips
            reelGrid = finalGrid
            spinTriggerId += 1

            delay(1_620L)

            val middleRow = finalGrid.map { it[1].id }
            val matches = middleRow.groupingBy { it }.eachCount().values.maxOrNull() ?: 0
            val multiplier = when {
                matches >= 4 -> 8
                matches == 3 -> 4
                matches == 2 -> 2
                else -> 0
            }
            val detectedLines = findWinningLines(finalGrid, multiplier > 0)
            val effectiveMultiplier = if (multiplier > 0) multiplier else if (detectedLines.isNotEmpty()) 2 else 0
            val win = currentBet * effectiveMultiplier

            if (win > 0) {
                lastWin += win
            }
            currentSpinWin = win
            balance += win
            winningLines = if (win > 0) detectedLines else emptyList()
            result = when {
                effectiveMultiplier >= 8 -> "🎉 JACKPOT! +$win"
                effectiveMultiplier > 0 -> "✨ NICE WIN! +$win"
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

            if (win >= 5_000) {
                bigWinAmount = win
                showBigWinOverlay = true
                scope.launch { audioController.playBigWinOnce(CHRISTMAS_BIG_WIN_SOUND_URL) }
            } else if (win > 0) {
                scope.launch { audioController.playWinOnce(CHRISTMAS_WIN_SOUND_URL) }
            }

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
                .fillMaxHeight(0.70f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
            color = Color(0xFF14070B)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = CHRISTMAS_SLOT_BG_URL,
                    contentDescription = "Christmas Slot background",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.62f))
                )

                if (isLoading) {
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
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp, bottom = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CsGlassTopButton(
                                    onClick = {
                                        playClick()
                                        muted = !muted
                                    }
                                ) {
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
                                        playClick()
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

                            Row(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CsGlassTopButton(
                                    onClick = {
                                        playClick()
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

                                CsGlassTopButton(
                                    onClick = {
                                        playClick()
                                        onMinimize()
                                    }
                                ) {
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

                                CsGlassTopButton(
                                    onClick = {
                                        playClick()
                                        onClose()
                                    }
                                ) {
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

                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            val topScale = 1.08f
                            val combinedHeightPerWidth = (topScale / topFrameRatio) + (1f / mainFrameRatio)
                            val machineW = minOf(maxWidth, maxHeight / combinedHeightPerWidth)
                            val topFrameW = machineW * topScale
                            val topFrameH = topFrameW / topFrameRatio
                            val mainFrameH = machineW / mainFrameRatio

                            Column(
                                modifier = Modifier.width(machineW),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Top Frame: Neon Pink-White JACKPOT + Bottom Win style coins value
                                Box(
                                    modifier = Modifier
                                        .wrapContentWidth(unbounded = true)
                                        .width(topFrameW)
                                        .height(topFrameH)
                                        .offset(y = 2.dp),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    AsyncImage(
                                        model = CHRISTMAS_SLOT_TOP_FRAME_URL,
                                        contentDescription = "Slot Top Frame",
                                        contentScale = ContentScale.Fit,
                                        onSuccess = { state ->
                                            val s = state.painter.intrinsicSize
                                            if (s != Size.Unspecified && s.width > 0f && s.height > 0f && s.width.isFinite() && s.height.isFinite()) {
                                                topFrameRatio = (s.width / s.height).coerceIn(0.5f, 8f)
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .padding(top = topFrameH * 0.085f)
                                            .offset(y = (-3).dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy((-5).dp)
                                    ) {
                                        CsNeonJackpotText(
                                            text = "JACKPOT",
                                            fontSize = 15.sp
                                        )
                                        CsSlotWin3DText(
                                            text = formatJackpotNumber(jackpotAmount),
                                            fontSize = 20.sp
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .width(machineW)
                                        .height(mainFrameH)
                                        .offset(y = (-2).dp),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    CsSlotReelGrid(
                                        columns = reelGrid,
                                        columnStrips = columnStrips,
                                        spinTriggerId = spinTriggerId,
                                        isSpinning = isSpinning,
                                        winningLines = winningLines,
                                        currentSpinWin = currentSpinWin,
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .padding(
                                                top = mainFrameH * 0.012f,
                                                start = machineW * 0.042f,
                                                end = machineW * 0.042f
                                            )
                                            .fillMaxWidth()
                                            .height(mainFrameH * 0.685f)
                                    )

                                    AsyncImage(
                                        model = CHRISTMAS_SLOT_MAIN_FRAME_URL,
                                        contentDescription = "Slot Main Frame",
                                        contentScale = ContentScale.Fit,
                                        onSuccess = { state ->
                                            val s = state.painter.intrinsicSize
                                            if (s != Size.Unspecified && s.width > 0f && s.height > 0f && s.width.isFinite() && s.height.isFinite()) {
                                                mainFrameRatio = (s.width / s.height).coerceIn(0.4f, 4f)
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    // [-, bet, +] up to 4,000 max
                                    CsSlotBetBar(
                                        bet = bet,
                                        onDecrease = {
                                            if (!isSpinning) {
                                                playClick()
                                                bet = if (bet > 1_000) {
                                                    (bet - 500).coerceAtLeast(1_000)
                                                } else {
                                                    (bet - 100).coerceAtLeast(100)
                                                }
                                            }
                                        },
                                        onIncrease = {
                                            if (!isSpinning) {
                                                playClick()
                                                bet = if (bet < 1_000) {
                                                    (bet + 100).coerceAtMost(1_000)
                                                } else {
                                                    (bet + 500).coerceAtMost(4_000)
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = mainFrameH * 0.075f + 6.dp)
                                            .offset(y = (-2).dp)
                                    )
                                }
                            }
                        }

                        CsPurpleBottomDock(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .wrapContentHeight()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(0.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = CHRISTMAS_SLOT_MAX_BTN_URL,
                                    contentDescription = "Max Bet Button",
                                    contentScale = ContentScale.Fit,
                                    onSuccess = { state ->
                                        val s = state.painter.intrinsicSize
                                        if (s != Size.Unspecified && s.width > 0f && s.height > 0f && s.width.isFinite() && s.height.isFinite()) {
                                            maxBtnRatio = (s.width / s.height).coerceIn(0.5f, 5f)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(maxBtnRatio)
                                        .aspectRatio(maxBtnRatio)
                                        .zIndex(if (maxPopScale.value != 1f) 3f else 0f)
                                        .graphicsLayer {
                                            scaleX = maxPopScale.value
                                            scaleY = maxPopScale.value
                                        }
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            if (!isSpinning) {
                                                playClick()
                                                bet = 4_000
                                                triggerButtonPop(maxPopScale)
                                            }
                                        }
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(midWinRatio)
                                        .aspectRatio(midWinRatio),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = CHRISTMAS_SLOT_MIDDLE_WIN_URL,
                                        contentDescription = "Middle Win",
                                        contentScale = ContentScale.Fit,
                                        onSuccess = { state ->
                                            val s = state.painter.intrinsicSize
                                            if (s != Size.Unspecified && s.width > 0f && s.height > 0f && s.width.isFinite() && s.height.isFinite()) {
                                                midWinRatio = (s.width / s.height).coerceIn(0.8f, 8f)
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    CsSlotWin3DText(
                                        text = "+${formatWalletBalance(lastWin)}",
                                        fontSize = 14.sp,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 1.dp)
                                            .offset(y = (-8).dp)
                                    )
                                }

                                AsyncImage(
                                    model = CHRISTMAS_SLOT_SPIN_BTN_URL,
                                    contentDescription = "Spin Button",
                                    contentScale = ContentScale.Fit,
                                    onSuccess = { state ->
                                        val s = state.painter.intrinsicSize
                                        if (s != Size.Unspecified && s.width > 0f && s.height > 0f && s.width.isFinite() && s.height.isFinite()) {
                                            spinBtnRatio = (s.width / s.height).coerceIn(0.5f, 5f)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(spinBtnRatio)
                                        .aspectRatio(spinBtnRatio)
                                        .zIndex(if (spinPopScale.value != 1f) 3f else 0f)
                                        .graphicsLayer {
                                            scaleX = spinPopScale.value
                                            scaleY = spinPopScale.value
                                        }
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            spinSlots()
                                        }
                                )
                            }
                        }
                    }

                    CsWalletBalancePill(
                        balance = balance,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 8.dp, top = 40.dp)
                            .zIndex(15f)
                    )

                    if (showBigWinOverlay) {
                        CsBigWinOverlay(
                            winAmount = bigWinAmount,
                            onDismiss = {
                                showBigWinOverlay = false
                                audioController.stopBigWin()
                            }
                        )
                    }

                    if (rulesOpen) {
                        CsRulesPopup(onDismiss = { rulesOpen = false })
                    }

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
