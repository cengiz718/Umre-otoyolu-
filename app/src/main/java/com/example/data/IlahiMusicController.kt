package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

enum class IlahiTrack(
    val title: String,
    val subtitle: String,
    val droneHz: Double,
    val scaleHz: DoubleArray,
    val pattern: IntArray,
    val stepDurationsBeats: DoubleArray,
    val bpm: Double
) {
    HICAZ(
        title = "Hicaz Ney",
        subtitle = "Medine Huzuru • Ney & Def",
        droneHz = 146.83, // D3
        // D4, Eb4, F#4, G4, A4, Bb4, C5, D5
        scaleHz = doubleArrayOf(293.66, 311.13, 369.99, 392.00, 440.00, 466.16, 523.25, 587.33),
        pattern = intArrayOf(0, 2, 3, 4, -1, 4, 5, 4, 3, 2, 3, 2, 1, 0, -1, 4, 6, 7, 6, 5, 4, 3, 2, 1, 0),
        stepDurationsBeats = doubleArrayOf(
            2.0, 1.5, 1.5, 2.5, 1.0, 1.5, 1.5, 2.0, 1.0, 1.5, 1.5, 1.5, 1.5, 3.0, 1.5,
            2.0, 1.5, 2.5, 1.5, 1.5, 2.0, 1.5, 1.5, 2.0, 3.5
        ),
        bpm = 58.0
    ),
    USSAK(
        title = "Uşşak İlahi",
        subtitle = "Sakin Kervan • Manevi Nağme",
        droneHz = 110.00, // A2
        // A3, ~Bb3 (koma flat B), C4, D4, E4, F4, G4, A4
        scaleHz = doubleArrayOf(220.00, 243.50, 261.63, 293.66, 329.63, 349.23, 392.00, 440.00),
        pattern = intArrayOf(0, 1, 2, 3, 4, 3, 2, 1, 0, -1, 3, 4, 5, 4, 3, 2, 1, 2, 1, 0, -1),
        stepDurationsBeats = doubleArrayOf(
            2.0, 1.5, 1.5, 2.0, 2.5, 1.5, 1.5, 1.5, 3.0, 1.0,
            2.0, 1.5, 2.5, 1.5, 1.5, 1.5, 1.5, 1.5, 2.0, 3.5, 1.5
        ),
        bpm = 62.0
    ),
    RAST(
        title = "Rast Yolculuk",
        subtitle = "Sabah Yolculuğu • Huzurlu Ney",
        droneHz = 196.00, // G3
        // G3, A3, B3(segah flat), C4, D4, E4, F#4, G4
        scaleHz = doubleArrayOf(196.00, 220.00, 243.00, 261.63, 293.66, 329.63, 369.99, 392.00),
        pattern = intArrayOf(0, 2, 3, 4, 5, 4, 3, 2, 3, 4, -1, 4, 6, 7, 6, 5, 4, 3, 2, 1, 0),
        stepDurationsBeats = doubleArrayOf(
            2.0, 1.5, 1.5, 2.0, 2.5, 1.5, 1.5, 1.5, 1.5, 2.5, 1.0,
            2.0, 1.5, 2.5, 1.5, 1.5, 1.5, 1.5, 1.5, 2.0, 3.5
        ),
        bpm = 64.0
    )
}

