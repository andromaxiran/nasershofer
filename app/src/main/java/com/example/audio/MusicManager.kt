package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import com.example.R

class MusicManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var currentTrackIndex: Int = -1
    private var isEnabled: Boolean = true
    private var volume: Float = 0.65f
    private var isAppForeground: Boolean = true
    private var sfxEnabled: Boolean = true
    private var toneGenerator: ToneGenerator? = null

    private val trackResources = listOf(
        R.raw.music_persian_speedster,
        R.raw.music_persian_speed_joy
    )

    fun applySettings(musicEnabled: Boolean, volume: Float, trackIndex: Int, sfxEnabled: Boolean) {
        this.isEnabled = musicEnabled
        this.volume = volume.coerceIn(0f, 1f)
        this.sfxEnabled = sfxEnabled

        if (!musicEnabled || !isAppForeground) {
            pause()
            return
        }

        val safeTrack = trackIndex.coerceIn(0, trackResources.lastIndex)
        if (mediaPlayer == null || currentTrackIndex != safeTrack) {
            startTrack(safeTrack)
        } else {
            mediaPlayer?.setVolume(this.volume, this.volume)
            if (mediaPlayer?.isPlaying == false) {
                runCatching { mediaPlayer?.start() }
            }
        }
    }

    private fun startTrack(trackIndex: Int) {
        releasePlayer()
        currentTrackIndex = trackIndex
        runCatching {
            val mp = MediaPlayer.create(context, trackResources[trackIndex]) ?: return
            mp.isLooping = true
            mp.setVolume(volume, volume)
            if (isEnabled && isAppForeground) {
                mp.start()
            }
            mediaPlayer = mp
        }
    }

    fun onForeground() {
        isAppForeground = true
        if (isEnabled) {
            if (mediaPlayer == null) {
                startTrack(if (currentTrackIndex >= 0) currentTrackIndex else 0)
            } else if (mediaPlayer?.isPlaying == false) {
                runCatching { mediaPlayer?.start() }
            }
        }
    }

    fun pause() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        }
    }

    fun playHorn() {
        playTone(ToneGenerator.TONE_DTMF_A, 220)
    }

    fun playCoin() {
        playTone(ToneGenerator.TONE_PROP_BEEP2, 130)
    }

    fun playClick() {
        playTone(ToneGenerator.TONE_PROP_BEEP, 45)
    }

    fun playCrash() {
        playTone(ToneGenerator.TONE_SUP_BUSY, 180)
    }

    private fun playTone(tone: Int, durationMs: Int) {
        if (!sfxEnabled) return
        runCatching {
            if (toneGenerator == null) {
                toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 45)
            }
            toneGenerator?.startTone(tone, durationMs)
        }
    }

    private fun releasePlayer() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun release() {
        releasePlayer()
        runCatching {
            toneGenerator?.release()
        }
        toneGenerator = null
    }
}
