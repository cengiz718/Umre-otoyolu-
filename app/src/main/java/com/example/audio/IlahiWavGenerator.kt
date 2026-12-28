package com.example.audio

import android.content.Context
import com.example.data.IlahiTrack
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Renders offline Turkish Maqam instrumental ilahi tracks (Hicaz, Uşşak, Rast)
 * into cached 16-bit mono WAV files so ExoPlayer & Android Auto can stream,
 * seek, pause, resume, and skip tracks natively without network access.
 */
object IlahiWavGenerator {

    private const val SAMPLE_RATE = 22050
    private const val CHANNELS = 1
    private const val BITS_PER_SAMPLE = 16

    fun getOrCreateWavFile(context: Context, track: IlahiTrack): File {
        val dir = File(context.cacheDir, "ilahi_audio").apply { mkdirs() }
        val target = File(dir, "umre_${track.name.lowercase()}_v1.wav")
        if (target.exists() && target.length() > 4096L) {
            return target
        }

        val totalBeats = track.stepDurationsBeats.sum()
        val secPerBeat = 60.0 / track.bpm
        val totalSeconds = (totalBeats * secPerBeat).coerceIn(25.0, 90.0)
        val totalSamples = (totalSeconds * SAMPLE_RATE).toInt()
        val dataBytes = totalSamples * 2

        val tmp = File(dir, "${target.name}.tmp")
        BufferedOutputStream(FileOutputStream(tmp), 16_384).use { out ->
            out.write(buildWavHeader(dataBytes))

            val rng = Random(track.ordinal * 97 + 13)
            val beatSamples = (secPerBeat * SAMPLE_RATE).toInt().coerceAtLeast(1)

            var stepIdx = 0
            var stepSamplePos = 0
            var dronePhase1 = 0.0
            var dronePhase2 = 0.0
            var neyPhase = 0.0
            var smoothFreq = track.scaleHz[0]
            var breathLow = 0.0
            var drumAgeSec = 0.0

            val buffer = ByteBuffer.allocate(2048).order(ByteOrder.LITTLE_ENDIAN)

            for (sampleIndex in 0 until totalSamples) {
                val t = sampleIndex.toDouble() / SAMPLE_RATE
                val stepBeats = track.stepDurationsBeats[stepIdx % track.stepDurationsBeats.size]
                val noteIdx = track.pattern[stepIdx % track.pattern.size]
                val stepSamplesTotal = (stepBeats * secPerBeat * SAMPLE_RATE).toInt().coerceAtLeast(1)
                val noteProgress = stepSamplePos.toDouble() / stepSamplesTotal.toDouble()

                // Global smooth fade in/out for seamless looping
                val fadeIn = (t / 1.5).coerceIn(0.0, 1.0)
                val fadeOut = ((totalSeconds - t) / 2.2).coerceIn(0.0, 1.0)
                val loopEnv = fadeIn * fadeOut

                // Warm tonic + fifth drone
                dronePhase1 += 2.0 * PI * track.droneHz / SAMPLE_RATE
                dronePhase2 += 2.0 * PI * (track.droneHz * 1.498) / SAMPLE_RATE
                val droneEnv = 0.55 + 0.45 * sin(2.0 * PI * 0.09 * t)
                val drone = (sin(dronePhase1) * 0.14 + sin(dronePhase2) * 0.06) * droneEnv

                // Soft bendir / def pulse
                if (sampleIndex % beatSamples == 0) drumAgeSec = 0.0
                val isAccent = (sampleIndex / beatSamples) % 4 == 0
                val drumFreq = if (isAccent) 78.0 else 112.0
                val drumAmp = if (isAccent) 0.16 else 0.08
                val drum = if (drumAgeSec < 0.35) {
                    sin(2.0 * PI * drumFreq * drumAgeSec) * exp(-drumAgeSec * 14.0) * drumAmp
                } else {
                    0.0
                }
                drumAgeSec += 1.0 / SAMPLE_RATE

                // Breathy ney lead melody
                val ney = if (noteIdx >= 0) {
                    val targetFreq = track.scaleHz[noteIdx.coerceIn(0, track.scaleHz.lastIndex)]
                    smoothFreq += (targetFreq - smoothFreq) * 0.0024
                    val vibrato = 1.0 + 0.0045 * sin(2.0 * PI * 4.5 * t) * (noteProgress.coerceAtMost(0.4) / 0.4)
                    neyPhase += 2.0 * PI * (smoothFreq * vibrato) / SAMPLE_RATE

                    val attack = (noteProgress / 0.14).coerceIn(0.0, 1.0).pow(1.4)
                    val release = ((1.0 - noteProgress) / 0.24).coerceIn(0.0, 1.0).pow(1.5)
                    val env = attack * release

                    val white = rng.nextDouble(-1.0, 1.0)
                    breathLow = breathLow * 0.90 + white * 0.10

                    val core = sin(neyPhase) * 0.62 +
                        sin(neyPhase * 2.0) * 0.20 +
                        sin(neyPhase * 3.0) * 0.06 +
                        breathLow * 0.09
                    core * env * 0.48
                } else {
                    0.0
                }

                val raw = (drone + ney + drum) * loopEnv
                val shaped = raw / (1.0 + abs(raw) * 0.35)
                val pcm = (shaped * 30000.0).toInt().coerceIn(-32767, 32767).toShort()
                buffer.putShort(pcm)
                if (!buffer.hasRemaining()) {
                    out.write(buffer.array())
                    buffer.clear()
                }

                stepSamplePos++
                if (stepSamplePos >= stepSamplesTotal) {
                    stepSamplePos = 0
                    stepIdx++
                }
            }

            if (buffer.position() > 0) {
                out.write(buffer.array(), 0, buffer.position())
            }
        }

        if (target.exists()) target.delete()
        tmp.renameTo(target)
        return target
    }

    private fun buildWavHeader(dataSizeBytes: Int): ByteArray {
        val byteRate = SAMPLE_RATE * CHANNELS * (BITS_PER_SAMPLE / 8)
        val blockAlign = CHANNELS * (BITS_PER_SAMPLE / 8)
        return ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSizeBytes)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16) // PCM chunk size
            putShort(1.toShort()) // Audio format: PCM
            putShort(CHANNELS.toShort())
            putInt(SAMPLE_RATE)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(BITS_PER_SAMPLE.toShort())
            put("data".toByteArray())
            putInt(dataSizeBytes)
        }.array()
    }
}
