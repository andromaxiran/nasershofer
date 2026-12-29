package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import com.example.R
import kotlin.random.Random

enum class NaserVoiceEvent(val rawResId: Int, val subtitleFa: String) {
    START_DRIVE(R.raw.voice_start_drive, "بسم الله! چرخ اول که بچرخه بقیه‌ش با خداست!"),
    HIGH_SPEED(R.raw.voice_high_speed, "یواش ناصر! جاده مسابقه فرمول یک نیست!"),
    BRAKE(R.raw.voice_brake, "وای وای! بار رو نگه دار، خودمو ول کن!"),
    POTHOLE(R.raw.voice_pothole, "یا ابوالفضل! این چاله بود یا معدن؟"),
    LOW_FUEL(R.raw.voice_low_fuel, "گازوئیل نداریم ولی امید هنوز تو باکه!"),
    NIGHT(R.raw.voice_night, "شب شد و جاده خلوت، فقط من موندم و قسط و قسمت!"),
    SCOLD(R.raw.voice_scold, "ای سالار! الان وقت ادا اطوار نیست!")
}

data class DialogueClip(val rawResId: Int, val textFa: String)

data class RahmanExchange(
    val rahmanLine: DialogueClip,
    val naserLine: DialogueClip
)

object RahmanDialogueCatalog {
    val rahmanLines: List<DialogueClip> = listOf(
        DialogueClip(R.raw.voice_rahman_1, "بار رو قبول کن ناصر! پولش از دور داره چشمک می‌زنه."),
        DialogueClip(R.raw.voice_rahman_2, "اگه سالم برسونی، شیرینی با منه. اگه نری، خودت می‌دونی!"),
        DialogueClip(R.raw.voice_rahman_3, "بار هندونه است! آروم برو که نرسیده به مقصد، آب‌هندونه تحویل ندی!"),
        DialogueClip(R.raw.voice_rahman_4, "ناصر جان، یه بار دارم که کرایه‌ش خوبه، فقط جاده‌ش یه خورده قهره!")
    )

    val naserReplies: List<DialogueClip> = listOf(
        DialogueClip(R.raw.voice_naser_1, "بار سنگینه، کرایه سبک نباشه ها!"),
        DialogueClip(R.raw.voice_naser_3, "قبول! فقط اگه جاده خراب بود، خسارت روحی با شماست."),
        DialogueClip(R.raw.voice_naser_4, "کرایه چنده مشتی؟ با حرف قشنگ که باک پر نمی‌شه!")
    )

    fun pickRandom(lastRahmanIdx: Int = -1, lastNaserIdx: Int = -1): Triple<RahmanExchange, Int, Int> {
        val rChoices = rahmanLines.indices.filter { it != lastRahmanIdx }.ifEmpty { rahmanLines.indices.toList() }
        val nChoices = naserReplies.indices.filter { it != lastNaserIdx }.ifEmpty { naserReplies.indices.toList() }
        val rIdx = rChoices[Random.nextInt(rChoices.size)]
        val nIdx = nChoices[Random.nextInt(nChoices.size)]
        return Triple(RahmanExchange(rahmanLines[rIdx], naserReplies[nIdx]), rIdx, nIdx)
    }
}

data class MechanicExchange(
    val mechanicLine: DialogueClip,
    val naserLine: DialogueClip
)

object MechanicDialogueCatalog {
    val mechanicLines: List<DialogueClip> = listOf(
        DialogueClip(R.raw.voice_mechanic_1, "ناصر، کامیونت صدا میده یا داره آواز می‌خونه؟"),
        DialogueClip(R.raw.voice_mechanic_2, "این بنز رو تعمیر کنم، خودم بازنشسته می‌شم."),
        DialogueClip(R.raw.voice_mechanic_3, "قطعه اصلی می‌خوای یا قطعه‌ای که فقط شبیه اصلیه؟")
    )

    val naserReplies: List<DialogueClip> = listOf(
        DialogueClip(R.raw.voice_naser_mek_1, "تخفیف رفاقتی نداری؟ ما که از بچگی با هم آچار خوردیم."),
        DialogueClip(R.raw.voice_naser_mek_2, "اکبر، یه جوری درستش کن که فقط بوقش خراب بمونه.")
    )

