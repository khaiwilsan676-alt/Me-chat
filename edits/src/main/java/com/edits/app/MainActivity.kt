package com.edits.app

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.OpenableColumns
import android.widget.Toast
import android.view.View
import androidx.activity.ComponentActivity
import androidx.core.view.WindowCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private val Dark = Color(0xFF101014)
private val Panel = Color(0xFF1D1D24)
private val CardDark = Color(0xFF23232C)
private val PillBg = Color(0xFF2E2E38)
private val TrackBg = Color(0xFF17171D)
private val Lime = Color(0xFFB9F36B)
private val Muted = Color(0xFF9999A5)

private data class ProjectItem(
    val id: String,
    val title: String,
    val uri: Uri,
    val timestampMs: Long,
    val sizeBytes: Long
)

private data class TimelineTrack(
    val id: String,
    val label: String,
    val uri: Uri?,
    val visible: Boolean = true
)

private enum class AspectOption(val label: String, val ratio: Float) {
    R9_16("9:16", 9f / 16f),
    R3_4("3:4", 3f / 4f),
    R1_1("1:1", 1f),
    R16_9("16:9", 16f / 9f)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = android.graphics.Color.WHITE
        window.navigationBarColor = android.graphics.Color.WHITE
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Dark,
                    surface = Panel,
                    primary = Lime,
                    onPrimary = Color.Black,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                CliporaRoot()
            }
        }
    }
}

@Composable
private fun CliporaSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.clipora_logo),
            contentDescription = "Clipora",
            modifier = Modifier
                .size(168.dp)
                .clip(RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun CliporaRoot() {
    val context = LocalContext.current
    var showSplash by remember { mutableStateOf(true) }
    var showLogin by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1000)
        showSplash = false
    }

    LaunchedEffect(showSplash) {
        val activity = context.findActivity()
        if (!showSplash) {
            activity?.window?.statusBarColor = android.graphics.Color.rgb(2, 5, 2)
            activity?.window?.navigationBarColor = android.graphics.Color.rgb(2, 5, 2)
            activity?.window?.decorView?.systemUiVisibility = 0
        }
    }

    if (showSplash) {
        CliporaSplashScreen()
        return
    }
    var showEditor by remember { mutableStateOf(false) }
    var selectedProject by remember { mutableStateOf<ProjectItem?>(null) }
    var savedProjects by remember { mutableStateOf<List<ProjectItem>>(emptyList()) }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(refreshTrigger, showEditor) {
        if (!showEditor) {
            savedProjects = withContext(Dispatchers.IO) {
                loadExportedProjects(context)
            }
        }
    }

    val allProjects = remember(savedProjects) {
        savedProjects.sortedByDescending { it.timestampMs }
    }

    if (showLogin) {
        LoginScreen(
            onLogin = { _, _ -> showLogin = false },
            onGoogleLogin = { showLogin = false },
            onForgotPassword = { showLogin = false },
            onCreateAccount = { showLogin = false }
        )
    } else if (showEditor) {
        BackHandler {
            showEditor = false
            selectedProject = null
        }
        EditsEditor(
            initialClip = selectedProject?.uri,
            initialTitle = selectedProject?.title ?: "New project",
            onClose = {
                showEditor = false
                selectedProject = null
            },
            onClipImported = { uri, title ->
                scope.launch {
                    val copiedProject = withContext(Dispatchers.IO) {
                        copyVideoIntoLocalProjects(context, uri, title)
                    }
                    if (copiedProject != null) {
                        savedProjects = listOf(copiedProject) +
                            savedProjects.filterNot { it.id == copiedProject.id }
                    } else {
                        Toast.makeText(context, "Couldn't save video locally", Toast.LENGTH_LONG).show()
                    }
                }
            },
            onExportSuccess = {
                refreshTrigger++
            }
        )
    } else {
        ProjectsHomeScreen(
            projects = allProjects,
            onCreateNew = {
                selectedProject = null
                showEditor = true
            },
            onOpenProject = { project ->
                selectedProject = project
                showEditor = true
            }
        )
    }
}

