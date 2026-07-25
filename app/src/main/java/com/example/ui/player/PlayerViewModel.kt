package com.example.ui.player

import android.app.Application
import android.content.Context
import android.media.AudioManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.data.MovieEntity
import com.example.data.MovieRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AspectRatioMode {
    FIT, FILL, CROP, ZOOM_16_9
}

data class PlayerUiState(
    val movie: MovieEntity? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0,
    val totalDurationMs: Long = 1,
    val selectedQuality: String = "Auto (Adaptive)",
    val selectedAudioLanguage: String = "Hindi",
    val selectedSubtitle: String = "Off",
    val activeSpeed: Float = 1.0f,
    val aspectRatioMode: AspectRatioMode = AspectRatioMode.FIT,
    val isControlsVisible: Boolean = true,
    val isControlsLocked: Boolean = false,
    val volumeLevel: Float = 0.8f,
    val brightnessLevel: Float = 0.8f,
    val sleepTimerMinutesLeft: Int = 0,
    // Diagnostics metrics
    val currentBitrateMbps: Double = 4.8,
    val bufferHealthSeconds: Double = 14.2,
    val droppedFramesCount: Int = 0,
    val activeDecoder: String = "HW Accelerated (H.264/HEVC)"
)

class PlayerViewModel(application: Application) : AndroidViewModel(application) {
    private var exoPlayer: ExoPlayer? = null

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var progressTrackerJob: Job? = null
    private var controlsHideTimerJob: Job? = null
    private var sleepTimerJob: Job? = null

