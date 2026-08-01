package com.practicemate.app.feature.metronome

import android.content.res.Resources
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import com.practicemate.app.R
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

class MetronomeEngine(
    resources: Resources,
    private val onBeat: (Int) -> Unit,
    private val onError: (String) -> Unit,
) {
    private data class ActiveVoice(
        val samples: ShortArray,
        var frame: Int = 0,
    )

    private val isRunning = AtomicBoolean(false)
    private val settings = AtomicReference(MetronomeSettings())
    private val electronicAccent = createElectronicClick(accented = true)
    private val electronicBeat = createElectronicClick(accented = false)
    private val mechanicalAccent = resources.readLittleEndianPcm16(R.raw.metronome_mechanical_accent)
    private val mechanicalBeat = resources.readLittleEndianPcm16(R.raw.metronome_mechanical_beat)
    private var playbackThread: Thread? = null

    fun updateSettings(value: MetronomeSettings) {
        settings.set(value.normalized())
    }

    fun start(): Boolean {
        if (!isRunning.compareAndSet(false, true)) return true

        playbackThread = thread(name = "PracticeMate-Metronome") {
            playAudio()
        }
        return true
    }

    fun stop() {
        if (!isRunning.compareAndSet(true, false)) return
        playbackThread?.interrupt()
        playbackThread?.join(600)
        playbackThread = null
        onBeat(-1)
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
        val activeVoices = mutableListOf<ActiveVoice>()
        var audioTrack: AudioTrack? = null

        try {
            audioTrack = buildAudioTrack(bufferFrames)
            if (audioTrack.state != AudioTrack.STATE_INITIALIZED) {
                error("音频输出初始化失败")
            }

            var beatFrame = 0
            var beatIndex = 0
            var beatSettings = settings.get().normalized()
            var framesPerBeat = framesPerBeat(beatSettings.bpm)
            var eventOffsets = eventOffsets(beatSettings.rhythmPattern, framesPerBeat)
            var eventCursor = 0
            audioTrack.play()

            while (isRunning.get() && !Thread.currentThread().isInterrupted) {
                for (outputIndex in outputBuffer.indices) {
                    if (beatFrame == 0) {
                        beatSettings = settings.get().normalized()
                        if (beatIndex >= beatSettings.beatsPerMeasure) beatIndex = 0
                        framesPerBeat = framesPerBeat(beatSettings.bpm)
                        eventOffsets = eventOffsets(beatSettings.rhythmPattern, framesPerBeat)
                        eventCursor = 0
                        onBeat(beatIndex)

                        if (beatSettings.rhythmPattern.keepMeasureAccent && beatIndex == 0) {
                            activeVoices += ActiveVoice(samplesFor(beatSettings.soundSet, accented = true))
                        }
                    }

                    while (eventCursor < eventOffsets.size && eventOffsets[eventCursor] == beatFrame) {
                        val accented = beatIndex == 0 && beatFrame == 0
                        activeVoices += ActiveVoice(samplesFor(beatSettings.soundSet, accented))
                        eventCursor++
                    }

                    var mixedSample = 0
                    for (voiceIndex in activeVoices.lastIndex downTo 0) {
                        val voice = activeVoices[voiceIndex]
                        mixedSample += voice.samples[voice.frame].toInt()
                        voice.frame++
                        if (voice.frame >= voice.samples.size) activeVoices.removeAt(voiceIndex)
                    }
                    outputBuffer[outputIndex] = mixedSample
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()

                    beatFrame++
                    if (beatFrame >= framesPerBeat) {
                        beatFrame = 0
                        beatIndex = (beatIndex + 1) % beatSettings.beatsPerMeasure
                    }
                }

                writeFully(audioTrack, outputBuffer)
            }
        } catch (error: Exception) {
            if (isRunning.get()) onError(error.message ?: "无法播放节拍音")
        } finally {
            isRunning.set(false)
            runCatching { audioTrack?.pause() }
            runCatching { audioTrack?.flush() }
            runCatching { audioTrack?.release() }
            onBeat(-1)
        }
    }

    private fun buildAudioTrack(bufferFrames: Int): AudioTrack {
        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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

    private fun writeFully(audioTrack: AudioTrack, buffer: ShortArray) {
        var writtenFrames = 0
        while (writtenFrames < buffer.size && isRunning.get()) {
            val result = audioTrack.write(
                buffer,
                writtenFrames,
                buffer.size - writtenFrames,
                AudioTrack.WRITE_BLOCKING,
            )
            if (result < 0) error("音频输出中断：$result")
            writtenFrames += result
        }
    }

    private fun samplesFor(soundSet: MetronomeSoundSet, accented: Boolean): ShortArray {
        return when (soundSet) {
            MetronomeSoundSet.ELECTRONIC -> if (accented) electronicAccent else electronicBeat
            MetronomeSoundSet.MECHANICAL -> if (accented) mechanicalAccent else mechanicalBeat
        }
    }

    private fun framesPerBeat(bpm: Int): Int {
        return (SAMPLE_RATE * 60.0 / bpm).roundToInt().coerceAtLeast(1)
    }

    private fun eventOffsets(pattern: RhythmPattern, framesPerBeat: Int): List<Int> {
        return pattern.eventFractions
            .map { (it * framesPerBeat).roundToInt().coerceIn(0, framesPerBeat - 1) }
            .distinct()
            .sorted()
    }

    private fun createElectronicClick(accented: Boolean): ShortArray {
        val frequency = if (accented) ACCENT_FREQUENCY else BEAT_FREQUENCY
        val level = if (accented) 0.82 else 0.58
        return ShortArray(CLICK_LENGTH_FRAMES) { frame ->
            val envelope = exp(-frame / CLICK_DECAY_FRAMES)
            val wave = sin(2.0 * PI * frequency * frame / SAMPLE_RATE)
            (wave * envelope * level * Short.MAX_VALUE).roundToInt().toShort()
        }
    }

    companion object {
        const val MIN_BPM = 30
        const val MAX_BPM = 240
        const val DEFAULT_BPM = 80
        const val MIN_BEATS_PER_MEASURE = 1
        const val MAX_BEATS_PER_MEASURE = 16
        const val DEFAULT_BEATS_PER_MEASURE = 4

        private const val SAMPLE_RATE = 48_000
        private const val CLICK_LENGTH_FRAMES = 1_680
        private const val CLICK_DECAY_FRAMES = 360.0
        private const val ACCENT_FREQUENCY = 1_520.0
        private const val BEAT_FREQUENCY = 980.0
    }
}
