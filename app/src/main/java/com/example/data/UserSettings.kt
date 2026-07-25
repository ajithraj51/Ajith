package com.example.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSettings(
    val defaultLanguage: String = "Hindi",
    val defaultQuality: String = "Auto (Adaptive 1080p)",
    val bufferSize: String = "Balanced (Default)", // Balanced, Low Latency, High Buffering
    val hardwareDecoder: Boolean = true,
    val autoFixBuffering: Boolean = true,
    val subtitleSize: String = "Medium",
    val autoPlayNext: Boolean = true,
    val wifiOnlyDownload: Boolean = true,
    val activeTheme: String = "Cinematic Dark"
)

class UserSettingsManager(context: Context) {
    private val prefs = context.getSharedPreferences("cinestream_user_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun loadSettings(): UserSettings {
        return UserSettings(
            defaultLanguage = prefs.getString("defaultLanguage", "Hindi") ?: "Hindi",
            defaultQuality = prefs.getString("defaultQuality", "Auto (Adaptive 1080p)") ?: "Auto (Adaptive 1080p)",
            bufferSize = prefs.getString("bufferSize", "Balanced (Default)") ?: "Balanced (Default)",
            hardwareDecoder = prefs.getBoolean("hardwareDecoder", true),
            autoFixBuffering = prefs.getBoolean("autoFixBuffering", true),
            subtitleSize = prefs.getString("subtitleSize", "Medium") ?: "Medium",
            autoPlayNext = prefs.getBoolean("autoPlayNext", true),
            wifiOnlyDownload = prefs.getBoolean("wifiOnlyDownload", true),
            activeTheme = prefs.getString("activeTheme", "Cinematic Dark") ?: "Cinematic Dark"
        )
    }

    fun updateLanguage(lang: String) {
        prefs.edit().putString("defaultLanguage", lang).apply()
        _settings.value = _settings.value.copy(defaultLanguage = lang)
    }

    fun updateQuality(quality: String) {
        prefs.edit().putString("defaultQuality", quality).apply()
        _settings.value = _settings.value.copy(defaultQuality = quality)
    }

    fun updateBufferSize(size: String) {
        prefs.edit().putString("bufferSize", size).apply()
        _settings.value = _settings.value.copy(bufferSize = size)
    }

    fun updateHardwareDecoder(enabled: Boolean) {
        prefs.edit().putBoolean("hardwareDecoder", enabled).apply()
        _settings.value = _settings.value.copy(hardwareDecoder = enabled)
    }

    fun updateAutoFixBuffering(enabled: Boolean) {
        prefs.edit().putBoolean("autoFixBuffering", enabled).apply()
        _settings.value = _settings.value.copy(autoFixBuffering = enabled)
    }

    fun updateSubtitleSize(size: String) {
        prefs.edit().putString("subtitleSize", size).apply()
        _settings.value = _settings.value.copy(subtitleSize = size)
    }

    fun updateAutoPlayNext(enabled: Boolean) {
        prefs.edit().putBoolean("autoPlayNext", enabled).apply()
        _settings.value = _settings.value.copy(autoPlayNext = enabled)
    }
}
