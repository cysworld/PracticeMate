package com.practicemate.app.feature.tuner

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Process
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import kotlin.math.max
import kotlin.math.sqrt

data class TunerReading(
    val frequency: Float,
    val signalLevel: Float,
)

class TunerEngine(
    private val onReading: (TunerReading?) -> Unit,
    private val onError: (String) -> Unit,
) {
    private val isRunning = AtomicBoolean(false)
    private var recordingThread: Thread? = null

    @Volatile
    private var audioRecord: AudioRecord? = null

    @SuppressLint("MissingPermission")
    fun start(): Boolean {
        if (!isRunning.compareAndSet(false, true)) return true

        recordingThread = thread(name = "PracticeMate-Tuner") {
            recordAudio()
        }
        return true
    }

    fun stop() {
        if (!isRunning.compareAndSet(true, false)) return
        runCatching { audioRecord?.stop() }
        recordingThread?.interrupt()
        recordingThread?.join(800)
        recordingThread = null
        onReading(null)
    }

    @SuppressLint("MissingPermission")
    private fun recordAudio() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
        val detector = YinPitchDetector(SAMPLE_RATE, DETECTION_BUFFER_SIZE)
        val shortBuffer = ShortArray(DETECTION_BUFFER_SIZE)
        val floatBuffer = FloatArray(DETECTION_BUFFER_SIZE)
        val recentFrequencies = ArrayDeque<Float>()

        try {
            val minimumBufferBytes = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            if (minimumBufferBytes <= 0) error("设备不支持所需的麦克风格式")

            val recorder = AudioRecord.Builder()
                .setAudioSource(MediaRecorder.AudioSource.DEFAULT)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(max(minimumBufferBytes, DETECTION_BUFFER_SIZE * Short.SIZE_BYTES * 2))
                .build()
            audioRecord = recorder

            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                error("麦克风初始化失败")
            }

            recorder.startRecording()
            if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                error("无法开始录音")
            }

            while (isRunning.get() && !Thread.currentThread().isInterrupted) {
                var samplesRead = 0
                while (samplesRead < shortBuffer.size && isRunning.get()) {
                    val count = recorder.read(
                        shortBuffer,
                        samplesRead,
                        shortBuffer.size - samplesRead,
                        AudioRecord.READ_BLOCKING,
                    )
                    if (count < 0) error("麦克风读取中断：$count")
                    samplesRead += count
                }
                if (!isRunning.get()) break

                var energy = 0.0
                for (index in shortBuffer.indices) {
                    val sample = shortBuffer[index] / 32768f
                    floatBuffer[index] = sample
                    energy += sample * sample
                }
                val rms = sqrt(energy / shortBuffer.size).toFloat()
                if (rms < MINIMUM_SIGNAL_LEVEL) {
                    recentFrequencies.clear()
                    onReading(null)
                    continue
                }

                val frequency = detector.detect(floatBuffer)
                if (frequency == null) {
                    onReading(null)
                    continue
                }

                recentFrequencies.addLast(frequency)
                while (recentFrequencies.size > SMOOTHING_WINDOW) recentFrequencies.removeFirst()
                val smoothedFrequency = recentFrequencies.sorted()[recentFrequencies.size / 2]
                onReading(TunerReading(smoothedFrequency, rms))
            }
        } catch (error: Exception) {
            if (isRunning.get()) {
                onError(error.message ?: "校音器无法使用麦克风")
            }
        } finally {
            isRunning.set(false)
            runCatching { audioRecord?.stop() }
            runCatching { audioRecord?.release() }
            audioRecord = null
            onReading(null)
        }
    }

    private companion object {
        const val SAMPLE_RATE = 44_100
        const val DETECTION_BUFFER_SIZE = 4_096
        const val MINIMUM_SIGNAL_LEVEL = 0.008f
        const val SMOOTHING_WINDOW = 3
    }
}