@Stable
class IlahiMusicController(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var synthJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private var mediaPlayer: MediaPlayer? = null

    var isPlaying by mutableStateOf(false)
        private set

    var selectedTrack by mutableStateOf(IlahiTrack.HICAZ)
        private set

    var volume by mutableFloatStateOf(0.75f)
        private set

    var isMuted by mutableStateOf(false)
        private set

    var customAudioUri by mutableStateOf<Uri?>(null)
        private set

    var customAudioTitle by mutableStateOf<String?>(null)
        private set

    var useCustomAudio by mutableStateOf(false)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    val activeTitle: String
        get() = if (useCustomAudio && !customAudioTitle.isNullOrBlank()) {
            customAudioTitle!!
        } else {
            selectedTrack.title
        }

    val activeSubtitle: String
        get() = if (useCustomAudio && customAudioUri != null) {
            "Seçilen Cihaz İlahisi"
        } else {
            selectedTrack.subtitle
        }

    private fun effectiveGain(): Float = if (isMuted) 0f else volume.coerceIn(0f, 1f)

    fun togglePlayPause() {
        if (isPlaying) pause() else play()
    }

    fun play() {
        statusMessage = null
        if (useCustomAudio && customAudioUri != null) {
            playCustomUri(customAudioUri!!)
        } else {
            startSynth(selectedTrack)
        }
    }

    fun pause() {
        isPlaying = false
        stopSynth()
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (_: Exception) {
        }
    }

    fun stop() {
        isPlaying = false
        stopSynth()
        releaseMediaPlayer()
    }

    fun selectTrack(track: IlahiTrack) {
        val wasPlaying = isPlaying
        useCustomAudio = false
        selectedTrack = track
        statusMessage = null
        releaseMediaPlayer()
        if (wasPlaying) {
            startSynth(track)
        }
    }

    fun setCustomAudio(uri: Uri) {
        val label = resolveFileName(uri) ?: "Özel İlahi"
        customAudioUri = uri
        customAudioTitle = label
        useCustomAudio = true
        statusMessage = null
        stopSynth()
        playCustomUri(uri)
    }

    fun updateVolume(newVolume: Float) {
        volume = newVolume.coerceIn(0f, 1f)
        if (volume > 0f && isMuted) isMuted = false
        val gain = effectiveGain()
        try {
            mediaPlayer?.setVolume(gain, gain)
        } catch (_: Exception) {
        }
    }

    fun toggleMute() {
        isMuted = !isMuted
        val gain = effectiveGain()
        try {
            mediaPlayer?.setVolume(gain, gain)
        } catch (_: Exception) {
        }
    }

    private fun playCustomUri(uri: Uri) {
        stopSynth()
        releaseMediaPlayer()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                isLooping = true
                setDataSource(context, uri)
                setOnPreparedListener { player ->
                    val gain = effectiveGain()
                    player.setVolume(gain, gain)
                    player.start()
                    this@IlahiMusicController.isPlaying = true
                }
                setOnErrorListener { _, _, _ ->
                    this@IlahiMusicController.isPlaying = false
                    statusMessage = "Ses dosyası çalınamadı. Dahili ney ilahisine geçebilirsiniz."
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            isPlaying = false
            statusMessage = "Ses dosyası açılamadı: ${e.localizedMessage ?: "Bilinmeyen hata"}"
        }
    }

    private fun startSynth(track: IlahiTrack) {
        releaseMediaPlayer()
        stopSynth()
        isPlaying = true

        synthJob = scope.launch {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val at = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack = at
            try {
                at.play()
                val chunkSamples = 1024
                val pcm = ShortArray(chunkSamples)
                val secPerBeat = 60.0 / track.bpm
                val rng = Random(42)

                var sampleIndex = 0L
                var stepIdx = 0
                var stepSamplePos = 0
                var dronePhase1 = 0.0
                var dronePhase2 = 0.0
                var neyPhase = 0.0
                var smoothFreq = track.scaleHz[0]
                var breathLow = 0.0
                var drumAgeSec = 0.0
                val beatSamples = (secPerBeat * sampleRate).toInt().coerceAtLeast(1)

                while (isActive && isPlaying) {
                    val gain = effectiveGain().toDouble()
                    val stepBeats = track.stepDurationsBeats[stepIdx % track.stepDurationsBeats.size]
                    val noteIdx = track.pattern[stepIdx % track.pattern.size]
                    val stepSamplesTotal = (stepBeats * secPerBeat * sampleRate).toInt().coerceAtLeast(1)

                    for (i in 0 until chunkSamples) {
                        val t = sampleIndex.toDouble() / sampleRate
                        val noteProgress = stepSamplePos.toDouble() / stepSamplesTotal.toDouble()

                        // Soft warm drone (D/A/G root + fifth harmonic)
                        dronePhase1 += 2.0 * PI * track.droneHz / sampleRate
                        dronePhase2 += 2.0 * PI * (track.droneHz * 1.498) / sampleRate
                        val droneEnv = 0.55 + 0.45 * sin(2.0 * PI * 0.09 * t)
                        val drone = (sin(dronePhase1) * 0.14 + sin(dronePhase2) * 0.06) * droneEnv

                        // Subtle bendir / def pulse on slow beats (soft warm skin thump)
                        val beatPos = sampleIndex % beatSamples
                        if (beatPos == 0L) drumAgeSec = 0.0
                        val isAccentBeat = (sampleIndex / beatSamples) % 4 == 0L
                        val drumFreq = if (isAccentBeat) 78.0 else 112.0
                        val drumAmp = if (isAccentBeat) 0.16 else 0.08
                        val drum = if (drumAgeSec < 0.35) {
                            sin(2.0 * PI * drumFreq * drumAgeSec) * exp(-drumAgeSec * 14.0) * drumAmp
                        } else {
                            0.0
                        }
                        drumAgeSec += 1.0 / sampleRate

                        // Breathy ney lead with smooth legato glide and subtle vibrato
                        val ney = if (noteIdx >= 0) {
                            val targetFreq = track.scaleHz[noteIdx.coerceIn(0, track.scaleHz.lastIndex)]
                            smoothFreq += (targetFreq - smoothFreq) * 0.0022
                            val vibrato = 1.0 + 0.0045 * sin(2.0 * PI * 4.6 * t) * (noteProgress.coerceAtMost(0.4) / 0.4)
                            neyPhase += 2.0 * PI * (smoothFreq * vibrato) / sampleRate

                            // Smooth breath attack & gentle tail release
                            val attack = (noteProgress / 0.14).coerceIn(0.0, 1.0).pow(1.4)
                            val release = ((1.0 - noteProgress) / 0.24).coerceIn(0.0, 1.0).pow(1.5)
                            val env = attack * release

                            // Soft filtered breath noise
                            val white = rng.nextDouble(-1.0, 1.0)
                            breathLow = breathLow * 0.90 + white * 0.10

                            val core = sin(neyPhase) * 0.62 +
                                sin(neyPhase * 2.0) * 0.20 +
                                sin(neyPhase * 3.0) * 0.06 +
                                breathLow * 0.09
                            core * env * 0.46
                        } else {
                            0.0
                        }

                        // Combine & gentle soft clip so it sounds silky and warm on phone speakers
                        val raw = (drone + ney + drum) * gain
                        val shaped = raw / (1.0 + kotlin.math.abs(raw) * 0.4)
                        pcm[i] = (shaped * 30000.0).toInt().coerceIn(-32767, 32767).toShort()

                        sampleIndex++
                        stepSamplePos++
                        if (stepSamplePos >= stepSamplesTotal) {
                            stepSamplePos = 0
                            stepIdx++
                        }
                    }

                    if (!isActive || !isPlaying) break
                    at.write(pcm, 0, chunkSamples)
                }
            } catch (_: Exception) {
            } finally {
                try {
                    at.stop()
                } catch (_: Exception) {
                }
                try {
                    at.release()
                } catch (_: Exception) {
                }
                if (audioTrack === at) audioTrack = null
            }
        }
    }

    private fun stopSynth() {
        synthJob?.cancel()
        synthJob = null
        val track = audioTrack
        audioTrack = null
        if (track != null) {
            try {
                track.pause()
                track.flush()
            } catch (_: Exception) {
            }
        }
    }

    private fun releaseMediaPlayer() {
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            try {
                mp.stop()
            } catch (_: Exception) {
            }
            try {
                mp.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun resolveFileName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0)?.substringBeforeLast('.') else null
                }
        } catch (_: Exception) {
            null
        }
    }

    fun release() {
        stop()
        scope.cancel()
    }
}

@Composable
fun rememberIlahiMusicController(): IlahiMusicController {
    val context = LocalContext.current
    val controller = remember { IlahiMusicController(context.applicationContext) }
    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    return controller
}
