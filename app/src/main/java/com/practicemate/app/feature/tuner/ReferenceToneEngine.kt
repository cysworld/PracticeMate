package com.practicemate.app.feature.tuner

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

class ReferenceToneEngine(
    private val onError: (String) -> Unit,
) {
    private val isRunning = AtomicBoolean(false)
    private val targetFrequency = AtomicReference(DEFAULT_FREQUENCY)
    private var playbackThread: Thread? = null

    @Volatile
    private var audioTrack: AudioTrack? = null

    fun start(frequency: Float): Boolean {
        if (!frequency.isFinite() || frequency <= 0f) return false
        targetFrequency.set(frequency)
        if (!isRunning.compareAndSet(false, true)) return true

        playbackThread = thread(name = "PracticeMate-ReferenceTone") {
            playAudio()
        }
        return true
    }

    fun updateFrequency(frequency: Float) {
        if (frequency.isFinite() && frequency > 0f) targetFrequency.set(frequency)
    }

    fun stop() {
        if (!isRunning.compareAndSet(true, false)) return
        runCatching { audioTrack?.pause() }
        playbackThread?.interrupt()
        playbackThread?.join(800)
        playbackThread = null
    }

    private fun playAudio() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
        val minimumBufferBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        val bufferFrames = max(512, minimumBufferBytes / Short.SIZE_BYTES)
        val outputBuffer = ShortArray(bufferFrames)
        var phase = 0.0
        var currentFrequency = targetFrequency.get().toDouble()
        var attack = 0.0

        try {
            val track = buildAudioTrack(bufferFrames)
            audioTrack = track
            if (track.state != AudioTrack.STATE_INITIALIZED) error("音频输出初始化失败")
            track.play()

            while (isRunning.get() && !Thread.currentThread().isInterrupted) {
                for (index in outputBuffer.indices) {
                    val requestedFrequency = targetFrequency.get().toDouble()
                    currentFrequency += (requestedFrequency - currentFrequency) * FREQUENCY_SMOOTHING
                    phase += 2.0 * PI * currentFrequency / SAMPLE_RATE
                    if (phase >= 2.0 * PI) phase -= 2.0 * PI
                    attack = (attack + ATTACK_INCREMENT).coerceAtMost(1.0)

                    val wave = FUNDAMENTAL_LEVEL * sin(phase) + HARMONIC_LEVEL * sin(phase * 2.0)
                    outputBuffer[index] = (wave * attack * Short.MAX_VALUE)
                        .roundToInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
                writeFully(track, outputBuffer)
            }
        } catch (error: Exception) {
            if (isRunning.get()) onError(error.message ?: "无法播放对音音高")
        } finally {
            isRunning.set(false)
            runCatching { audioTrack?.pause() }
            runCatching { audioTrack?.flush() }
            runCatching { audioTrack?.release() }
            audioTrack = null
        }
    }

    private fun buildAudioTrack(bufferFrames: Int): AudioTrack {
        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setBufferSizeInBytes(bufferFrames * Short.SIZE_BYTES)
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            .build()
    }

    private fun writeFully(track: AudioTrack, buffer: ShortArray) {
        var writtenFrames = 0
        while (writtenFrames < buffer.size && isRunning.get()) {
            val result = track.write(
                buffer,
                writtenFrames,
                buffer.size - writtenFrames,
                AudioTrack.WRITE_BLOCKING,
            )
            if (result < 0) error("音频输出中断：$result")
            writtenFrames += result
        }
    }

    private companion object {
        const val SAMPLE_RATE = 48_000
        const val DEFAULT_FREQUENCY = 440f
        const val FREQUENCY_SMOOTHING = 0.0025
        const val ATTACK_INCREMENT = 1.0 / 480.0
        const val FUNDAMENTAL_LEVEL = 0.38
        const val HARMONIC_LEVEL = 0.06
    }
}
