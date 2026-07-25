package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddMovieScreen(
    viewModel: MainViewModel,
    onMovieAdded: () -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf("Netflix") }
    var genre by remember { mutableStateOf("Action") }
    var videoUrl by remember { mutableStateOf("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4") }
    var posterUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=800&auto=format&fit=crop&q=80") }
    var description by remember { mutableStateOf("") }
    var durationMinutes by remember { mutableStateOf("120") }

    val selectedLanguages = remember { mutableStateOf(setOf("Hindi", "English")) }
    val availableLanguages = listOf("Hindi", "English", "Telugu", "Tamil", "Malayalam", "Bengali")
    val availablePlatforms = listOf("Netflix", "Prime Video", "JioCinema", "Disney+ Hotstar", "SonyLIV", "Custom Stream")
    val availableGenres = listOf("Action", "Sci-Fi", "Drama", "Comedy", "Thriller", "Romance")

    var showSuccessBanner by remember { mutableStateOf(false) }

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
                    imageVector = Icons.Default.Movie,
                    contentDescription = "Add Movie",
                    tint = Color(0xFFE50914),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Add Custom Movie / Video",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Add your own streaming link, custom poster & multi-language details.",
                        fontSize = 12.sp,
                        color = Color(0xFFA09CBA)
                    )
                }
            }
        }

        // Live Preview Card
        item {
            Text(
                text = "Live Poster Preview",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00D2FF)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF181524))
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .width(90.dp)
                            .fillMaxSize()
                    ) {
                        AsyncImage(
                            model = posterUrl.ifBlank { "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=800&auto=format&fit=crop&q=80" },
                            contentDescription = "Poster Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(12.dp)
                    ) {
                        PlatformBadge(platform = selectedPlatform)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = title.ifBlank { "Movie Title Preview" },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "$genre • ${selectedLanguages.value.joinToString(", ").ifBlank { "Hindi" }}",
                            fontSize = 11.sp,
                            color = Color(0xFF8E89AF)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = description.ifBlank { "Short movie storyline and streaming synopsis." },
                            fontSize = 11.sp,
                            color = Color(0xFFB0ACCE),
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Form Fields
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Movie / Web Series Title") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("movie_title_input"),
                singleLine = true,
                colors = customTextFieldColors()
            )
        }

        // Platform Selection
        item {
            Text(
                text = "Select OTT Platform Tag:",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (platform in availablePlatforms) {
                    val isSelected = selectedPlatform == platform
                    Surface(
                        onClick = { selectedPlatform = platform },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) Color(0xFFE50914) else Color(0xFF181524),
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2B2642))
                    ) {
                        Text(
                            text = platform,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Multi-Language Selection
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = "Language",
                    tint = Color(0xFF00A8E1),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Audio & Subtitle Languages (Select all available):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (lang in availableLanguages) {
                    val isChecked = selectedLanguages.value.contains(lang)
                    Surface(
                        onClick = {
                            val newSet = selectedLanguages.value.toMutableSet()
                            if (isChecked) newSet.remove(lang) else newSet.add(lang)
                            selectedLanguages.value = newSet
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isChecked) Color(0xFF00A8E1) else Color(0xFF181524),
                        border = if (isChecked) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2B2642))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isChecked) {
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
                                fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Genre Selection
        item {
            Text(
                text = "Select Genre:",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (g in availableGenres) {
                    val isSelected = genre == g
                    Surface(
                        onClick = { genre = g },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) Color(0xFF6C5CE7) else Color(0xFF181524),
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2B2642))
                    ) {
                        Text(
                            text = g,
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Video URL Input
        item {
            OutlinedTextField(
                value = videoUrl,
                onValueChange = { videoUrl = it },
                label = { Text("Streaming Video URL (MP4 / HLS .m3u8)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_url_input"),
                singleLine = true,
                colors = customTextFieldColors()
            )
        }

        // Preset Sample Video URLs Quick Buttons
        item {
            Text(
                text = "Quick Sample Streams:",
                fontSize = 11.sp,
                color = Color(0xFFA09CBA)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SampleStreamChip("Big Buck Bunny") {
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
                }
                SampleStreamChip("Tears of Steel") {
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
                }
                SampleStreamChip("Sintel Sci-Fi") {
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
                }
            }
        }

        // Poster Image URL Input
        item {
            OutlinedTextField(
                value = posterUrl,
                onValueChange = { posterUrl = it },
                label = { Text("Poster Image / Cover Art URL") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("poster_url_input"),
                singleLine = true,
                colors = customTextFieldColors()
            )
        }

        // Description Input
        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Movie Storyline / Synopsis") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("description_input"),
                minLines = 2,
                maxLines = 4,
                colors = customTextFieldColors()
            )
        }

        // Duration Input
        item {
            OutlinedTextField(
                value = durationMinutes,
                onValueChange = { durationMinutes = it },
                label = { Text("Duration (Minutes)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("duration_input"),
                singleLine = true,
                colors = customTextFieldColors()
            )
        }

        // Save Button
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    viewModel.addCustomMovie(
                        title = title,
                        platform = selectedPlatform,
                        genre = genre,
                        languages = selectedLanguages.value.joinToString(", "),
                        videoUrl = videoUrl,
                        posterUrl = posterUrl,
                        description = description,
                        durationMinutes = durationMinutes.toIntOrNull() ?: 120
                    )
                    showSuccessBanner = true
                    onMovieAdded()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_movie_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Save",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save & Add to OTT Catalog",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun SampleStreamChip(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF221E38)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color(0xFF00D2FF),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun customTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color(0xFF181524),
    unfocusedContainerColor = Color(0xFF181524),
    focusedBorderColor = Color(0xFFE50914),
    unfocusedBorderColor = Color(0xFF2B2642),
    focusedLabelColor = Color(0xFF00D2FF),
    unfocusedLabelColor = Color(0xFF8E89AF),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White
)