    fun pickRandom(lastMechanicIdx: Int = -1, lastNaserMekIdx: Int = -1): Triple<MechanicExchange, Int, Int> {
        val mChoices = mechanicLines.indices.filter { it != lastMechanicIdx }.ifEmpty { mechanicLines.indices.toList() }
        val nChoices = naserReplies.indices.filter { it != lastNaserMekIdx }.ifEmpty { naserReplies.indices.toList() }
        val mIdx = mChoices[Random.nextInt(mChoices.size)]
        val nIdx = nChoices[Random.nextInt(nChoices.size)]
        return Triple(MechanicExchange(mechanicLines[mIdx], naserReplies[nIdx]), mIdx, nIdx)
    }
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
    private var lastRahmanIdx: Int = -1
    private var lastNaserIdx: Int = -1
    private var lastMechanicIdx: Int = -1
    private var lastNaserMekIdx: Int = -1
    private var lastStartDriveIdx: Int = -1
    private var lastPotholeIdx: Int = -1
    private var exchangeToken: Int = 0
    private var shouldPickRandomOnResume: Boolean = false
    private val musicPrefs = context.getSharedPreferences("naser_music_prefs", Context.MODE_PRIVATE)

    private val startDriveResIds = listOf(
        R.raw.voice_start_drive,
        R.raw.voice_start_drive_2,
        R.raw.voice_start_drive_3,
        R.raw.voice_start_drive_4
    )

    private val potholeResIds = listOf(
        R.raw.voice_pothole,
        R.raw.voice_pothole_2,
        R.raw.voice_pothole_3,
        R.raw.voice_pothole_4,
        R.raw.voice_pothole_5,
        R.raw.voice_pothole_6
    )

    private val trackResources = listOf(
        R.raw.music_persian_speedster,
        R.raw.music_persian_speed_joy
    )

    private fun pickRandomTrack(exclude: Int = -1): Int {
        val lastSaved = if (exclude >= 0) exclude else musicPrefs.getInt("last_track", -1)
        val choices = trackResources.indices.filter { it != lastSaved }.ifEmpty { trackResources.indices.toList() }
        val picked = choices[Random.nextInt(choices.size)]
        musicPrefs.edit().putInt("last_track", picked).apply()
        return picked
    }

    fun selectTrackManually(trackIndex: Int) {
        val safeTrack = trackIndex.coerceIn(0, trackResources.lastIndex)
        musicPrefs.edit().putInt("last_track", safeTrack).apply()
        shouldPickRandomOnResume = false
        if (isEnabled && isAppForeground) {
            startTrack(safeTrack)
        } else {
            currentTrackIndex = safeTrack
        }
    }