@Composable
private fun ProjectsHomeScreen(
    projects: List<ProjectItem>,
    onCreateNew: () -> Unit,
    onOpenProject: (ProjectItem) -> Unit
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Dark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My project",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Panel)
                        .border(1.dp, Color(0xFF2E2E38), CircleShape)
                        .clickable {
                            Toast.makeText(context, "Profile", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            if (projects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = null,
                            tint = Muted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "No projects yet",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap + to create a new project",
                            color = Muted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(bottom = 104.dp)
                ) {
                    items(projects, key = { it.id }) { project ->
                        ProjectGridCard(
                            project = project,
                            onClick = { onOpenProject(project) }
                        )
                    }
                }
            }
        }

        Surface(
            onClick = onCreateNew,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 26.dp)
                .size(62.dp),
            shape = RoundedCornerShape(18.dp),
            color = Lime,
            shadowElevation = 6.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New project",
                    tint = Color.Black,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun ProjectGridCard(
    project: ProjectItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    var thumbnail by remember(project.uri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(project.uri) {
        thumbnail = withContext(Dispatchers.IO) {
            extractVideoThumbnail(context, project.uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.58f),
            shape = RoundedCornerShape(12.dp),
            color = Panel,
            border = BorderStroke(1.dp, Color(0xFF2D2D36))
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val bmp = thumbnail
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.VideoLibrary,
                        contentDescription = null,
                        tint = Muted.copy(alpha = 0.55f),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(7.dp))

        Text(
            text = "${formatRelativeTime(project.timestampMs)} · ${formatFileSize(project.sizeBytes)}",
            color = Muted,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EditsEditor(
    initialClip: Uri? = null,
    initialTitle: String = "New project",
    onClose: () -> Unit = {},
    onClipImported: (Uri, String) -> Unit = { _, _ -> },
    onExportSuccess: () -> Unit = {}
) {
    val context = LocalContext.current

    var clip by remember { mutableStateOf<Uri?>(initialClip) }
    var duration by remember { mutableLongStateOf(0L) }
    var currentPos by remember { mutableLongStateOf(0L) }
    var isPlaying by remember { mutableStateOf(false) }
    var trimStart by remember { mutableLongStateOf(0L) }
    var trimEnd by remember { mutableLongStateOf(0L) }
    var speed by remember { mutableFloatStateOf(1f) }
    var projectTitle by remember { mutableStateOf(initialTitle) }
    var renameDialog by remember { mutableStateOf(false) }

    // Edits overlays & settings state
    var showQualitySheet by remember { mutableStateOf(false) }
    var showAddMenu by remember { mutableStateOf(false) }
    var activeToolPanel by remember { mutableStateOf<String?>(null) }
    var overlayText by remember { mutableStateOf("") }
    var showTextDialog by remember { mutableStateOf(false) }

    var selectedResolution by remember { mutableStateOf("HD") }
    var selectedFps by remember { mutableIntStateOf(30) }
    var selectedAspect by remember { mutableStateOf(AspectOption.R9_16) }

    // Tracks for multi-track Edits timeline
    var tracks by remember {
        mutableStateOf(
            if (initialClip != null) {
                listOf(
                    TimelineTrack("t1", "Main clip", initialClip, true),
                    TimelineTrack("t2", "Overlay 1", initialClip, true),
                    TimelineTrack("t3", "Overlay 2", initialClip, true),
                    TimelineTrack("t4", "Overlay 3", initialClip, true),
                    TimelineTrack("t5", "Overlay 4", initialClip, true)
                )
            } else {
                listOf(
                    TimelineTrack("t1", "Track 1", null, true),
                    TimelineTrack("t2", "Track 2", null, true),
                    TimelineTrack("t3", "Track 3", null, true),
                    TimelineTrack("t4", "Track 4", null, true)
                )
            }
        )
    }

    // Undo / Redo snapshots
    var undoStack by remember { mutableStateOf<List<Pair<Long, Long>>>(emptyList()) }
    var redoStack by remember { mutableStateOf<List<Pair<Long, Long>>>(emptyList()) }

    // Filmstrip thumbnails
    var filmstripFrames by remember { mutableStateOf<List<Bitmap>>(emptyList()) }

    // Export screen state
    var showExportScreen by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableFloatStateOf(0f) }
    var exportDone by remember { mutableStateOf(false) }
    var activeTransformer by remember { mutableStateOf<Transformer?>(null) }

    val player = remember { ExoPlayer.Builder(context).build() }

    DisposableEffect(Unit) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY && player.duration > 0) {
                    duration = player.duration
                    if (trimEnd <= 0L || trimEnd > player.duration) {
                        trimEnd = player.duration
                    }
                } else if (state == Player.STATE_ENDED) {
                    isPlaying = false
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    // Sync current position smoothly
    LaunchedEffect(player, clip) {
        while (true) {
            if (clip != null) {
                val pos = player.currentPosition.coerceAtLeast(0L)
                currentPos = pos
                if (isPlaying && trimEnd > trimStart && pos >= trimEnd) {
                    player.seekTo(trimStart)
                    player.pause()
                    isPlaying = false
                }
            }
            delay(80L)
        }
    }

    fun loadClipUri(uri: Uri, addAsLayer: Boolean = false) {
        if (!addAsLayer || clip == null) {
            clip = uri
            duration = 0L
            currentPos = 0L
            trimStart = 0L
            trimEnd = 0L
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.playWhenReady = false
            tracks = listOf(
                TimelineTrack("t1", "Main clip", uri, true),
                TimelineTrack("t2", "Overlay 1", uri, true),
                TimelineTrack("t3", "Overlay 2", uri, true),
                TimelineTrack("t4", "Overlay 3", uri, true),
                TimelineTrack("t5", "Overlay 4", uri, true)
            )
        } else {
            val newId = "t_${System.currentTimeMillis()}"
            tracks = tracks + TimelineTrack(newId, "Layer ${tracks.size + 1}", uri, true)
        }
        onClipImported(uri, projectTitle)
    }

    LaunchedEffect(initialClip) {
        if (initialClip != null) {
            player.setMediaItem(MediaItem.fromUri(initialClip))
            player.prepare()
            player.playWhenReady = false
        }
    }

    // Load filmstrip frames whenever clip changes
    LaunchedEffect(clip) {
        val currentClip = clip
        filmstripFrames = if (currentClip != null) {
            withContext(Dispatchers.IO) {
                extractFilmstripFrames(context, currentClip, 7)
            }
        } else {
            emptyList()
        }
    }

    // Live export progress polling
    LaunchedEffect(showExportScreen, activeTransformer) {
        val holder = ProgressHolder()
        while (showExportScreen && !exportDone) {
            val transformer = activeTransformer
            if (transformer != null) {
                try {
                    val state = transformer.getProgress(holder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE && holder.progress in 0..100) {
                        val realProgress = holder.progress / 100f
                        if (realProgress > exportProgress) {
                            exportProgress = realProgress
                        }
                    } else if (exportProgress < 0.92f) {
                        exportProgress = (exportProgress + 0.008f).coerceAtMost(0.92f)
                    }
                } catch (_: Exception) {
                }
            }
            delay(100L)
        }
    }

    var addLayerMode by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            loadClipUri(uri, addAsLayer = addLayerMode)
            addLayerMode = false
        }
    }

    fun startRealExport() {
        val uri = clip
        if (uri == null) {
            addLayerMode = false
            picker.launch("video/*")
            return
        }
        player.pause()
        showQualitySheet = false
        showAddMenu = false
        exportProgress = 0.006f
        exportDone = false
        showExportScreen = true

        activeTransformer = exportClipWithTransformer(
            context = context,
            uri = uri,
            start = trimStart,
            end = trimEnd,
            onCompleted = { fileName ->
                exportProgress = 1f
                exportDone = true
                activeTransformer = null
                onExportSuccess()
                Toast.makeText(
                    context,
                    "Export complete: $fileName",
                    Toast.LENGTH_LONG
                ).show()
            },
            onError = { msg ->
                activeTransformer = null
                showExportScreen = false
                Toast.makeText(context, "Export failed: $msg", Toast.LENGTH_LONG).show()
            }
        )
    }

    if (showExportScreen) {
        BackHandler {
            try {
                activeTransformer?.cancel()
            } catch (_: Exception) {
            }
            activeTransformer = null
            showExportScreen = false
        }
        ExportProgressScreen(
            progress = exportProgress,
            isDone = exportDone,
            thumbnail = filmstripFrames.firstOrNull(),
            onCancel = {
                try {
                    activeTransformer?.cancel()
                } catch (_: Exception) {
                }
                activeTransformer = null
                showExportScreen = false
            },
            onDoneReturn = {
                showExportScreen = false
                onClose()
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Dark)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. TOP BAR: X | New project v | Search | HD | Next >
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        player.pause()
                        onClose()
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(Modifier.width(4.dp))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { renameDialog = true }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = projectTitle,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Rename",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = {
                        Toast.makeText(context, "Search tools & clips", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Spacer(Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            showAddMenu = false
                            showQualitySheet = !showQualitySheet
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = selectedResolution,
                        color = if (showQualitySheet) Lime else Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    onClick = { startRealExport() },
                    shape = RoundedCornerShape(12.dp),
                    color = Lime
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Next",
                            color = Color.Black,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Next",
                            tint = Color.Black,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // 2. VIDEO PREVIEW AREA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.50f)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(selectedAspect.ratio, matchHeightConstraintsFirst = true)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .clickable {
                            if (clip == null) {
                                addLayerMode = false
                                picker.launch("video/*")
                            } else {
                                if (player.isPlaying) player.pause() else player.play()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (clip != null) {
                        AndroidView(
                            factory = { ctx ->
                                PlayerView(ctx).apply {
                                    this.player = player
                                    useController = false
                                }
                            },
                            update = { it.player = player },
                            modifier = Modifier.fillMaxSize()
                        )

                        if (overlayText.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .background(Color(0x88000000), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = overlayText,
                                    color = Lime,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = null,
                                tint = Muted,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Tap to add video",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                onClick = {
                                    addLayerMode = false
                                    picker.launch("video/*")
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = Lime
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Add clip",
                                        color = Color.Black,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Bottom chevron inside preview box like screenshot
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Preview",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 6.dp)
                            .size(22.dp)
                    )
                }
            }

            // 3. PLAYBACK CONTROLS + TIME + UNDO/REDO BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (clip == null) {
                            addLayerMode = false
                            picker.launch("video/*")
                        } else if (player.isPlaying) {
                            player.pause()
                        } else {
                            if (currentPos >= duration && duration > 0L) {
                                player.seekTo(trimStart)
                            }
                            player.play()
                        }
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                // Clip / Quick Trim Toggle Icon (overlapping square with check)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            activeToolPanel = if (activeToolPanel == "Trim") null else "Trim"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ClipCheckIcon(
                        tint = if (activeToolPanel == "Trim") Lime else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Center Timestamp + 1s ruler tick
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatTime(currentPos),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = formatTime(duration),
                            color = Muted,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.width(24.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "1s",
                            color = Muted,
                            fontSize = 12.sp
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .width(1.dp)
                                .height(8.dp)
                                .background(Muted.copy(alpha = 0.5f))
                        )
                    }
                }

                IconButton(
                    onClick = {
                        if (undoStack.isNotEmpty()) {
                            val prev = undoStack.last()
                            redoStack = redoStack + (trimStart to trimEnd)
                            undoStack = undoStack.dropLast(1)
                            trimStart = prev.first
                            trimEnd = prev.second
                        } else {
                            Toast.makeText(context, "Nothing to undo", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Undo,
                        contentDescription = "Undo",
                        tint = if (undoStack.isNotEmpty()) Color.White else Muted,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(6.dp))

                IconButton(
                    onClick = {
                        if (redoStack.isNotEmpty()) {
                            val next = redoStack.last()
                            undoStack = undoStack + (trimStart to trimEnd)
                            redoStack = redoStack.dropLast(1)
                            trimStart = next.first
                            trimEnd = next.second
                        } else {
                            Toast.makeText(context, "Nothing to redo", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Redo,
                        contentDescription = "Redo",
                        tint = if (redoStack.isNotEmpty()) Color.White else Muted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Optional Trim / Speed expandable strip when selected
            if (activeToolPanel == "Trim" || activeToolPanel == "Speed") {
                Surface(
                    color = Panel,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (activeToolPanel == "Trim") {
                                    "Trim  ${formatTime(trimStart)} - ${formatTime(trimEnd)}"
                                } else {
                                    "Speed  ${String.format(Locale.US, "%.1fx", speed)}"
                                },
                                color = Lime,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Done",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { activeToolPanel = null }
                            )
                        }
                        if (activeToolPanel == "Trim") {
                            Slider(
                                value = trimStart.toFloat(),
                                onValueChange = {
                                    undoStack = (undoStack + (trimStart to trimEnd)).takeLast(15)
                                    trimStart = it.toLong().coerceIn(0L, (trimEnd - 500L).coerceAtLeast(0L))
                                    player.seekTo(trimStart)
                                },
                                valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                                enabled = clip != null,
                                colors = SliderDefaults.colors(thumbColor = Lime, activeTrackColor = Lime)
                            )
                            Slider(
                                value = trimEnd.toFloat(),
                                onValueChange = {
                                    undoStack = (undoStack + (trimStart to trimEnd)).takeLast(15)
                                    trimEnd = it.toLong().coerceIn((trimStart + 500L).coerceAtMost(duration), duration)
                                },
                                valueRange = 1f..duration.coerceAtLeast(1L).toFloat(),
                                enabled = clip != null,
                                colors = SliderDefaults.colors(thumbColor = Lime, activeTrackColor = Lime)
                            )
                        } else {
                            Slider(
                                value = speed,
                                onValueChange = {
                                    speed = it
                                    player.playbackParameters = PlaybackParameters(it)
                                },
                                valueRange = 0.5f..2f,
                                steps = 2,
                                enabled = clip != null,
                                colors = SliderDefaults.colors(thumbColor = Lime, activeTrackColor = Lime)
                            )
                        }
                    }
                }
            }

            // 4. MULTI-TRACK TIMELINE AREA + CENTER PLAYHEAD + FLOATING "+" BUTTON
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.36f)
                    .background(Dark)
                    .pointerInput(clip, duration) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            if (clip != null && duration > 0L) {
                                val deltaMs = (-dragAmount * 12f).toLong()
                                val target = (player.currentPosition + deltaMs).coerceIn(0L, duration)
                                player.seekTo(target)
                                currentPos = target
                            }
                        }
                    }
            ) {
                val progressFraction = if (duration > 0L) {
                    (currentPos.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 12.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    tracks.take(5).forEachIndexed { index, track ->
                        TimelineTrackRow(
                            track = track,
                            frames = filmstripFrames,
                            progressFraction = progressFraction,
                            isMainTrack = index == 0,
                            onToggleVisibility = {
                                tracks = tracks.map {
                                    if (it.id == track.id) it.copy(visible = !it.visible) else it
                                }
                            }
                        )
                    }
                }

                // Vertical Center Playhead Line (exact Edits style, Lime green top cap)
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxHeight()
                        .width(2.5.dp)
                        .background(Lime)
                )

                // Floating Bottom-Right "+" Card on Timeline (Same Lime Green theme)
                Surface(
                    onClick = {
                        showQualitySheet = false
                        showAddMenu = !showAddMenu
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 14.dp)
                        .size(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Lime,
                    shadowElevation = 6.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add clip",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // 5. BOTTOM EDITING TOOLBAR: Audio | Text | Voice | Links | Captions | Doodles | Adjust | Trim | Speed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Dark)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditsBottomToolItem(
                    label = "Audio",
                    active = activeToolPanel == "Audio",
                    iconContent = { tint ->
                        Icon(Icons.Default.MusicNote, null, tint = tint, modifier = Modifier.size(24.dp))
                    },
                    onClick = {
                        Toast.makeText(context, "Audio library", Toast.LENGTH_SHORT).show()
                    }
                )
                EditsBottomToolItem(
                    label = "Text",
                    active = overlayText.isNotBlank(),
                    iconContent = { tint ->
                        Text("Aa", color = tint, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    },
                    onClick = { showTextDialog = true }
                )
                EditsBottomToolItem(
                    label = "Voice",
                    active = false,
                    iconContent = { tint ->
                        Icon(Icons.Default.Mic, null, tint = tint, modifier = Modifier.size(24.dp))
                    },
                    onClick = {
                        Toast.makeText(context, "Voiceover recording", Toast.LENGTH_SHORT).show()
                    }
                )
                EditsBottomToolItem(
                    label = "Links",
                    active = false,
                    iconContent = { tint ->
                        SocialLinkIcon(tint = tint, modifier = Modifier.size(22.dp))
                    },
                    onClick = {
                        Toast.makeText(context, "Links", Toast.LENGTH_SHORT).show()
                    }
                )
                EditsBottomToolItem(
                    label = "Captions",
                    active = false,
                    iconContent = { tint ->
                        Text("CC", color = tint, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    },
                    onClick = {
                        Toast.makeText(context, "Auto captions", Toast.LENGTH_SHORT).show()
                    }
                )
                EditsBottomToolItem(
                    label = "Doodles",
                    active = false,
                    iconContent = { tint ->
                        DoodleSquiggleIcon(tint = tint, modifier = Modifier.size(24.dp))
                    },
                    onClick = {
                        Toast.makeText(context, "Doodles brush", Toast.LENGTH_SHORT).show()
                    }
                )
                EditsBottomToolItem(
                    label = "Adjust",
                    active = false,
                    iconContent = { tint ->
                        Icon(Icons.Default.Tune, null, tint = tint, modifier = Modifier.size(24.dp))
                    },
                    onClick = {
                        Toast.makeText(context, "Color adjust", Toast.LENGTH_SHORT).show()
                    }
                )
                EditsBottomToolItem(
                    label = "Trim",
                    active = activeToolPanel == "Trim",
                    iconContent = { tint ->
                        Icon(Icons.Default.ContentCut, null, tint = tint, modifier = Modifier.size(23.dp))
                    },
                    onClick = {
                        activeToolPanel = if (activeToolPanel == "Trim") null else "Trim"
                    }
                )
                EditsBottomToolItem(
                    label = "Speed",
                    active = activeToolPanel == "Speed",
                    iconContent = { tint ->
                        Icon(Icons.Default.Speed, null, tint = tint, modifier = Modifier.size(23.dp))
                    },
                    onClick = {
                        activeToolPanel = if (activeToolPanel == "Speed") null else "Speed"
                    }
                )
            }
        }

        // OVERLAY 1: HD / Resolution / Frame Rate / Aspect Ratio Popup (Screenshot 2)
        if (showQualitySheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showQualitySheet = false }
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {},
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xF522222B),
                    border = BorderStroke(1.dp, Color(0xFF333340)),
                    shadowElevation = 12.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Resolution (limited to FHD)",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PillBg)
                                .padding(4.dp)
                        ) {
                            listOf("HD", "FHD", "2K", "4K").forEach { res ->
                                val isSelected = selectedResolution == res
                                val isDisabled = res == "2K" || res == "4K"
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (isSelected) Lime else Color.Transparent)
                                        .clickable {
                                            if (isDisabled) {
                                                Toast.makeText(context, "Limited to FHD", Toast.LENGTH_SHORT).show()
                                            } else {
                                                selectedResolution = res
                                            }
                                        }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = res,
                                        color = when {
                                            isSelected -> Color.Black
                                            isDisabled -> Muted.copy(alpha = 0.45f)
                                            else -> Color.White
                                        },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Text(
                            text = "Frame rate",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PillBg)
                                .padding(4.dp)
                        ) {
                            listOf(24, 30, 60).forEach { fps ->
                                val isSelected = selectedFps == fps
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (isSelected) Lime else Color.Transparent)
                                        .clickable { selectedFps = fps }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = fps.toString(),
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Text(
                            text = "Aspect ratio",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AspectOption.entries.forEach { option ->
                                val isSelected = selectedAspect == option
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedAspect = option },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(PillBg)
                                            .border(
                                                width = if (isSelected) 2.dp else 0.dp,
                                                color = if (isSelected) Lime else Color.Transparent,
                                                shape = RoundedCornerShape(16.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val (w, h) = when (option) {
                                            AspectOption.R9_16 -> 26.dp to 42.dp
                                            AspectOption.R3_4 -> 32.dp to 40.dp
                                            AspectOption.R1_1 -> 38.dp to 38.dp
                                            AspectOption.R16_9 -> 44.dp to 26.dp
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(width = w, height = h)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (isSelected) Lime else Color.White)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = option.label,
                                        color = if (isSelected) Lime else Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // OVERLAY 2: "+" Popup Menu (Reels / Camera / gallery — Screenshot 3)
        if (showAddMenu) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showAddMenu = false }
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 142.dp)
                        .width(210.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {},
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xF5202028),
                    border = BorderStroke(1.dp, Color(0xFF32323E)),
                    shadowElevation = 14.dp
                ) {
                    Column(modifier = Modifier.padding(vertical = 10.dp)) {
                        AddMenuOptionRow(
                            label = "Reels",
                            iconContent = { ReelsBoxIcon(tint = Lime, modifier = Modifier.size(30.dp)) },
                            onClick = {
                                showAddMenu = false
                                addLayerMode = clip != null
                                picker.launch("video/*")
                            }
                        )
                        AddMenuOptionRow(
                            label = "Camera",
                            iconContent = { CameraRecordIcon(tint = Lime, modifier = Modifier.size(30.dp)) },
                            onClick = {
                                showAddMenu = false
                                Toast.makeText(context, "Camera capture", Toast.LENGTH_SHORT).show()
                            }
                        )
                        AddMenuOptionRow(
                            label = "gallery",
                            iconContent = { GalleryCardIcon(tint = Lime, modifier = Modifier.size(30.dp)) },
                            onClick = {
                                showAddMenu = false
                                addLayerMode = false
                                picker.launch("video/*")
                            }
                        )
                    }
                }
            }
        }
    }

    if (renameDialog) {
        AlertDialog(
            onDismissRequest = { renameDialog = false },
            title = { Text("Project name", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = projectTitle,
                    onValueChange = { projectTitle = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = { renameDialog = false }) {
                    Text("Save", color = Lime)
                }
            },
            containerColor = Panel
        )
    }

    if (showTextDialog) {
        AlertDialog(
            onDismissRequest = { showTextDialog = false },
            title = { Text("Text overlay", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = overlayText,
                    onValueChange = { overlayText = it },
                    placeholder = { Text("Type text...", color = Muted) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = { showTextDialog = false }) {
                    Text("Apply", color = Lime)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    overlayText = ""
                    showTextDialog = false
                }) {
                    Text("Clear", color = Muted)
                }
            },
            containerColor = Panel
        )
    }
}

@Composable
private fun TimelineTrackRow(
    track: TimelineTrack,
    frames: List<Bitmap>,
    progressFraction: Float,
    isMainTrack: Boolean,
    onToggleVisibility: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .background(TrackBg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left half (Eye toggle icon just like screenshot)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = 18.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                imageVector = if (track.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                contentDescription = "Toggle track",
                tint = if (track.visible) Muted else Muted.copy(alpha = 0.35f),
                modifier = Modifier
                    .size(18.dp)
                    .clickable(onClick = onToggleVisibility)
            )
        }

        // Right half (Filmstrip starting from center playhead)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(end = 26.dp, top = 2.dp, bottom = 2.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    if (track.uri != null && track.visible) CardDark else Color(0xFF1A1A22)
                )
                .border(
                    width = if (isMainTrack && track.uri != null) 1.dp else 0.dp,
                    color = if (isMainTrack && track.uri != null) Lime.copy(alpha = 0.6f) else Color.Transparent,
                    shape = RoundedCornerShape(6.dp)
                )
        ) {
            if (track.uri != null && track.visible) {
                if (frames.isNotEmpty()) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        frames.forEach { bmp ->
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Lime.copy(alpha = 0.16f))
                    )
                }

                // Subtle playback progress tint inside track
                if (progressFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction)
                            .background(Lime.copy(alpha = 0.18f))
                    )
                }
            }
        }
    }
}

