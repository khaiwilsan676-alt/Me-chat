package com.edits.app

import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Transformer
import java.io.File
import java.util.Locale

private val Dark = Color(0xFF101014)
private val Panel = Color(0xFF1D1D24)
private val Lime = Color(0xFFB9F36B)
private val Muted = Color(0xFF9999A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(16, 16, 20)
        window.navigationBarColor = android.graphics.Color.rgb(16, 16, 20)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Dark, surface = Panel, primary = Lime,
                onPrimary = Color.Black, onBackground = Color.White, onSurface = Color.White
            )) { EditsEditor() }
        }
    }
}

@Composable
private fun EditsEditor() {
    val context = LocalContext.current
    var clip by remember { mutableStateOf<Uri?>(null) }
    var duration by remember { mutableLongStateOf(0L) }
    var trimStart by remember { mutableLongStateOf(0L) }
    var trimEnd by remember { mutableLongStateOf(0L) }
    var speed by remember { mutableFloatStateOf(1f) }
    var exporting by remember { mutableStateOf(false) }
    var projectTitle by remember { mutableStateOf("Untitled project") }
    var rename by remember { mutableStateOf(false) }

    val player = remember { ExoPlayer.Builder(context).build() }
    DisposableEffect(Unit) { onDispose { player.release() } }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            clip = uri
            duration = 0L
            trimStart = 0L
            trimEnd = 0L
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.playWhenReady = false
            player.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_READY && player.duration > 0) {
                        duration = player.duration
                        trimEnd = player.duration
                    }
                }
            })
        }
    }

    Column(Modifier.fillMaxSize().background(Dark).padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 15.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("CLIPORA", color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                TextButton(onClick = { rename = true }, contentPadding = PaddingValues(0.dp)) {
                    Text(projectTitle, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Button(
                onClick = {
                    val uri = clip
                    if (uri == null) picker.launch("video/*")
                    else exportClip(context, uri, trimStart, trimEnd, { exporting = it })
                },
                enabled = !exporting,
                colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Color.Black),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.FileDownload, null)
                Spacer(Modifier.width(5.dp))
                Text(if (exporting) "Exporting" else "Export")
            }
        }

        Box(Modifier.fillMaxWidth().weight(1f).background(Color.Black, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
            if (clip != null) {
                AndroidView(
                    factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } },
                    update = { it.player = player },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.VideoLibrary, null, tint = Muted, modifier = Modifier.size(52.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Your video preview", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Import a clip to start editing", color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = { picker.launch("video/*") }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Color.Black)) {
                        Icon(Icons.Default.Add, null)
                        Text("  Add video")
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("TIMELINE", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text(formatTime(player.currentPosition) + " / " + formatTime(duration), color = Color.White, fontSize = 12.sp)
        }
        Spacer(Modifier.height(9.dp))
        Row(Modifier.fillMaxWidth().height(66.dp).background(Panel, RoundedCornerShape(12.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.VideoLibrary, null, tint = Lime)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(if (clip == null) "No clips yet" else "Main video clip", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(if (clip == null) "Import media to begin" else "Duration  " + formatTime(duration), color = Muted, fontSize = 11.sp)
            }
            TextButton(onClick = { picker.launch("video/*") }) { Text("＋ Add", color = Lime) }
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            EditorTool("Trim", Icons.Default.ContentCut) {
                if (clip != null) Toast.makeText(context, "Use the trim sliders below.", Toast.LENGTH_SHORT).show()
                else picker.launch("video/*")
            }
            EditorTool("Speed", Icons.Default.Speed) {
                speed = if (speed >= 2f) 0.5f else speed + 0.5f
                player.playbackParameters = PlaybackParameters(speed)
            }
            EditorTool("Music", Icons.Default.MusicNote) {
                Toast.makeText(context, "Music track editing is planned for the next editor milestone.", Toast.LENGTH_SHORT).show()
            }
            EditorTool("Text", Icons.Default.TextFields) {
                Toast.makeText(context, "Text overlays are planned for the next editor milestone.", Toast.LENGTH_SHORT).show()
            }
            EditorTool("Replace", Icons.Default.VideoLibrary) { picker.launch("video/*") }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Trim start  " + formatTime(trimStart), color = Muted, fontSize = 12.sp)
            Text("Trim end  " + formatTime(trimEnd), color = Muted, fontSize = 12.sp)
        }
        Slider(
            value = trimStart.toFloat(),
            onValueChange = { trimStart = it.toLong().coerceIn(0L, (trimEnd - 500L).coerceAtLeast(0L)) },
            valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
            enabled = clip != null,
            colors = SliderDefaults.colors(thumbColor = Lime, activeTrackColor = Lime)
        )
        Slider(
            value = trimEnd.toFloat(),
            onValueChange = { trimEnd = it.toLong().coerceIn((trimStart + 500L).coerceAtMost(duration), duration) },
            valueRange = 1f..duration.coerceAtLeast(1L).toFloat(),
            enabled = clip != null,
            colors = SliderDefaults.colors(thumbColor = Lime, activeTrackColor = Lime)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Preview speed", color = Muted, fontSize = 12.sp)
            Text(String.format(Locale.US, "%.1fx", speed), color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(value = speed, onValueChange = {
            speed = it
            player.playbackParameters = PlaybackParameters(it)
        }, valueRange = 0.5f..2f, steps = 2, enabled = clip != null,
            colors = SliderDefaults.colors(thumbColor = Lime, activeTrackColor = Lime))
        Spacer(Modifier.height(8.dp))
    }

    if (rename) {
        AlertDialog(
            onDismissRequest = { rename = false },
            title = { Text("Project name") },
            text = { OutlinedTextField(value = projectTitle, onValueChange = { projectTitle = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = { rename = false }) { Text("Save", color = Lime) } },
            containerColor = Panel
        )
    }
}

@Composable
private fun EditorTool(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, action: () -> Unit) {
    Surface(onClick = action, color = Panel, shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.width(76.dp).padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Lime)
            Spacer(Modifier.height(5.dp))
            Text(label, color = Color.White, fontSize = 11.sp)
        }
    }
}

private fun exportClip(context: android.content.Context, uri: Uri, start: Long, end: Long, onBusy: (Boolean) -> Unit) {
    try {
        val folder = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "Clipora")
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
                override fun onCompleted(composition: androidx.media3.transformer.Composition, result: androidx.media3.transformer.ExportResult) {
                    onBusy(false)
                    Toast.makeText(context, "Export complete: " + output.name + ". Saved in Android/data/com.edits.app/files/Movies/Edits", Toast.LENGTH_LONG).show()
                }
                override fun onError(composition: androidx.media3.transformer.Composition, result: androidx.media3.transformer.ExportResult, exception: androidx.media3.transformer.ExportException) {
                    onBusy(false)
                    Toast.makeText(context, "Export failed: " + exception.message, Toast.LENGTH_LONG).show()
                }
            })
            .build()
        onBusy(true)
        transformer.start(edited, output.absolutePath)
    } catch (error: Exception) {
        onBusy(false)
        Toast.makeText(context, "Export error: " + error.message, Toast.LENGTH_LONG).show()
    }
}

private fun formatTime(milliseconds: Long): String {
    val seconds = (milliseconds.coerceAtLeast(0L) / 1000L).toInt()
    return String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)
}
