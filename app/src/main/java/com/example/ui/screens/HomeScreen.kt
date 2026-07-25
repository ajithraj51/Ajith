package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MovieEntity
import com.example.ui.MainViewModel

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onMovieSelected: (MovieEntity) -> Unit,
    onNavigateToAddMovie: () -> Unit,
    modifier: Modifier = Modifier
) {
    val movies by viewModel.filteredMovies.collectAsState()
    val continueWatching by viewModel.continueWatchingMovies.collectAsState()
    val selectedPlatform by viewModel.selectedPlatform.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val platforms = listOf("All", "Netflix", "Prime Video", "JioCinema", "Disney+ Hotstar", "SonyLIV")
    val languages = listOf("All", "Hindi", "English", "Telugu", "Tamil", "Malayalam", "Bengali")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D0B14)),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // App Header
        item {
            HeaderSection(
                searchQuery = searchQuery,
                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                onAddClick = onNavigateToAddMovie
            )
        }

        // Platform Filter Row
        item {
            PlatformFilterSection(
                platforms = platforms,
                selectedPlatform = selectedPlatform,
                onSelectPlatform = { viewModel.setPlatformFilter(it) }
            )
        }

        // Multi-Language Filter Row
        item {
            LanguageFilterSection(
                languages = languages,
                selectedLanguage = selectedLanguage,
                onSelectLanguage = { viewModel.setLanguageFilter(it) }
            )
        }

        // Hero Featured Carousel / Banner
        if (movies.isNotEmpty() && searchQuery.isBlank() && selectedPlatform == "All") {
            val featuredMovie = movies.first()
            item {
                FeaturedBannerCard(
                    movie = featuredMovie,
                    onPlayClick = { onMovieSelected(featuredMovie) },
                    onFavoriteToggle = { viewModel.toggleFavorite(featuredMovie.id, featuredMovie.isFavorite) }
                )
            }
        }

        // Continue Watching Row
        if (continueWatching.isNotEmpty() && searchQuery.isBlank()) {
            item {
                SectionHeader(title = "Continue Watching")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(continueWatching, key = { "cw_${it.id}" }) { movie ->
                        ContinueWatchingCard(
                            movie = movie,
                            onClick = { onMovieSelected(movie) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Filtered Movies List Header
        item {
            SectionHeader(
                title = if (searchQuery.isNotBlank()) "Search Results (${movies.size})"
                else if (selectedPlatform != "All" || selectedLanguage != "All") "Filtered Catalog (${movies.size})"
                else "Trending Movies & Shows"
            )
        }

        // Movies Grid / List Items
        if (movies.isEmpty()) {
            item {
                EmptyMoviesState(
                    onResetFilter = {
                        viewModel.setPlatformFilter("All")
                        viewModel.setLanguageFilter("All")
                        viewModel.setSearchQuery("")
                    },
                    onAddMovie = onNavigateToAddMovie
                )
            }
        } else {
            items(movies.chunked(2), key = { chunk -> chunk.first().id }) { rowMovies ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (movie in rowMovies) {
                        Box(modifier = Modifier.weight(1f)) {
                            MovieCardItem(
                                movie = movie,
                                onClick = { onMovieSelected(movie) },
                                onFavoriteToggle = { viewModel.toggleFavorite(movie.id, movie.isFavorite) },
                                onDeleteCustom = if (movie.isCustomUserAdded) {
                                    { viewModel.deleteMovie(movie.id) }
                                } else null
                            )
                        }
                    }
                    if (rowMovies.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderSection(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAddClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFE50914), Color(0xFF00A8E1))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tv,
                            contentDescription = "App Icon",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "CineStream",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 24.sp
                        )
                    )
                }
                Text(
                    text = "All-in-One Multi-OTT & Media Hub",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFA09CBA))
                )
            }

            Surface(
                onClick = onAddClick,
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFE50914),
                modifier = Modifier.testTag("add_custom_movie_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Movie",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add Movie",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("movie_search_input"),
            placeholder = {
                Text(
                    text = "Search movies, language, or OTT platform...",
                    color = Color(0xFF8A85A5),
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color(0xFF8A85A5)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            tint = Color.White
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF181524),
                unfocusedContainerColor = Color(0xFF181524),
                focusedBorderColor = Color(0xFFE50914),
                unfocusedBorderColor = Color(0xFF28243A),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }
}

@Composable
fun PlatformFilterSection(
    platforms: List<String>,
    selectedPlatform: String,
    onSelectPlatform: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        items(platforms) { platform ->
            val isSelected = selectedPlatform == platform
            val platformColor = when (platform) {
                "Netflix" -> Color(0xFFE50914)
                "Prime Video" -> Color(0xFF00A8E1)
                "JioCinema" -> Color(0xFF00D2FF)
                "Disney+ Hotstar" -> Color(0xFFEAA000)
                "SonyLIV" -> Color(0xFF9C27B0)
                else -> Color(0xFF7C4DFF)
            }

            FilterChip(
                selected = isSelected,
                onClick = { onSelectPlatform(platform) },
                label = {
                    Text(
                        text = platform,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else Color(0xFFC0BCDC)
                    )
                },
                shape = RoundedCornerShape(20.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = platformColor,
                    containerColor = Color(0xFF1D192E)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = Color(0xFF2E2945),
                    selectedBorderColor = platformColor
                ),
                modifier = Modifier.testTag("platform_chip_${platform.lowercase().replace(" ", "_")}")
            )
        }
    }
}

