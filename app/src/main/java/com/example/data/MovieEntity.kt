package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val platform: String, // Netflix, Prime Video, JioCinema, Disney+ Hotstar, SonyLIV, Custom
    val description: String,
    val posterUrl: String,
    val bannerUrl: String,
    val videoUrl: String,
    val genre: String, // Action, Sci-Fi, Drama, Comedy, Thriller, Romance
    val language: String, // Primary language: Hindi, English, Tamil, Telugu, etc.
    val rating: Double = 8.5,
    val durationMinutes: Int = 120,
    val releaseYear: Int = 2024,
    val qualities: String = "Auto, 1080p, 720p, 480p, 360p",
    val audioTracks: String = "Hindi, English, Tamil, Telugu",
    val subtitles: String = "English, Hindi, Off",
    val isFavorite: Boolean = false,
    val watchProgressSeconds: Long = 0,
    val totalDurationSeconds: Long = 7200,
    val lastWatchedTimestamp: Long = System.currentTimeMillis(),
    val isCustomUserAdded: Boolean = false
)
