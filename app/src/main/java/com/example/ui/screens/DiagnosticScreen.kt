package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SyncProblem
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.diagnostics.DiagnosticViewModel

@Composable
fun DiagnosticScreen(
    diagnosticViewModel: DiagnosticViewModel,
    modifier: Modifier = Modifier
) {
    val state by diagnosticViewModel.uiState.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D0B14)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = "Diagnostic",
                    tint = Color(0xFF00D2FF),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Watching Problem Solved & Diagnostics",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Diagnose network speed, fix video lag, audio sync & clear buffer cache.",
                        fontSize = 12.sp,
                        color = Color(0xFFA09CBA)
                    )
                }
            }
        }

        // Live Speed Test Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF181524))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = "Speed",
                                tint = Color(0xFF00A8E1)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Network Speed & Bandwidth Tester",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        Button(
                            onClick = { diagnosticViewModel.runNetworkSpeedTest() },
                            enabled = !state.isTestingNetwork,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A8E1)),
                            modifier = Modifier.testTag("run_speed_test_btn")
                        ) {
                            if (state.isTestingNetwork) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Test",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Test Speed", fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MetricBox(
                            title = "Download Speed",
                            value = "${state.downloadSpeedMbps} Mbps",
                            color = Color(0xFF00D2FF)
                        )
                        MetricBox(
                            title = "Ping / Latency",
                            value = "${state.pingMs} ms",
                            color = Color(0xFFFFC107)
                        )
                        MetricBox(
                            title = "Max Stream Quality",
                            value = state.estimatedMaxQuality,
                            color = Color(0xFFE50914)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Status: ${state.networkQualityRating}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFA09CBA)
                    )
                }
            }
        }

        // Auto-Fix Troubleshooter Wizards
        item {
            Text(
                text = "Auto-Fix Common Watching Problems",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        item {
            ProblemSolverCard(
                icon = Icons.Default.NetworkCheck,
                title = "Solve Video Buffering & Freeze Lag",
                description = "Increases ExoPlayer buffer allocation & enables adaptive streaming.",
                buttonText = "Fix Buffering",
                onClick = { diagnosticViewModel.solveBufferingProblem() },
                testTag = "fix_buffering_btn"
            )
        }

        item {
            ProblemSolverCard(
                icon = Icons.Default.SyncProblem,
                title = "Solve Audio / Video Lip Sync Issue",
                description = "Resets hardware audio track clock and synchronizes timestamp offset.",
                buttonText = "Fix Audio Sync",
                onClick = { diagnosticViewModel.solveAudioSyncProblem() },
                testTag = "fix_audio_sync_btn"
            )
        }

        item {
            ProblemSolverCard(
                icon = Icons.Default.Tv,
                title = "Solve Black Screen / Codec Error",
                description = "Switches to Fallback Software H.264/HEVC decoder pipeline.",
                buttonText = "Fix Black Screen",
                onClick = { diagnosticViewModel.solveBlackScreenProblem() },
                testTag = "fix_black_screen_btn"
            )
        }

        item {
            ProblemSolverCard(
                icon = Icons.Default.CleaningServices,
                title = "Clear Video Stream Cache",
                description = "Frees up temporary streaming buffer files (${String.format("%.1f", state.cacheSizeMb)} MB).",
                buttonText = "Clear Cache",
                onClick = { diagnosticViewModel.clearPlaybackCache() },
                testTag = "clear_cache_btn"
            )
        }

        // Live Fix Terminal Output Log
        if (state.activeFixLog.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF100D1C))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Log",
                                tint = Color(0xFF00FF88),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Diagnostic Fix Log",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00FF88)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        for (log in state.activeFixLog) {
                            Text(
                                text = log,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFFD0CBE8)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun MetricBox(title: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color(0xFF221D33), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(text = title, fontSize = 10.sp, color = Color(0xFFA09CBA))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun ProblemSolverCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF181524))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF26203A),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = title, tint = Color(0xFF00D2FF))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = description, fontSize = 11.sp, color = Color(0xFF8E89AF))
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914)),
                modifier = Modifier.testTag(testTag)
            ) {
                Text(text = buttonText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
