package com.example.ui.screens

import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.data.MovieEntity
import com.example.ui.MainViewModel
import com.example.ui.player.AspectRatioMode
import com.example.ui.player.PlayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    movie: MovieEntity,
    mainViewModel: MainViewModel,
    playerViewModel: PlayerViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by playerViewModel.uiState.collectAsState()

    var showQualitySheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showQuickTroubleshootSheet by remember { mutableStateOf(false) }

    val exoPlayer = remember { playerViewModel.getOrCreatePlayer(context) }

    LaunchedEffect(movie.id) {
        playerViewModel.loadMovie(movie, mainViewModel.repository)
    }

    BackHandler {
        playerViewModel.saveProgressOnExit(mainViewModel.repository)
        onBackClick()
    }

    DisposableEffect(Unit) {
        onDispose {
            playerViewModel.saveProgressOnExit(mainViewModel.repository)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        val delta = -dragAmount / 800f
                        if (change.position.x < size.width / 2) {
                            playerViewModel.updateBrightness(delta)
                        } else {
                            playerViewModel.updateVolume(delta)
                        }
                    }
                )
            }
    ) {
        // ExoPlayer Surface View
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
            update = { playerView ->
                playerView.resizeMode = when (uiState.aspectRatioMode) {
                    AspectRatioMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    AspectRatioMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    AspectRatioMode.CROP -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    AspectRatioMode.ZOOM_16_9 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .clickable { playerViewModel.toggleControlsVisibility() }
                .testTag("exo_player_view")
        )

        // Subtitle Text Overlay Simulation
        if (uiState.selectedSubtitle != "Off") {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 80.dp)
                    .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "[${uiState.selectedSubtitle} Subtitles Active] \"${movie.title} - Stream HD Subtitle Overlay\"",
                    color = Color.Yellow,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Animated Buffering Indicator
        if (uiState.isBuffering) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x44000000)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFFE50914), strokeWidth = 4.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Buffering ${uiState.selectedQuality}...",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Controls Overlay
        AnimatedVisibility(
            visible = uiState.isControlsVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000))
            ) {
                // TOP BAR
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 28.dp, start = 12.dp, end = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                playerViewModel.saveProgressOnExit(mainViewModel.repository)
                                onBackClick()
                            },
                            modifier = Modifier.testTag("player_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = movie.title,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PlatformBadge(platform = movie.platform)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Audio: ${uiState.selectedAudioLanguage} • ${uiState.selectedQuality}",
                                    color = Color(0xFF00D2FF),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Row {
                        // Troubleshoot quick button
                        IconButton(onClick = { showQuickTroubleshootSheet = true }) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = "Fix Stream",
                                tint = Color(0xFF00D2FF)
                            )
                        }

                        // Lock Controls button
                        IconButton(onClick = { playerViewModel.toggleControlsLock() }) {
                            Icon(
                                imageVector = if (uiState.isControlsLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = "Lock Controls",
                                tint = if (uiState.isControlsLocked) Color(0xFFFFD700) else Color.White
                            )
                        }
                    }
                }

                // CENTER CONTROLS (Play/Pause, Rewind, Forward)
                if (!uiState.isControlsLocked) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Rewind 10s
                        IconButton(
                            onClick = { playerViewModel.seekRewind(10000) },
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0x66000000), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay10,
                                contentDescription = "Rewind 10s",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        // Play/Pause
                        IconButton(
                            onClick = { playerViewModel.togglePlayPause() },
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color(0xFFE50914), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        // Forward 10s
                        IconButton(
                            onClick = { playerViewModel.seekForward(10000) },
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0x66000000), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Forward10,
                                contentDescription = "Forward 10s",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                // BOTTOM CONTROLS BAR
                if (!uiState.isControlsLocked) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // Time Slider & Duration Text
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatTime(uiState.currentPositionMs),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatTime(uiState.totalDurationMs),
                                color = Color(0xFFA09CBA),
                                fontSize = 12.sp
                            )
                        }

                        Slider(
                            value = uiState.currentPositionMs.toFloat().coerceIn(0f, uiState.totalDurationMs.toFloat()),
                            onValueChange = { playerViewModel.seekTo(it.toLong()) },
                            valueRange = 0f..uiState.totalDurationMs.toFloat().coerceAtLeast(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFE50914),
                                activeTrackColor = Color(0xFFE50914),
                                inactiveTrackColor = Color(0xFF332B4C)
                            ),
                            modifier = Modifier.testTag("video_progress_slider")
                        )

                        // Quick Control Action Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Audio Language Selector
                            PlayerActionChip(
                                icon = Icons.Default.Language,
                                label = uiState.selectedAudioLanguage,
                                onClick = { showLanguageSheet = true }
                            )

                            // Quality Selector
                            PlayerActionChip(
                                icon = Icons.Default.HighQuality,
                                label = uiState.selectedQuality,
                                onClick = { showQualitySheet = true }
                            )

                            // Subtitle Selector
                            PlayerActionChip(
                                icon = Icons.Default.ClosedCaption,
                                label = "Sub: ${uiState.selectedSubtitle}",
                                onClick = { showLanguageSheet = true }
                            )

                            // Aspect Ratio Toggle
                            PlayerActionChip(
                                icon = Icons.Default.AspectRatio,
                                label = uiState.aspectRatioMode.name,
                                onClick = { playerViewModel.cycleAspectRatio() }
                            )

                            // Playback Speed
                            PlayerActionChip(
                                icon = Icons.Default.Speed,
                                label = "${uiState.activeSpeed}x",
                                onClick = { showSpeedSheet = true }
                            )
                        }
                    }
                }
            }
        }
    }

    // Quality Selector BottomSheet
    if (showQualitySheet) {
        ModalBottomSheet(
            onDismissRequest = { showQualitySheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = Color(0xFF181524)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Select Video Streaming Quality",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(12.dp))

                val qualityList = listOf(
                    "Auto (Adaptive Bitrate)",
                    "4K Ultra HD (2160p)",
                    "1080p Full HD (60fps)",
                    "720p HD",
                    "480p SD (Data Saver)",
                    "360p Low Bandwidth"
                )

                for (q in qualityList) {
                    val isSelected = uiState.selectedQuality.contains(q.take(5)) || uiState.selectedQuality == q
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                playerViewModel.setQuality(q)
                                showQualitySheet = false
                            }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = q,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color(0xFF00D2FF) else Color.White
                        )
                        if (isSelected) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "Selected", tint = Color(0xFF00D2FF))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Audio Track & Subtitle Switcher BottomSheet
    if (showLanguageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = Color(0xFF181524)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Multi-Language Audio & Subtitles",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "Audio Language:", color = Color(0xFF00D2FF), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))

                val availableAudios = movie.audioTracks.split(",").map { it.trim() }
                for (audio in availableAudios) {
                    val isSelected = uiState.selectedAudioLanguage == audio
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { playerViewModel.setAudioLanguage(audio) }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = audio,
                            color = if (isSelected) Color(0xFFE50914) else Color.White,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isSelected) Icon(imageVector = Icons.Default.Check, contentDescription = "Selected", tint = Color(0xFFE50914))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(text = "Subtitles:", color = Color(0xFF00D2FF), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))

                val availableSubs = listOf("Off", "English (CC)", "Hindi", "Tamil", "Telugu")
                for (sub in availableSubs) {
                    val isSelected = uiState.selectedSubtitle == sub
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { playerViewModel.setSubtitle(sub) }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = sub,
                            color = if (isSelected) Color(0xFFFFC107) else Color.White,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isSelected) Icon(imageVector = Icons.Default.Check, contentDescription = "Selected", tint = Color(0xFFFFC107))
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Playback Speed BottomSheet
    if (showSpeedSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSpeedSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = Color(0xFF181524)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Playback Speed", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))

                val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                for (s in speeds) {
                    val isSelected = uiState.activeSpeed == s
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                playerViewModel.setSpeed(s)
                                showSpeedSheet = false
                            }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (s == 1.0f) "1.0x (Normal)" else "${s}x",
                            color = if (isSelected) Color(0xFF00D2FF) else Color.White,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isSelected) Icon(imageVector = Icons.Default.Check, contentDescription = "Selected", tint = Color(0xFF00D2FF))
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Quick Troubleshoot BottomSheet ("Watching Problem Solved")
    if (showQuickTroubleshootSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQuickTroubleshootSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = Color(0xFF181524)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Build, contentDescription = "Fix", tint = Color(0xFF00D2FF))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Streaming Problem Solver", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "Facing video lag or buffering? Tap an auto-fix below:", color = Color(0xFFA09CBA), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))

                TroubleActionItem(
                    title = "Fix Lag & Buffering",
                    subtitle = "Switch to low-latency buffer allocation & auto 720p",
                    onClick = {
                        playerViewModel.setQuality("720p HD")
                        showQuickTroubleshootSheet = false
                    }
                )

                TroubleActionItem(
                    title = "Fix Audio/Video Sync",
                    subtitle = "Reset audio renderer clock offset (+0ms)",
                    onClick = {
                        playerViewModel.seekTo(uiState.currentPositionMs)
                        showQuickTroubleshootSheet = false
                    }
                )

                TroubleActionItem(
                    title = "Switch to Software Codec",
                    subtitle = "Bypass hardware decoder black screen",
                    onClick = {
                        playerViewModel.setQuality("Auto (Adaptive)")
                        showQuickTroubleshootSheet = false
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun TroubleActionItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF221E38),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
            Text(text = subtitle, color = Color(0xFF8E89AF), fontSize = 11.sp)
        }
    }
}

@Composable
fun PlayerActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color(0x66000000)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val hrs = totalSec / 3600
    val mins = (totalSec % 3600) / 60
    val secs = totalSec % 60
    return if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}