@Composable
private fun EditsBottomToolItem(
    label: String,
    active: Boolean,
    iconContent: @Composable (Color) -> Unit,
    onClick: () -> Unit
) {
    val tint = if (active) Lime else Color.White
    Column(
        modifier = Modifier
            .width(62.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.height(26.dp),
            contentAlignment = Alignment.Center
        ) {
            iconContent(tint)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = if (active) Lime else Muted,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun AddMenuOptionRow(
    label: String,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        iconContent()
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// 6. EXPORT PROGRESS SCREEN (Exact Screenshot 4 with Black & Lime Green theme)
@Composable
private fun ExportProgressScreen(
    progress: Float,
    isDone: Boolean,
    thumbnail: Bitmap?,
    onCancel: () -> Unit,
    onDoneReturn: () -> Unit
) {
    val percentText = String.format(Locale.US, "%.1f%%", (progress * 100f).coerceIn(0f, 100f))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Dark)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(onClick = onCancel) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cancel export",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = if (isDone) "100%" else percentText,
            color = if (isDone) Lime else Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = if (isDone) {
                "Your video is saved and ready in My project."
            } else {
                "Please don't close the app. You can choose\nwhere to share your video next."
            },
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(Modifier.height(34.dp))

        // Phone-frame Preview with Animated Lime Green Bezel Progress
        Box(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .aspectRatio(0.56f),
            contentAlignment = Alignment.Center
        ) {
            // Outer Phone Bezel + Progress Stroke starting at top center
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 11.dp.toPx()
                val halfStroke = strokeW / 2f
                val corner = 34.dp.toPx()

                // Base dark grey rounded phone frame
                drawRoundRect(
                    color = Color(0xFF34353E),
                    topLeft = Offset(halfStroke, halfStroke),
                    size = Size(size.width - strokeW, size.height - strokeW),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = strokeW)
                )

                // Clockwise path starting at top-center
                val w = size.width - strokeW
                val h = size.height - strokeW
                val l = halfStroke
                val t = halfStroke
                val r = l + w
                val b = t + h
                val c = corner.coerceAtMost(minOf(w, h) / 2f)

                val borderPath = Path().apply {
                    moveTo(l + w / 2f, t)
                    lineTo(r - c, t)
                    quadraticTo(r, t, r, t + c)
                    lineTo(r, b - c)
                    quadraticTo(r, b, r - c, b)
                    lineTo(l + c, b)
                    quadraticTo(l, b, l, b - c)
                    lineTo(l, t + c)
                    quadraticTo(l, t, l + c, t)
                    lineTo(l + w / 2f, t)
                }

                val measure = PathMeasure()
                measure.setPath(borderPath, false)
                val totalLen = measure.length
                val activeLen = (totalLen * progress.coerceIn(0.015f, 1f))
                val progressPath = Path()
                measure.getSegment(0f, activeLen, progressPath, true)

                drawPath(
                    path = progressPath,
                    color = Lime,
                    style = Stroke(
                        width = strokeW,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            // Inner video thumbnail preview
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail.asImageBitmap(),
                        contentDescription = "Exporting preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.VideoLibrary,
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(30.dp))

        if (isDone) {
            Button(
                onClick = onDoneReturn,
                colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(48.dp)
            ) {
                Text("Done", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- Custom Crisp Vector Icons matching Edits screenshots ---

@Composable
private fun ClipCheckIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        // Back square
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.28f, size.height * 0.08f),
            size = Size(size.width * 0.64f, size.height * 0.64f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = stroke)
        )
        // Front filled square
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.08f, size.height * 0.28f),
            size = Size(size.width * 0.64f, size.height * 0.64f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        // Checkmark inside front square
        val check = Path().apply {
            moveTo(size.width * 0.24f, size.height * 0.60f)
            lineTo(size.width * 0.36f, size.height * 0.72f)
            lineTo(size.width * 0.56f, size.height * 0.48f)
        }
        drawPath(
            path = check,
            color = Dark,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun SocialLinkIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        drawRoundRect(
            color = tint,
            topLeft = Offset(stroke, stroke),
            size = Size(size.width - stroke * 2, size.height - stroke * 2),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.22f,
            center = center,
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = tint,
            radius = 1.6.dp.toPx(),
            center = Offset(size.width * 0.74f, size.height * 0.26f)
        )
    }
}

@Composable
private fun DoodleSquiggleIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.12f, size.height * 0.72f)
            cubicTo(
                size.width * 0.24f, size.height * 0.08f,
                size.width * 0.46f, size.height * 0.12f,
                size.width * 0.48f, size.height * 0.55f
            )
            cubicTo(
                size.width * 0.50f, size.height * 0.92f,
                size.width * 0.78f, size.height * 0.92f,
                size.width * 0.88f, size.height * 0.52f
            )
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun ReelsBoxIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.6.dp.toPx()
        drawRoundRect(
            color = tint,
            topLeft = Offset(stroke, stroke),
            size = Size(size.width - stroke * 2, size.height - stroke * 2),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            style = Stroke(width = stroke)
        )
        val triangle = Path().apply {
            moveTo(size.width * 0.40f, size.height * 0.32f)
            lineTo(size.width * 0.68f, size.height * 0.50f)
            lineTo(size.width * 0.40f, size.height * 0.68f)
            close()
        }
        drawPath(triangle, color = tint)
    }
}

@Composable
private fun CameraRecordIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.8.dp.toPx()
        drawCircle(
            color = tint,
            radius = size.minDimension / 2f - stroke,
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = tint,
            radius = size.minDimension * 0.24f
        )
    }
}

