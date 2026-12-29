package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import com.example.R
import com.example.model.Rarity
import com.example.model.RoundOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Zero-latency gothic audio engine for HexDeck:
 * - Looping dark crypt ambient bed via MediaPlayer (lifecycle-aware)
 * - Overlapping spooky pack-opening and battle SFX cues via SoundPool
 */
object HexDeckAudioManager {
    private const val TAG = "HexDeckAudio"
    private const val PREFS_NAME = "hexdeck_prefs"
    private const val KEY_SOUND_ENABLED = "audio_sound_enabled"
    private const val AMBIENT_VOLUME = 0.24f

    private var appContext: Context? = null
    private var ambientPlayer: MediaPlayer? = null
    private var ambientPrepared = false
    private var soundPool: SoundPool? = null
    private var loaded = false
    private var isInForeground = false

    private val _isSoundEnabled = MutableStateFlow(true)
    val isSoundEnabled: StateFlow<Boolean> = _isSoundEnabled.asStateFlow()

    private val soundIds = mutableMapOf<Int, Int>()

    fun init(context: Context) {
        if (appContext != null) return
        val ctx = context.applicationContext
        appContext = ctx

        val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _isSoundEnabled.value = prefs.getBoolean(KEY_SOUND_ENABLED, true)

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(attrs)
            .build()
            .also { pool ->
                listOf(
                    R.raw.sfx_pack_tear_tick,
                    R.raw.sfx_pack_rip,
                    R.raw.sfx_light_leak_common,
                    R.raw.sfx_light_leak_rare,
                    R.raw.sfx_light_leak_legendary,
                    R.raw.sfx_card_flip,
                    R.raw.sfx_rarity_legendary,
                    R.raw.sfx_battle_start,
                    R.raw.sfx_clash_impact,
                    R.raw.sfx_round_win,
                    R.raw.sfx_round_loss,
                    R.raw.sfx_battle_victory,
                    R.raw.sfx_battle_defeat
                ).forEach { resId ->
                    try {
                        soundIds[resId] = pool.load(ctx, resId, 1)
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed to load sound $resId", e)
                    }
                }
            }
        loaded = true
    }

    fun onForeground() {
        isInForeground = true
        if (_isSoundEnabled.value) {
            startAmbient()
        }
    }

    fun onBackground() {
        isInForeground = false
        pauseAmbient()
    }

    fun toggleSound(): Boolean {
        val next = !_isSoundEnabled.value
        setSoundEnabled(next)
        return next
    }

    fun setSoundEnabled(enabled: Boolean) {
        _isSoundEnabled.value = enabled
        appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean(KEY_SOUND_ENABLED, enabled)
            ?.apply()

        if (enabled && isInForeground) {
            startAmbient()
        } else {
            pauseAmbient()
        }
    }