    private val audioManager = application.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun getOrCreatePlayer(context: Context): ExoPlayer {
        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(context).build().apply {
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        _uiState.value = _uiState.value.copy(isPlaying = isPlaying)
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        val isBuffering = playbackState == Player.STATE_BUFFERING
                        val duration = if (duration > 0) duration else 1
                        _uiState.value = _uiState.value.copy(
                            isBuffering = isBuffering,
                            totalDurationMs = duration
                        )
                    }
                })
            }
            startProgressTracker()
        }
        return exoPlayer!!
    }

    fun loadMovie(movie: MovieEntity, repository: MovieRepository) {
        val initialAudio = movie.audioTracks.split(",").firstOrNull()?.trim() ?: "Hindi"
        val initialSubtitle = movie.subtitles.split(",").firstOrNull { it.contains("Off") }?.trim() ?: "Off"
        
        _uiState.value = _uiState.value.copy(
            movie = movie,
            selectedAudioLanguage = initialAudio,
            selectedSubtitle = initialSubtitle,
            currentPositionMs = movie.watchProgressSeconds * 1000
        )

        exoPlayer?.let { player ->
            val mediaItem = MediaItem.fromUri(movie.videoUrl)
            player.setMediaItem(mediaItem)
            player.prepare()
            if (movie.watchProgressSeconds > 0) {
                player.seekTo(movie.watchProgressSeconds * 1000)
            }
            player.playWhenReady = true
        }

        resetControlsTimeout()
    }

    fun togglePlayPause() {
        exoPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
            } else {
                player.play()
            }
        }
        resetControlsTimeout()
    }

    fun seekTo(positionMs: Long) {
        exoPlayer?.seekTo(positionMs)
        _uiState.value = _uiState.value.copy(currentPositionMs = positionMs)
        resetControlsTimeout()
    }

    fun seekForward(offsetMs: Long = 10000) {
        exoPlayer?.let { player ->
            val newPos = (player.currentPosition + offsetMs).coerceAtMost(player.duration)
            player.seekTo(newPos)
            _uiState.value = _uiState.value.copy(currentPositionMs = newPos)
        }
        resetControlsTimeout()
    }

    fun seekRewind(offsetMs: Long = 10000) {
        exoPlayer?.let { player ->
            val newPos = (player.currentPosition - offsetMs).coerceAtLeast(0)
            player.seekTo(newPos)
            _uiState.value = _uiState.value.copy(currentPositionMs = newPos)
        }
        resetControlsTimeout()
    }

    fun setQuality(quality: String) {
        _uiState.value = _uiState.value.copy(
            selectedQuality = quality,
            currentBitrateMbps = when {
                quality.contains("4K") -> 12.5
                quality.contains("1080p") -> 6.5
                quality.contains("720p") -> 3.2
                quality.contains("480p") -> 1.5
                else -> 4.8 // Auto
            }
        )
        // Simulate quick buffer refresh on stream quality switch
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isBuffering = true)
            delay(400)
            _uiState.value = _uiState.value.copy(isBuffering = false)
        }
        resetControlsTimeout()
    }

    fun setAudioLanguage(language: String) {
        _uiState.value = _uiState.value.copy(selectedAudioLanguage = language)
        resetControlsTimeout()
    }

    fun setSubtitle(subtitle: String) {
        _uiState.value = _uiState.value.copy(selectedSubtitle = subtitle)
        resetControlsTimeout()
    }

    fun setSpeed(speed: Float) {
        exoPlayer?.playbackParameters = PlaybackParameters(speed)
        _uiState.value = _uiState.value.copy(activeSpeed = speed)
        resetControlsTimeout()
    }

    fun cycleAspectRatio() {
        val nextMode = when (_uiState.value.aspectRatioMode) {
            AspectRatioMode.FIT -> AspectRatioMode.FILL
            AspectRatioMode.FILL -> AspectRatioMode.CROP
            AspectRatioMode.CROP -> AspectRatioMode.ZOOM_16_9
            AspectRatioMode.ZOOM_16_9 -> AspectRatioMode.FIT
        }
        _uiState.value = _uiState.value.copy(aspectRatioMode = nextMode)
        resetControlsTimeout()
    }

    fun toggleControlsVisibility() {
        if (_uiState.value.isControlsLocked) return
        val newVis = !_uiState.value.isControlsVisible
        _uiState.value = _uiState.value.copy(isControlsVisible = newVis)
        if (newVis) {
            resetControlsTimeout()
        }
    }

    fun toggleControlsLock() {
        val newLock = !_uiState.value.isControlsLocked
        _uiState.value = _uiState.value.copy(
            isControlsLocked = newLock,
            isControlsVisible = !newLock
        )
    }

    fun updateVolume(delta: Float) {
        val current = _uiState.value.volumeLevel
        val newVol = (current + delta).coerceIn(0f, 1f)
        _uiState.value = _uiState.value.copy(volumeLevel = newVol)
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (newVol * maxVol).toInt(), 0)
    }

    fun updateBrightness(delta: Float) {
        val current = _uiState.value.brightnessLevel
        val newBri = (current + delta).coerceIn(0.1f, 1.0f)
        _uiState.value = _uiState.value.copy(brightnessLevel = newBri)
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _uiState.value = _uiState.value.copy(sleepTimerMinutesLeft = 0)
            return
        }
        _uiState.value = _uiState.value.copy(sleepTimerMinutesLeft = minutes)
        sleepTimerJob = viewModelScope.launch {
            var left = minutes
            while (left > 0) {
                delay(60000)
                left--
                _uiState.value = _uiState.value.copy(sleepTimerMinutesLeft = left)
            }
            // Auto pause playback when timer hits 0
            exoPlayer?.pause()
        }
    }

    private fun resetControlsTimeout() {
        controlsHideTimerJob?.cancel()
        if (!_uiState.value.isControlsVisible) {
            _uiState.value = _uiState.value.copy(isControlsVisible = true)
        }
        controlsHideTimerJob = viewModelScope.launch {
            delay(4500)
            if (_uiState.value.isPlaying && !_uiState.value.isControlsLocked) {
                _uiState.value = _uiState.value.copy(isControlsVisible = false)
            }
        }
    }

    private fun startProgressTracker() {
        progressTrackerJob?.cancel()
        progressTrackerJob = viewModelScope.launch {
            while (true) {
                exoPlayer?.let { player ->
                    if (player.isPlaying) {
                        val pos = player.currentPosition
                        val dur = if (player.duration > 0) player.duration else 1
                        val buffered = player.bufferedPosition
                        val bufferSec = ((buffered - pos).coerceAtLeast(0) / 1000.0)

                        _uiState.value = _uiState.value.copy(
                            currentPositionMs = pos,
                            totalDurationMs = dur,
                            bufferHealthSeconds = bufferSec
                        )
                    }
                }
                delay(500)
            }
        }
    }

    fun saveProgressOnExit(repository: MovieRepository) {
        val movie = _uiState.value.movie ?: return
        val posSec = _uiState.value.currentPositionMs / 1000
        val durSec = _uiState.value.totalDurationMs / 1000
        viewModelScope.launch {
            repository.updateWatchProgress(movie.id, posSec, durSec)
        }
    }

    override fun onCleared() {
        super.onCleared()
        progressTrackerJob?.cancel()
        controlsHideTimerJob?.cancel()
        sleepTimerJob?.cancel()
        exoPlayer?.release()
        exoPlayer = null
    }
}