@Composable
fun LanguageFilterSection(
    languages: List<String>,
    selectedLanguage: String,
    onSelectLanguage: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Language,
            contentDescription = "Language Filter",
            tint = Color(0xFF00A8E1),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Language:",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFA09CBA)
        )
        Spacer(modifier = Modifier.width(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(languages) { lang ->
                val isSelected = selectedLanguage == lang
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color(0xFF2C2250) else Color(0xFF141122))
                        .border(
                            width = 1.dp,
                            color = if (isSelected) Color(0xFF00A8E1) else Color(0xFF221C38),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectLanguage(lang) }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = lang,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color(0xFF00A8E1) else Color(0xFF8E89AF)
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedBannerCard(
    movie: MovieEntity,
    onPlayClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clickable { onPlayClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF181524))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            AsyncImage(
                model = movie.bannerUrl.ifBlank { movie.posterUrl },
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Dark gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x99000000),
                                Color(0xFA0D0B14)
                            )
                        )
                    )
            )

            // Platform tag top left
            PlatformBadge(
                platform = movie.platform,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )

            // Favorite button top right
            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(Color(0x66000000), CircleShape)
            ) {
                Icon(
                    imageVector = if (movie.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Favorite",
                    tint = if (movie.isFavorite) Color(0xFFFFD700) else Color.White
                )
            }

            // Bottom Movie Details
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Text(
                    text = "FEATURED ON ${movie.platform.uppercase()}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00D2FF),
                    letterSpacing = 1.sp
                )
                Text(
                    text = movie.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${movie.rating}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "•  ${movie.genre}  •  ${movie.language.split(",").firstOrNull() ?: ""}",
                        color = Color(0xFFB0ACCE),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFE50914),
                        modifier = Modifier.clickable { onPlayClick() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Watch Now",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContinueWatchingCard(
    movie: MovieEntity,
    onClick: () -> Unit
) {
    val progressRatio = if (movie.totalDurationSeconds > 0) {
        (movie.watchProgressSeconds.toFloat() / movie.totalDurationSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF181524))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
            ) {
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x40000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC000000)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Resume",
                            tint = Color.White
                        )
                    }
                }

                PlatformBadge(
                    platform = movie.platform,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )
            }

            // Progress bar
            LinearProgressIndicator(
                progress = { progressRatio },
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFE50914),
                trackColor = Color(0xFF28223B)
            )

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = movie.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${movie.watchProgressSeconds / 60}m of ${movie.durationMinutes}m left",
                    fontSize = 11.sp,
                    color = Color(0xFF8E89AF)
                )
            }
        }
    }
}

@Composable
fun MovieCardItem(
    movie: MovieEntity,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onDeleteCustom: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("movie_card_${movie.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161322))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.72f)
            ) {
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x40000000), Color(0xAA000000))
                            )
                        )
                )

                // Platform tag
                PlatformBadge(
                    platform = movie.platform,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                )

                // Favorite & Delete icons
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    IconButton(
                        onClick = onFavoriteToggle,
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color(0x66000000), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (movie.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Fav",
                            tint = if (movie.isFavorite) Color(0xFFFFD700) else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (onDeleteCustom != null) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = onDeleteCustom,
                            modifier = Modifier
                                .size(28.dp)
                                .background(Color(0x66E50914), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Play icon overlay in center
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0x88000000)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Rating bottom right
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${movie.rating}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = movie.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${movie.genre} • ${movie.language.split(",").firstOrNull() ?: ""}",
                    fontSize = 11.sp,
                    color = Color(0xFF8E89AF),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PlatformBadge(
    platform: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (platform) {
        "Netflix" -> Color(0xFFE50914) to Color.White
        "Prime Video" -> Color(0xFF00A8E1) to Color.White
        "JioCinema" -> Color(0xFF00D2FF) to Color.Black
        "Disney+ Hotstar" -> Color(0xFFEAA000) to Color.Black
        "SonyLIV" -> Color(0xFF9C27B0) to Color.White
        else -> Color(0xFF6C5CE7) to Color.White
    }

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = platform,
            color = textColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = 16.sp
        ),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
    )
}

@Composable
fun EmptyMoviesState(
    onResetFilter: () -> Unit,
    onAddMovie: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Tv,
            contentDescription = "No movies",
            tint = Color(0xFF554E75),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No movies found",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Try clearing filters or add your own custom video stream link.",
            fontSize = 12.sp,
            color = Color(0xFF8E89AF),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row {
            Surface(
                onClick = onResetFilter,
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF28223B)
            ) {
                Text(
                    text = "Reset Filters",
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Surface(
                onClick = onAddMovie,
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFE50914)
            ) {
                Text(
                    text = "Add Custom Video",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}