@Composable
private fun GalleryCardIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = tint,
            topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
            size = Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        val mountain = Path().apply {
            moveTo(size.width * 0.16f, size.height * 0.78f)
            lineTo(size.width * 0.40f, size.height * 0.48f)
            lineTo(size.width * 0.56f, size.height * 0.64f)
            lineTo(size.width * 0.70f, size.height * 0.52f)
            lineTo(size.width * 0.86f, size.height * 0.78f)
            close()
        }
        drawPath(mountain, color = Dark)
        drawCircle(
            color = Dark,
            radius = size.minDimension * 0.08f,
            center = Offset(size.width * 0.34f, size.height * 0.32f)
        )
    }
}

// --- Export & Media Helpers ---

private fun exportClipWithTransformer(
    context: Context,
    uri: Uri,
    start: Long,
    end: Long,
    onCompleted: (String) -> Unit,
    onError: (String) -> Unit
): Transformer? {
    return try {
        val folder = File(context.filesDir, "Clipora/Projects")
        if (!folder.exists()) folder.mkdirs()
        val output = File(folder, "Edits_" + System.currentTimeMillis() + ".mp4")
        val clipEnd = if (end > start) end else 0L
        val itemBuilder = MediaItem.Builder().setUri(uri)
        if (clipEnd > start) {
            itemBuilder.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(start)
                    .setEndPositionMs(clipEnd)
                    .build()
            )
        }
        val edited = EditedMediaItem.Builder(itemBuilder.build()).build()
        val transformer = Transformer.Builder(context)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(
                    composition: androidx.media3.transformer.Composition,
                    result: androidx.media3.transformer.ExportResult
                ) {
                    onCompleted(output.name)
                }

                override fun onError(
                    composition: androidx.media3.transformer.Composition,
                    result: androidx.media3.transformer.ExportResult,
                    exception: androidx.media3.transformer.ExportException
                ) {
                    onError(exception.message ?: "Unknown error")
                }
            })
            .build()
        transformer.start(edited, output.absolutePath)
        transformer
    } catch (error: Exception) {
        onError(error.message ?: "Export error")
        null
    }
}


