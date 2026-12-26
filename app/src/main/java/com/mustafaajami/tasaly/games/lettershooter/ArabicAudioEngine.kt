package com.mustafaajami.tasaly.games.lettershooter

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class ArabicAudioEngine(context: Context) {

    private val appContext = context.applicationContext
    private val sfxExecutor = Executors.newSingleThreadExecutor()

    private val _isArabicVoiceAvailable = MutableStateFlow(false)
    val isArabicVoiceAvailable: StateFlow<Boolean> = _isArabicVoiceAvailable.asStateFlow()

    private val _isTtsInitialized = MutableStateFlow(false)
    val isTtsInitialized: StateFlow<Boolean> = _isTtsInitialized.asStateFlow()

    @Volatile
    var isMuted: Boolean = false

    private var tts: TextToSpeech? = null
    private var pendingLetter: ArabicLetter? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                if (engine != null) {
                    val candidates = listOf(
                        Locale.forLanguageTag("ar-SA"),
                        Locale.forLanguageTag("ar-EG"),
                        Locale.forLanguageTag("ar")
                    )
                    var supported = false
                    for (locale in candidates) {
                        val result = engine.isLanguageAvailable(locale)
                        if (result >= TextToSpeech.LANG_AVAILABLE) {
                            engine.language = locale
                            supported = true
                            break
                        }
                    }
                    engine.setSpeechRate(0.92f)
                    engine.setPitch(1.05f)
                    _isArabicVoiceAvailable.value = supported
                    _isTtsInitialized.value = true
                    val queued = pendingLetter
                    if (queued != null && supported && !isMuted) {
                        pendingLetter = null
                        engine.speak(queued.ttsText, TextToSpeech.QUEUE_FLUSH, null, "letter_${queued.glyph}")
                    }
                }
            } else {
                _isArabicVoiceAvailable.value = false
                _isTtsInitialized.value = true
            }
        }
    }

    fun speakLetter(letter: ArabicLetter) {
        if (isMuted) return
        if (!_isTtsInitialized.value) {
            pendingLetter = letter
            return
        }
        if (_isArabicVoiceAvailable.value) {
            try {
                tts?.speak(
                    letter.ttsText,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "letter_${letter.glyph}_${System.nanoTime()}"
                )
            } catch (_: Exception) {
                playCuePing()
            }
        } else {
            playCuePing()
        }
    }

    fun playLaserAndExplosion(perfectSync: Boolean) {
        if (isMuted) return
        sfxExecutor.execute {
            val sampleRate = 22050
            val durationMs = if (perfectSync) 260 else 200
            val numSamples = (sampleRate * durationMs) / 1000
            val samples = ShortArray(numSamples)
            val rand = Random(System.nanoTime())

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples

                // Laser pew in first 25% + crunchy explosion & sparkle chime
                val laserPart = if (progress < 0.25) {
                    val f = 1100.0 - (progress / 0.25) * 750.0
                    sin(2.0 * PI * f * t) * (1.0 - progress / 0.25) * 0.55
                } else 0.0

                val boomEnv = exp(-t * 14.0)
                val noise = (rand.nextDouble() * 2.0 - 1.0) * boomEnv * 0.45
                val chimeFreq = if (perfectSync) 880.0 + progress * 440.0 else 660.0 + progress * 220.0
                val chime = sin(2.0 * PI * chimeFreq * t) * exp(-t * 9.0) * 0.45

                val mixed = (laserPart + noise + chime).coerceIn(-1.0, 1.0)
                samples[i] = (mixed * Short.MAX_VALUE * 0.75).toInt().toShort()
            }
            playPcm(samples, sampleRate)
        }
    }

    fun playWrongHit() {
        if (isMuted) return
        sfxExecutor.execute {
            val sampleRate = 22050
            val durationMs = 150
            val numSamples = (sampleRate * durationMs) / 1000
            val samples = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                val freq = 210.0 - progress * 85.0
                val env = (1.0 - progress) * 0.65
                val wave = (sin(2.0 * PI * freq * t) + 0.4 * sin(2.0 * PI * freq * 2.0 * t)) * env
                samples[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.65).toInt().toShort()
            }
            playPcm(samples, sampleRate)
        }
    }

    fun playGameOver() {
        if (isMuted) return
        sfxExecutor.execute {
            val sampleRate = 22050
            val durationMs = 420
            val numSamples = (sampleRate * durationMs) / 1000
            val samples = ShortArray(numSamples)
            val notes = doubleArrayOf(440.0, 349.23, 261.63)

            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val idx = ((i * notes.size) / numSamples).coerceAtMost(notes.lastIndex)
                val localProgress = ((i.toDouble() * notes.size) / numSamples) - idx
                val env = (1.0 - localProgress * 0.6) * 0.6
                val wave = sin(2.0 * PI * notes[idx] * t) * env
                samples[i] = (wave.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.6).toInt().toShort()
            }
            playPcm(samples, sampleRate)
        }
    }

    private fun playCuePing() {
        if (isMuted) return
        sfxExecutor.execute {
            val sampleRate = 22050
            val durationMs = 110
            val numSamples = (sampleRate * durationMs) / 1000
            val samples = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 22.0)
                val wave = sin(2.0 * PI * 740.0 * t) * env
                samples[i] = (wave * Short.MAX_VALUE * 0.5).toInt().toShort()
            }
            playPcm(samples, sampleRate)
        }
    }

    private fun playPcm(samples: ShortArray, sampleRate: Int) {
        var track: AudioTrack? = null
        try {
            val bufferSize = samples.size * 2
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(bufferSize)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(((samples.size * 1000L) / sampleRate) + 25L)
        } catch (_: Exception) {
            // Gracefully ignore audio hardware issues on headless environments
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        sfxExecutor.shutdownNow()
    }
}
