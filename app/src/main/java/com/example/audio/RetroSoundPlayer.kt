package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class RetroSoundPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile var enabled: Boolean = true

    fun playClick() = playSequence(listOf(880.0 to 35))
    fun playBack() = playSequence(listOf(520.0 to 40, 390.0 to 45))
    fun playEat() = playSequence(listOf(440.0 to 45, 587.0 to 45, 660.0 to 55))
    fun playHappy() = playSequence(listOf(523.0 to 55, 659.0 to 55, 784.0 to 70, 1046.0 to 110))
    fun playClean() = playSequence(listOf(660.0 to 40, 880.0 to 40, 1174.0 to 80))
    fun playHeal() = playSequence(listOf(587.0 to 60, 740.0 to 60, 880.0 to 90))
    fun playAlert() = playSequence(listOf(784.0 to 70, 0.0 to 40, 784.0 to 70))
    fun playMiss() = playSequence(listOf(330.0 to 80, 240.0 to 110))
    fun playHatch() = playSequence(
        listOf(523.0 to 60, 659.0 to 60, 784.0 to 60, 659.0 to 50, 1046.0 to 160)
    )
    fun playEvolution() = playSequence(
        listOf(
            523.0 to 70, 587.0 to 70, 659.0 to 70, 784.0 to 90,
            659.0 to 60, 880.0 to 90, 1046.0 to 210
        )
    )
    fun playFarewell() = playSequence(
        listOf(523.0 to 180, 440.0 to 180, 392.0 to 220, 330.0 to 320)
    )

    private fun playSequence(notes: List<Pair<Double, Int>>) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        if (offset + i >= buffer.size) break
                        val env = when {
                            i < 120 -> i / 120f
                            i > count - 180 -> ((count - i).coerceAtLeast(0)) / 180f
                            else -> 1f
                        }
                        val value = if (freq <= 0.0) {
                            0.0
                        } else {
                            // Classic 8-bit soft square wave
                            val phase = sin(2.0 * PI * freq * i / sampleRate)
                            if (phase >= 0.0) 0.45 else -0.45
                        }
                        buffer[offset + i] = (value * env * Short.MAX_VALUE * 0.25).toInt().toShort()
                    }
                    offset += count
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                val sleepMs = notes.sumOf { it.second }.toLong() + 120L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            }
        }
    }
}