    fun applySettings(musicEnabled: Boolean, volume: Float, trackIndex: Int, sfxEnabled: Boolean) {
        this.isEnabled = musicEnabled
        this.volume = volume.coerceIn(0f, 1f)
        this.sfxEnabled = sfxEnabled

        if (!musicEnabled || !isAppForeground) {
            pause(fromBackground = false)
            return
        }

        if (mediaPlayer == null) {
            startTrack(pickRandomTrack(exclude = currentTrackIndex))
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
        if (!force && (now - lastVoiceAtMs < 3200L)) return
        if (!force && lastVoiceEvent == event && (now - lastVoiceAtMs < 9500L)) return

        lastVoiceAtMs = now
        lastVoiceEvent = event
        exchangeToken += 1
        releaseVoice()

        val rawResId = when (event) {
            NaserVoiceEvent.START_DRIVE -> {
                val choices = startDriveResIds.indices.filter { it != lastStartDriveIdx }.ifEmpty { startDriveResIds.indices.toList() }
                val picked = choices[Random.nextInt(choices.size)]
                lastStartDriveIdx = picked
                startDriveResIds[picked]
            }
            NaserVoiceEvent.POTHOLE -> {
                val choices = potholeResIds.indices.filter { it != lastPotholeIdx }.ifEmpty { potholeResIds.indices.toList() }
                val picked = choices[Random.nextInt(choices.size)]
                lastPotholeIdx = picked
                potholeResIds[picked]
            }
            else -> event.rawResId
        }

        runCatching {
            val vp = MediaPlayer.create(context, rawResId) ?: return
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

    /**
     * Picks a random Rahman line & a random Naser reply, plays Rahman first,
     * and automatically chains Naser's audio reply right after Rahman finishes!
     */
    fun playRahmanExchange(onPhaseChange: (naserSpeaking: Boolean) -> Unit = {}): RahmanExchange {
        val (exchange, rIdx, nIdx) = RahmanDialogueCatalog.pickRandom(lastRahmanIdx, lastNaserIdx)
        lastRahmanIdx = rIdx
        lastNaserIdx = nIdx
        onPhaseChange(false)

        if (!sfxEnabled || !isAppForeground) {
            return exchange
        }

        val myToken = ++exchangeToken
        lastVoiceAtMs = System.currentTimeMillis()
        releaseVoice()

        runCatching {
            val vp = MediaPlayer.create(context, exchange.rahmanLine.rawResId) ?: return exchange
            mediaPlayer?.setVolume(volume * 0.24f, volume * 0.24f)
            vp.setVolume(1.0f, 1.0f)
            vp.setOnCompletionListener {
                releaseVoice()
                if (exchangeToken == myToken && isAppForeground && sfxEnabled) {
                    onPhaseChange(true)
                    playChainedNaserReply(exchange.naserLine.rawResId, myToken)
                } else {
                    restoreMusicVolume()
                }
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
        return exchange
    }

    /**
     * Picks a random Akbar (mechanic) line & a random Naser reply, plays Akbar first,
     * and automatically chains Naser's audio reply right after Akbar finishes!
     */
    fun playMechanicExchange(onPhaseChange: (naserSpeaking: Boolean) -> Unit = {}): MechanicExchange {
        val (exchange, mIdx, nIdx) = MechanicDialogueCatalog.pickRandom(lastMechanicIdx, lastNaserMekIdx)
        lastMechanicIdx = mIdx
        lastNaserMekIdx = nIdx
        onPhaseChange(false)

        if (!sfxEnabled || !isAppForeground) {
            return exchange
        }

        val myToken = ++exchangeToken
        lastVoiceAtMs = System.currentTimeMillis()
        releaseVoice()

        runCatching {
            val vp = MediaPlayer.create(context, exchange.mechanicLine.rawResId) ?: return exchange
            mediaPlayer?.setVolume(volume * 0.24f, volume * 0.24f)
            vp.setVolume(1.0f, 1.0f)
            vp.setOnCompletionListener {
                releaseVoice()
                if (exchangeToken == myToken && isAppForeground && sfxEnabled) {
                    onPhaseChange(true)
                    playChainedNaserReply(exchange.naserLine.rawResId, myToken)
                } else {
                    restoreMusicVolume()
                }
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
        return exchange
    }

    private fun playChainedNaserReply(rawResId: Int, myToken: Int) {
        runCatching {
            val vp = MediaPlayer.create(context, rawResId) ?: run {
                restoreMusicVolume()
                return
            }
            mediaPlayer?.setVolume(volume * 0.24f, volume * 0.24f)
            vp.setVolume(1.0f, 1.0f)
            vp.setOnCompletionListener {
                if (exchangeToken == myToken) restoreMusicVolume()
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
            if (mediaPlayer == null || shouldPickRandomOnResume) {
                shouldPickRandomOnResume = false
                startTrack(pickRandomTrack(exclude = currentTrackIndex))
            } else if (mediaPlayer?.isPlaying == false) {
                runCatching { mediaPlayer?.start() }
            }
        }
    }

    fun pause(fromBackground: Boolean = false) {
        if (fromBackground) {
            isAppForeground = false
            shouldPickRandomOnResume = true
        }
        exchangeToken += 1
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
        exchangeToken += 1
        releaseVoice()
        releasePlayer()
        runCatching {
            toneGenerator?.release()
        }
        toneGenerator = null
    }
}
