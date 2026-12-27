package com.mustafaajami.tasaly.games.lettershooter

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Base64
import java.util.concurrent.Executors
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.DataLine
import javax.sound.sampled.SourceDataLine
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class ArabicAudioEngine {

    private val sfxExecutor = Executors.newSingleThreadExecutor()
    private val ttsExecutor = Executors.newSingleThreadExecutor()

    private val _isArabicVoiceAvailable = MutableStateFlow(false)
    val isArabicVoiceAvailable: StateFlow<Boolean> = _isArabicVoiceAvailable.asStateFlow()

    private val _isTtsInitialized = MutableStateFlow(false)
    val isTtsInitialized: StateFlow<Boolean> = _isTtsInitialized.asStateFlow()

    @Volatile
    var isMuted: Boolean = false

    @Volatile
    private var arabicVoiceName: String? = null

    @Volatile
    private var currentTtsProcess: Process? = null

    init {
        ttsExecutor.execute {
            try {
                val script = """
                    Add-Type -AssemblyName System.Speech
                    ${'$'}s = New-Object System.Speech.Synthesis.SpeechSynthesizer
                    ${'$'}v = ${'$'}s.GetInstalledVoices() | Where-Object { ${'$'}_.Enabled -and ${'$'}_.VoiceInfo.Culture.Name -like 'ar*' } | Select-Object -First 1
                    if (${'$'}v) { Write-Output ${'$'}v.VoiceInfo.Name }
                """.trimIndent()
                val encoded = Base64.getEncoder().encodeToString(script.toByteArray(Charsets.UTF_16LE))
                val proc = ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-EncodedCommand", encoded)
                    .redirectErrorStream(true)
                    .start()
                val out = proc.inputStream.bufferedReader().readText().trim()
                proc.waitFor()
                if (out.isNotEmpty()) {
                    arabicVoiceName = out
                    _isArabicVoiceAvailable.value = true
                }
            } catch (_: Exception) {
                _isArabicVoiceAvailable.value = false
            } finally {
                _isTtsInitialized.value = true
            }
        }
    }

    fun speakLetter(letter: ArabicLetter) {
        if (isMuted) return
        val voice = arabicVoiceName
        if (voice != null && _isArabicVoiceAvailable.value) {
            ttsExecutor.execute {
                try {
                    currentTtsProcess?.destroyForcibly()
                    val safeVoice = voice.replace("'", "''")
                    val safeText = letter.ttsText.replace("'", "''")
                    val script = """
                        Add-Type -AssemblyName System.Speech
                        ${'$'}s = New-Object System.Speech.Synthesis.SpeechSynthesizer
                        ${'$'}s.SelectVoice('$safeVoice')
                        ${'$'}s.Rate = -1
                        ${'$'}s.Speak('$safeText')
                    """.trimIndent()
                    val encoded = Base64.getEncoder().encodeToString(script.toByteArray(Charsets.UTF_16LE))
                    val proc = ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-EncodedCommand", encoded)
                        .start()
                    currentTtsProcess = proc
                    proc.waitFor()
                } catch (_: Exception) {
                    playCuePing()
                }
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
        var line: SourceDataLine? = null
        try {
            val format = AudioFormat(sampleRate.toFloat(), 16, 1, true, false)
            val info = DataLine.Info(SourceDataLine::class.java, format)
            if (!AudioSystem.isLineSupported(info)) return
            line = AudioSystem.getLine(info) as SourceDataLine
            line.open(format)
            line.start()
            val bytes = ByteArray(samples.size * 2)
            ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(samples)
            line.write(bytes, 0, bytes.size)
            line.drain()
        } catch (_: Exception) {
        } finally {
            try {
                line?.stop()
                line?.close()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        try {
            currentTtsProcess?.destroyForcibly()
        } catch (_: Exception) {
        }
        currentTtsProcess = null
        ttsExecutor.shutdownNow()
        sfxExecutor.shutdownNow()
    }
}