    private fun startAmbient() {
        val ctx = appContext ?: return
        try {
            val existing = ambientPlayer
            if (existing == null) {
                val player = MediaPlayer()
                val ambientAttrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()

                val afd = ctx.resources.openRawResourceFd(R.raw.ambient_crypt_loop)
                if (afd == null) {
                    player.release()
                    Log.w(TAG, "Ambient audio resource descriptor was null")
                    return
                }

                try {
                    // Must be called in Idle/Initialized state before prepare.
                    player.setAudioAttributes(ambientAttrs)
                    player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    player.isLooping = true
                    player.setVolume(AMBIENT_VOLUME, AMBIENT_VOLUME)
                    player.setOnPreparedListener { mp ->
                        if (ambientPlayer === mp) {
                            ambientPrepared = true
                            if (isInForeground && _isSoundEnabled.value) {
                                try {
                                    mp.start()
                                } catch (e: Exception) {
                                    Log.w(TAG, "Unable to start prepared ambient player", e)
                                }
                            }
                        }
                    }
                    player.setOnErrorListener { mp, what, extra ->
                        Log.w(TAG, "Ambient MediaPlayer error what=$what extra=$extra")
                        if (ambientPlayer === mp) {
                            ambientPlayer = null
                            ambientPrepared = false
                        }
                        try {
                            mp.release()
                        } catch (_: Exception) {
                        }
                        true
                    }
                    ambientPrepared = false
                    ambientPlayer = player
                    player.prepareAsync()
                } catch (e: Exception) {
                    ambientPlayer = null
                    ambientPrepared = false
                    try {
                        player.release()
                    } catch (_: Exception) {
                    }
                    throw e
                } finally {
                    try {
                        afd.close()
                    } catch (_: Exception) {
                    }
                }
            } else if (ambientPrepared && !existing.isPlaying) {
                existing.setVolume(AMBIENT_VOLUME, AMBIENT_VOLUME)
                existing.start()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to start ambient audio", e)
        }
    }

    private fun pauseAmbient() {
        try {
            if (ambientPrepared) {
                ambientPlayer?.let { if (it.isPlaying) it.pause() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to pause ambient audio", e)
        }
    }

    fun release() {
        ambientPrepared = false
        try {
            ambientPlayer?.release()
        } catch (_: Exception) {
        }
        ambientPlayer = null
        try {
            soundPool?.release()
        } catch (_: Exception) {
        }
        soundPool = null
        soundIds.clear()
        loaded = false
        appContext = null
    }

    private fun play(resId: Int, volume: Float = 0.85f, rate: Float = 1.0f) {
        if (!loaded || !_isSoundEnabled.value) return
        val pool = soundPool ?: return
        val id = soundIds[resId] ?: return
        try {
            pool.play(id, volume, volume, 1, 0, rate)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to play SFX $resId", e)
        }
    }

    fun playTearTick(progress: Float = 0.5f) {
        val pitch = 0.9f + (progress.coerceIn(0f, 1f) * 0.35f)
        play(R.raw.sfx_pack_tear_tick, volume = 0.58f, rate = pitch)
    }

    fun playPackRip() {
        play(R.raw.sfx_pack_rip, volume = 0.92f)
    }

    fun playLightLeak(rarity: Rarity) {
        when (rarity) {
            Rarity.CURSED -> play(R.raw.sfx_light_leak_legendary, volume = 1.0f, rate = 0.88f)
            Rarity.LEGENDARY, Rarity.ULTRA_RARE -> play(R.raw.sfx_light_leak_legendary, volume = 0.95f)
            Rarity.RARE -> play(R.raw.sfx_light_leak_rare, volume = 0.88f)
            else -> play(R.raw.sfx_light_leak_common, volume = 0.72f)
        }
    }

    fun playCardFlip() {
        play(R.raw.sfx_card_flip, volume = 0.78f, rate = 0.96f + (Math.random().toFloat() * 0.08f))
    }

    fun playRarityReveal(rarity: Rarity) {
        playCardFlip()
        if (rarity.rank >= Rarity.ULTRA_RARE.rank) {
            val volume = when (rarity) {
                Rarity.CURSED -> 1.0f
                Rarity.LEGENDARY -> 0.95f
                else -> 0.76f
            }
            val rate = if (rarity == Rarity.CURSED) 0.9f else 1.0f
            play(R.raw.sfx_rarity_legendary, volume = volume, rate = rate)
        }
    }

    fun playBattleStart() {
        play(R.raw.sfx_battle_start, volume = 0.88f)
    }

    fun playClashImpact() {
        play(R.raw.sfx_clash_impact, volume = 0.92f)
    }

    fun playRoundOutcome(outcome: RoundOutcome) {
        when (outcome) {
            RoundOutcome.WIN -> play(R.raw.sfx_round_win, volume = 0.82f)
            RoundOutcome.LOSS -> play(R.raw.sfx_round_loss, volume = 0.78f)
            RoundOutcome.DRAW -> play(R.raw.sfx_light_leak_common, volume = 0.55f)
        }
    }

    fun playBattleOutcome(isVictory: Boolean, isDraw: Boolean) {
        when {
            isVictory -> play(R.raw.sfx_battle_victory, volume = 0.92f)
            isDraw -> play(R.raw.sfx_round_win, volume = 0.65f)
            else -> play(R.raw.sfx_battle_defeat, volume = 0.88f)
        }
    }
}
