package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

class DanaFeedbackManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false
    private var musicJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    @Volatile var soundEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = false

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.US)
                    ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    fun speakEnglish(text: String, slow: Boolean = false) {
        if (text.isBlank()) return
        try {
            if (!ttsReady) initTts()
            tts?.setSpeechRate(if (slow) 0.65f else 0.92f)
            tts?.setPitch(1.04f)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "dana_${System.nanoTime()}")
        } catch (_: Exception) {
            // Safe fallback when TTS engine is unavailable
        }
    }

    fun playCorrect() {
        playTone(ToneGenerator.TONE_PROP_ACK, 120, 65)
        vibrateShort(35L)
    }

    fun playIncorrect() {
        playTone(ToneGenerator.TONE_PROP_NACK, 160, 50)
        vibrateDouble()
    }

    fun playTap() {
        playTone(ToneGenerator.TONE_PROP_BEEP, 35, 35)
    }

    fun playLessonComplete() {
        playTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 220, 70)
        vibrateSuccessPattern()
    }

    fun playAchievementUnlocked() {
        playTone(ToneGenerator.TONE_PROP_BEEP2, 200, 75)
        vibrateSuccessPattern()
    }

    fun updateAmbientMusic(enabled: Boolean) {
        musicEnabled = enabled
        musicJob?.cancel()
        musicJob = null
        if (enabled) {
            musicJob = scope.launch {
                val melody = listOf(
                    ToneGenerator.TONE_DTMF_1,
                    ToneGenerator.TONE_DTMF_3,
                    ToneGenerator.TONE_DTMF_5,
                    ToneGenerator.TONE_DTMF_3,
                )
                var step = 0
                while (isActive && musicEnabled) {
                    if (soundEnabled) {
                        safePlayRawTone(melody[step % melody.size], 90, 12)
                    }
                    step++
                    delay(1800L)
                }
            }
        }
    }

    private fun playTone(toneType: Int, durationMs: Int, volume: Int) {
        if (!soundEnabled) return
        safePlayRawTone(toneType, durationMs, volume)
    }

    private fun safePlayRawTone(toneType: Int, durationMs: Int, volume: Int) {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, volume)
            tg.startTone(toneType, durationMs)
            scope.launch {
                delay(durationMs + 80L)
                try {
                    tg.release()
                } catch (_: Exception) {
                }
            }
        } catch (_: Exception) {
            // Audio hardware may be unavailable in headless tests
        }
    }

    private fun getVibrator(): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun vibrateShort(ms: Long) {
        if (!vibrationEnabled) return
        try {
            val v = getVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        } catch (_: Exception) {
        }
    }

    private fun vibrateDouble() {
        if (!vibrationEnabled) return
        try {
            val v = getVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 45, 55, 65), -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(longArrayOf(0, 45, 55, 65), -1)
            }
        } catch (_: Exception) {
        }
    }

    private fun vibrateSuccessPattern() {
        if (!vibrationEnabled) return
        try {
            val v = getVibrator() ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 35, 45, 70), -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(longArrayOf(0, 35, 45, 70), -1)
            }
        } catch (_: Exception) {
        }
    }

    fun release() {
        musicJob?.cancel()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }
}