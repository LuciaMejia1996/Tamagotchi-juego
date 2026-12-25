package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

class RetroSoundPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var enabled: Boolean = true

    private val sampleRate = 44100
    private val soundIds = ConcurrentHashMap<Sfx, Int>()
    private val loadedIds = ConcurrentHashMap.newKeySet<Int>()
    private val pcmCache = ConcurrentHashMap<Sfx, ShortArray>()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private enum class Sfx(val fileName: String, val notes: List<Pair<Double, Int>>) {
        CLICK("click.wav", listOf(880.0 to 55, 1175.0 to 40)),
        BACK("back.wav", listOf(587.0 to 60, 392.0 to 75)),
        EAT("eat.wav", listOf(440.0 to 65, 587.0 to 65, 784.0 to 85)),
        HAPPY("happy.wav", listOf(523.0 to 75, 659.0 to 75, 784.0 to 90, 1046.0 to 160)),
        CLEAN("clean.wav", listOf(660.0 to 60, 880.0 to 60, 1175.0 to 90, 1318.0 to 110)),
        HEAL("heal.wav", listOf(587.0 to 80, 740.0 to 80, 880.0 to 100, 1175.0 to 140)),
        ALERT("alert.wav", listOf(880.0 to 100, 0.0 to 55, 880.0 to 100, 0.0 to 55, 1046.0 to 130)),
        MISS("miss.wav", listOf(330.0 to 100, 247.0 to 150)),
        HATCH("hatch.wav", listOf(523.0 to 80, 659.0 to 80, 784.0 to 80, 659.0 to 65, 1046.0 to 220)),
        EVOLUTION(
            "evolution.wav",
            listOf(
                523.0 to 85, 587.0 to 85, 659.0 to 85, 784.0 to 110,
                659.0 to 75, 880.0 to 110, 1046.0 to 260
            )
        ),
        FAREWELL("farewell.wav", listOf(523.0 to 200, 440.0 to 200, 392.0 to 240, 330.0 to 360))
    }

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            } else {
                Log.w(TAG, "SoundPool failed to load sampleId=$sampleId status=$status")
            }
        }
        preloadAllSounds()
    }

    private fun preloadAllSounds() {
        scope.launch {
            runCatching {
                val dir = File(appContext.cacheDir, "pixopet_sfx").apply { mkdirs() }
                Sfx.entries.forEach { sfx ->
                    val pcm = synthesizeNotes(sfx.notes)
                    pcmCache[sfx] = pcm
                    val wavFile = File(dir, sfx.fileName)
                    writeWav(wavFile, pcm)
                    val id = soundPool.load(wavFile.absolutePath, 1)
                    if (id > 0) {
                        soundIds[sfx] = id
                    }
                }
            }.onFailure { err ->
                Log.w(TAG, "Failed preloading retro SFX", err)
            }
        }
    }

    fun playClick() = play(Sfx.CLICK)
    fun playBack() = play(Sfx.BACK)
    fun playEat() = play(Sfx.EAT)
    fun playHappy() = play(Sfx.HAPPY)
    fun playClean() = play(Sfx.CLEAN)
    fun playHeal() = play(Sfx.HEAL)
    fun playAlert() = play(Sfx.ALERT)
    fun playMiss() = play(Sfx.MISS)
    fun playHatch() = play(Sfx.HATCH)
    fun playEvolution() = play(Sfx.EVOLUTION)
    fun playFarewell() = play(Sfx.FAREWELL)

    fun release() {
        scope.cancel()
        runCatching { soundPool.release() }
    }

    private fun play(sfx: Sfx) {
        if (!enabled) return
        val id = soundIds[sfx]
        if (id != null && loadedIds.contains(id)) {
            val streamId = soundPool.play(id, 1.0f, 1.0f, 1, 0, 1.0f)
            if (streamId != 0) return
        }
        // Reliable AudioTrack fallback if SoundPool is still warming up or returned 0
        scope.launch {
            playWithAudioTrack(sfx)
        }
    }

    private fun playWithAudioTrack(sfx: Sfx) {
        var track: AudioTrack? = null
        try {
            val pcm = pcmCache[sfx] ?: synthesizeNotes(sfx.notes).also { pcmCache[sfx] = it }
            val minBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)
            val bufferBytes = max(pcm.size * 2, minBytes)

            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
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
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            track.setVolume(1.0f)
            track.play()
            track.write(pcm, 0, pcm.size)
            val durationMs = sfx.notes.sumOf { it.second }.toLong() + 120L
            Thread.sleep(durationMs)
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack fallback error for ${sfx.name}", e)
        } finally {
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }

    private fun synthesizeNotes(notes: List<Pair<Double, Int>>): ShortArray {
        val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
        if (totalSamples <= 0) return ShortArray(0)
        val buffer = ShortArray(totalSamples)
        var offset = 0
        val attackSamples = (sampleRate * 0.004).toInt() // 4ms
        val releaseSamples = (sampleRate * 0.008).toInt() // 8ms

        for ((freq, durationMs) in notes) {
            val count = (sampleRate * durationMs) / 1000
            for (i in 0 until count) {
                if (offset + i >= buffer.size) break
                val env = when {
                    i < attackSamples -> i.toFloat() / attackSamples
                    i > count - releaseSamples -> ((count - i).coerceAtLeast(0)).toFloat() / releaseSamples
                    else -> 1f
                }
                val sample = if (freq <= 0.0) {
                    0.0
                } else {
                    // Warm 8-bit chiptune pulse + sine blend for clear audibility on phone speakers
                    val angle = 2.0 * PI * freq * i / sampleRate
                    val fundamental = sin(angle)
                    val square = if (fundamental >= 0.0) 1.0 else -1.0
                    val harmonic = sin(angle * 2.0) * 0.2
                    (square * 0.55 + fundamental * 0.35 + harmonic) * 0.72
                }
                val pcmValue = (sample * env * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[offset + i] = pcmValue.toShort()
            }
            offset += count
        }
        return buffer
    }

    private fun writeWav(file: File, pcm: ShortArray) {
        val dataSize = pcm.size * 2
        val byteRate = sampleRate * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1) // PCM format
            putShort(1) // Mono
            putInt(sampleRate)
            putInt(byteRate)
            putShort(2) // Block align
            putShort(16) // Bits per sample
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }
        val dataBuffer = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (sample in pcm) {
            dataBuffer.putShort(sample)
        }
        FileOutputStream(file).use { out ->
            out.write(header.array())
            out.write(dataBuffer.array())
        }
    }

    companion object {
        private const val TAG = "RetroSoundPlayer"
    }
}
