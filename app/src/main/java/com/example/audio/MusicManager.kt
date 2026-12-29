package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import com.example.R

enum class NaserVoiceEvent(val rawResId: Int, val subtitleFa: String) {
    START_DRIVE(R.raw.voice_start_drive, "بسم الله! چرخ اول که بچرخه بقیه‌ش با خداست!"),
    HIGH_SPEED(R.raw.voice_high_speed, "یواش ناصر! جاده مسابقه فرمول یک نیست!"),
    BRAKE(R.raw.voice_brake, "وای وای! بار رو نگه دار، خودمو ول کن!"),
    POTHOLE(R.raw.voice_pothole, "یا ابوالفضل! این چاله بود یا معدن؟"),
    LOW_FUEL(R.raw.voice_low_fuel, "گازوئیل نداریم ولی امید هنوز تو باکه!"),
    NIGHT(R.raw.voice_night, "شب شد و جاده خلوت، فقط من موندم و قسط و قسمت!"),
    SCOLD(R.raw.voice_scold, "ای سالار! الان وقت ادا اطوار نیست!")
}

class MusicManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var voicePlayer: MediaPlayer? = null
    private var currentTrackIndex: Int = -1
    private var isEnabled: Boolean = true
    private var volume: Float = 0.65f
    private var isAppForeground: Boolean = true
    private var sfxEnabled: Boolean = true
    private var toneGenerator: ToneGenerator? = null
    private var lastVoiceAtMs: Long = 0L
    private var lastVoiceEvent: NaserVoiceEvent? = null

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
            val activeVol = if (voicePlayer?.isPlaying == true) this.volume * 0.28f else this.volume
            mediaPlayer?.setVolume(activeVol, activeVol)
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

    fun playVoice(event: NaserVoiceEvent, force: Boolean = false) {
        if (!sfxEnabled || !isAppForeground) return
        val now = System.currentTimeMillis()
        // Prevent overlapping chatter unless forced (e.g. start of trip)
        if (!force && (now - lastVoiceAtMs < 3200L)) return
        if (!force && lastVoiceEvent == event && (now - lastVoiceAtMs < 9500L)) return

        lastVoiceAtMs = now
        lastVoiceEvent = event
        releaseVoice()
        runCatching {
            val vp = MediaPlayer.create(context, event.rawResId) ?: return
            // Duck background music softly while Naser speaks
            mediaPlayer?.setVolume(volume * 0.26f, volume * 0.26f)
            vp.setVolume(1.0f, 1.0f)
            vp.setOnCompletionListener {
                restoreMusicVolume()
                releaseVoice()
            }
            vp.setOnErrorListener { _, _, _ ->
                restoreMusicVolume()
                releaseVoice()
                true
            }
            vp.start()
            voicePlayer = vp
        }.onFailure {
            restoreMusicVolume()
        }
    }

    private fun restoreMusicVolume() {
        runCatching {
            if (isEnabled && mediaPlayer != null) {
                mediaPlayer?.setVolume(volume, volume)
            }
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
        releaseVoice()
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

    private fun releaseVoice() {
        runCatching {
            voicePlayer?.stop()
        }
        runCatching {
            voicePlayer?.release()
        }
        voicePlayer = null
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
        releaseVoice()
        releasePlayer()
        runCatching {
            toneGenerator?.release()
        }
        toneGenerator = null
    }
}
