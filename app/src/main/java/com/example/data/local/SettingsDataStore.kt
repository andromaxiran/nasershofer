package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "naser_shofer_settings")

enum class GraphicsQuality(val level: Int, val labelFa: String, val maxObjects: Int, val drawDust: Boolean) {
    LOW(0, "اقتصادی", 18, false),
    MEDIUM(1, "متوسط", 30, true),
    HIGH(2, "بالا", 46, true);

    companion object {
        fun fromLevel(level: Int): GraphicsQuality = entries.firstOrNull { it.level == level } ?: MEDIUM
    }
}

enum class ControlMode(val code: Int, val labelFa: String) {
    WHEEL(0, "فرمان"),
    BUTTONS(1, "دکمه"),
    GYROSCOPE(2, "ژیروسکوپ");

    companion object {
        fun fromCode(code: Int): ControlMode = entries.firstOrNull { it.code == code } ?: WHEEL
    }
}

data class GameSettings(
    val musicEnabled: Boolean = true,
    val musicVolume: Float = 0.65f,
    val selectedTrack: Int = 0, // 0: Persian Speedster, 1: Persian Speed Joy
    val sfxEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.MEDIUM,
    val steeringSensitivity: Float = 1.0f,
    val dayNightSpeed: Float = 1.0f,
    val showCabinMirror: Boolean = true,
    val controlMode: ControlMode = ControlMode.WHEEL
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SELECTED_TRACK = intPreferencesKey("selected_track")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val GRAPHICS_QUALITY = intPreferencesKey("graphics_quality")
        val STEERING_SENSITIVITY = floatPreferencesKey("steering_sensitivity")
        val DAY_NIGHT_SPEED = floatPreferencesKey("day_night_speed")
        val SHOW_CABIN_MIRROR = booleanPreferencesKey("show_cabin_mirror")
        val CONTROL_MODE = intPreferencesKey("control_mode")
    }

    val settingsFlow: Flow<GameSettings> = context.settingsDataStore.data.map { prefs ->
        GameSettings(
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.65f,
            selectedTrack = prefs[Keys.SELECTED_TRACK] ?: 0,
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            graphicsQuality = GraphicsQuality.fromLevel(prefs[Keys.GRAPHICS_QUALITY] ?: 1),
            steeringSensitivity = prefs[Keys.STEERING_SENSITIVITY] ?: 1.0f,
            dayNightSpeed = prefs[Keys.DAY_NIGHT_SPEED] ?: 1.0f,
            showCabinMirror = prefs[Keys.SHOW_CABIN_MIRROR] ?: true,
            controlMode = ControlMode.fromCode(prefs[Keys.CONTROL_MODE] ?: 0)
        )
    }

    suspend fun updateMusicEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun updateMusicVolume(volume: Float) {
        context.settingsDataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun updateSelectedTrack(track: Int) {
        context.settingsDataStore.edit { it[Keys.SELECTED_TRACK] = track.coerceIn(0, 1) }
    }

    suspend fun updateSfxEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SFX_ENABLED] = enabled }
    }

    suspend fun updateHapticsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun updateGraphicsQuality(quality: GraphicsQuality) {
        context.settingsDataStore.edit { it[Keys.GRAPHICS_QUALITY] = quality.level }
    }

    suspend fun updateSteeringSensitivity(value: Float) {
        context.settingsDataStore.edit { it[Keys.STEERING_SENSITIVITY] = value.coerceIn(0.6f, 1.6f) }
    }

    suspend fun updateDayNightSpeed(value: Float) {
        context.settingsDataStore.edit { it[Keys.DAY_NIGHT_SPEED] = value.coerceIn(0.25f, 3.0f) }
    }

    suspend fun updateControlMode(mode: ControlMode) {
        context.settingsDataStore.edit { it[Keys.CONTROL_MODE] = mode.code }
    }
}