private fun copyVideoIntoLocalProjects(context: Context, uri: Uri, title: String): ProjectItem? {
    return try {
        val folder = File(context.filesDir, "Clipora/Projects")
        if (!folder.exists() && !folder.mkdirs()) return null

        val sourceName = queryDisplayName(context, uri)
        val extension = sourceName.substringAfterLast('.', "mp4")
            .lowercase(Locale.US)
            .filter { it.isLetterOrDigit() }
            .ifBlank { "mp4" }
        val timestamp = System.currentTimeMillis()
        val output = File(folder, "Clipora_$timestamp.$extension")

        context.contentResolver.openInputStream(uri)?.use { input ->
            output.outputStream().use { destination -> input.copyTo(destination) }
        } ?: return null

        ProjectItem(
            id = output.absolutePath,
            title = title.ifBlank { output.nameWithoutExtension },
            uri = Uri.fromFile(output),
            timestampMs = output.lastModified(),
            sizeBytes = output.length()
        )
    } catch (_: Exception) {
        null
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String {
    if (uri.scheme == "file") return File(uri.path.orEmpty()).name
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index).orEmpty() else "video.mp4"
            } else "video.mp4"
        } ?: "video.mp4"
    } catch (_: Exception) {
        "video.mp4"
    }
}

private fun loadExportedProjects(context: Context): List<ProjectItem> {
    val folder = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "Clipora")
    if (!folder.exists() || !folder.isDirectory) return emptyList()
    return folder.listFiles()
        ?.filter { it.isFile && it.extension.equals("mp4", ignoreCase = true) }
        ?.sortedByDescending { it.lastModified() }
        ?.map { file ->
            ProjectItem(
                id = file.absolutePath,
                title = file.nameWithoutExtension,
                uri = Uri.fromFile(file),
                timestampMs = file.lastModified(),
                sizeBytes = file.length()
            )
        } ?: emptyList()
}

