package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.MovieEntity
import com.example.data.MovieRepository
import com.example.data.UserSettings
import com.example.data.UserSettingsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    val repository = MovieRepository(database.movieDao())
    val settingsManager = UserSettingsManager(application)

    val userSettings: StateFlow<UserSettings> = settingsManager.settings

    val selectedPlatform = MutableStateFlow("All")
    val selectedLanguage = MutableStateFlow("All")
    val searchQuery = MutableStateFlow("")

    val allMovies: StateFlow<List<MovieEntity>> = repository.allMovies.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteMovies: StateFlow<List<MovieEntity>> = repository.favoriteMovies.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val continueWatchingMovies: StateFlow<List<MovieEntity>> = repository.continueWatching.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredMovies: StateFlow<List<MovieEntity>> = combine(
        allMovies,
        selectedPlatform,
        selectedLanguage,
        searchQuery
    ) { movies, platform, lang, query ->
        movies.filter { movie ->
            val matchesPlatform = platform == "All" || movie.platform.equals(platform, ignoreCase = true)
            val matchesLang = lang == "All" || movie.language.contains(lang, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    movie.title.contains(query, ignoreCase = true) ||
                    movie.genre.contains(query, ignoreCase = true) ||
                    movie.description.contains(query, ignoreCase = true)
            matchesPlatform && matchesLang && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setPlatformFilter(platform: String) {
        selectedPlatform.value = platform
    }

    fun setLanguageFilter(lang: String) {
        selectedLanguage.value = lang
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleFavorite(movieId: Int, currentFavoriteStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(movieId, !currentFavoriteStatus)
        }
    }

    fun addCustomMovie(
        title: String,
        platform: String,
        genre: String,
        languages: String,
        videoUrl: String,
        posterUrl: String,
        description: String,
        durationMinutes: Int
    ) {
        viewModelScope.launch {
            val newMovie = MovieEntity(
                title = title.ifBlank { "Custom Movie" },
                platform = platform.ifBlank { "Custom Stream" },
                description = description.ifBlank { "User added custom stream video." },
                posterUrl = posterUrl.ifBlank { "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=800&auto=format&fit=crop&q=80" },
                bannerUrl = posterUrl.ifBlank { "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1200&auto=format&fit=crop&q=80" },
                videoUrl = videoUrl.ifBlank { "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" },
                genre = genre.ifBlank { "Action" },
                language = languages.ifBlank { "Hindi, English" },
                rating = 9.0,
                durationMinutes = durationMinutes,
                releaseYear = 2025,
                qualities = "Auto, 1080p, 720p, 480p, 360p",
                audioTracks = languages.ifBlank { "Hindi, English" },
                subtitles = "English, Hindi, Off",
                isCustomUserAdded = true
            )
            repository.insertMovie(newMovie)
        }
    }

    fun deleteMovie(movieId: Int) {
        viewModelScope.launch {
            repository.deleteMovie(movieId)
        }
    }

    fun updateWatchProgress(movieId: Int, progressSeconds: Long, totalDurationSeconds: Long) {
        viewModelScope.launch {
            repository.updateWatchProgress(movieId, progressSeconds, totalDurationSeconds)
        }
    }
}
