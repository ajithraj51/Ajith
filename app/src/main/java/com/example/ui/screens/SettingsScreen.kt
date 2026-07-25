package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    mainViewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val settings by mainViewModel.userSettings.collectAsState()
    val settingsManager = mainViewModel.settingsManager

    val availableLanguages = listOf("Hindi", "English", "Telugu", "Tamil", "Malayalam", "Bengali")
    val availableQualities = listOf(
        "Auto (Adaptive 1080p)",
        "4K Ultra HD (2160p)",
        "1080p Full HD",
        "720p HD",
        "Data Saver 480p"
    )
    val availableBufferSizes = listOf("Balanced (Default)", "Low Latency (Fast Load)", "High Buffering (Slow Net)")
    val availableSubSizes = listOf("Small", "Medium", "Large")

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
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color(0xFF00D2FF),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "App Settings & Preferences",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Set default audio language, streaming quality & playback behavior.",
                        fontSize = 12.sp,
                        color = Color(0xFFA09CBA)
                    )
                }
            }
        }

        // Language Change Setting Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF181524))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Language",
                            tint = Color(0xFF00A8E1)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Default Audio & Subtitle Language",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "App will automatically prioritize your selected audio track when playing OTT streams.",
                        fontSize = 11.sp,
                        color = Color(0xFF8E89AF)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (lang in availableLanguages) {
                            val isSelected = settings.defaultLanguage == lang
                            Surface(
                                onClick = { settingsManager.updateLanguage(lang) },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) Color(0xFF00A8E1) else Color(0xFF231E38),
                                modifier = Modifier.testTag("setting_lang_$lang")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = lang,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quality Change Setting Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF181524))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HighQuality,
                            contentDescription = "Quality",
                            tint = Color(0xFFE50914)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Default Video Streaming Quality",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Choose preferred resolution for cellular data and Wi-Fi streaming.",
                        fontSize = 11.sp,
                        color = Color(0xFF8E89AF)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    for (q in availableQualities) {
                        val isSelected = settings.defaultQuality == q
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { settingsManager.updateQuality(q) }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = q,
                                color = if (isSelected) Color(0xFFE50914) else Color.White,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color(0xFFE50914)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Buffer & Performance Tuning Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF181524))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = "Hardware",
                            tint = Color(0xFF00D2FF)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Playback & Hardware Acceleration",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    // Hardware Decoder Switch
                    SettingToggleRow(
                        title = "Hardware Video Acceleration",
                        subtitle = "Uses GPU hardware decoder (H.264/HEVC/AV1) for smooth playback.",
                        checked = settings.hardwareDecoder,
                        onCheckedChange = { settingsManager.updateHardwareDecoder(it) }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Auto-Fix Buffering Switch
                    SettingToggleRow(
                        title = "Auto-Fix Buffering on Slow Net",
                        subtitle = "Automatically drops stream resolution when network connection drops.",
                        checked = settings.autoFixBuffering,
                        onCheckedChange = { settingsManager.updateAutoFixBuffering(it) }
                    )
                }
            }
        }

        // Subtitle & Display Style
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF181524))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ClosedCaption,
                            contentDescription = "Subtitles",
                            tint = Color(0xFFFFC107)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Subtitle Text Size",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (size in availableSubSizes) {
                            val isSelected = settings.subtitleSize == size
                            Surface(
                                onClick = { settingsManager.updateSubtitleSize(size) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0xFFFFC107) else Color(0xFF231E38)
                            ) {
                                Text(
                                    text = size,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // About CineStream App
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF181524))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = "About", tint = Color(0xFF00D2FF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "About CineStream OTT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "CineStream Multi-OTT Player v2.5.0", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(text = "Supports Netflix, Prime Video, JioCinema, Hotstar, SonyLIV & custom web video streams.", fontSize = 11.sp, color = Color(0xFF8E89AF))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = subtitle, fontSize = 11.sp, color = Color(0xFF8E89AF))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFFE50914),
                uncheckedThumbColor = Color(0xFF8E89AF),
                uncheckedTrackColor = Color(0xFF26213A)
            )
        )
    }
}