private fun extractVideoThumbnail(context: Context, uri: Uri): Bitmap? {
    val retriever = MediaMetadataRetriever()
    return try {
        if (uri.scheme == "file" && uri.path != null) {
            retriever.setDataSource(uri.path)
        } else {
            retriever.setDataSource(context, uri)
        }
        retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
    } catch (_: Exception) {
        null
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }
}

private fun extractFilmstripFrames(context: Context, uri: Uri, count: Int): List<Bitmap> {
    val retriever = MediaMetadataRetriever()
    val result = mutableListOf<Bitmap>()
    try {
        if (uri.scheme == "file" && uri.path != null) {
            retriever.setDataSource(uri.path)
        } else {
            retriever.setDataSource(context, uri)
        }
        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 3000L
        val stepUs = ((durationMs.coerceAtLeast(1000L) * 1000L) / count.coerceAtLeast(1))
        for (i in 0 until count) {
            val frame = retriever.getFrameAtTime(i * stepUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            if (frame != null) {
                val scaled = Bitmap.createScaledBitmap(frame, 90, 90, false)
                if (scaled != frame) frame.recycle()
                result.add(scaled)
            }
        }
    } catch (_: Exception) {
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }
    return result
}

private fun getUriSizeBytes(context: Context, uri: Uri): Long {
    if (uri.scheme == "file" && uri.path != null) {
        return File(uri.path!!).length()
    }
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (index >= 0) cursor.getLong(index) else 0L
            } else 0L
        } ?: 0L
    } catch (_: Exception) {
        0L
    }
}

private fun formatRelativeTime(timestampMs: Long): String {
    val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    val minutes = diffMs / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    val weeks = days / 7L
    return when {
        minutes < 2 -> "Now"
        minutes < 60 -> "${minutes}m"
        hours < 24 -> "${hours}h"
        days < 7 -> "${days}d"
        else -> "${weeks}w"
    }
}

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 10.0) {
        String.format(Locale.US, "%.0f MB", mb)
    } else {
        String.format(Locale.US, "%.1f MB", mb)
    }
}

private fun formatTime(milliseconds: Long): String {
    val seconds = (milliseconds.coerceAtLeast(0L) / 1000L).toInt()
    return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)
}
