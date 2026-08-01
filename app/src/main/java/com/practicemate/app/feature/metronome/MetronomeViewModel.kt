package com.practicemate.app.feature.metronome

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MetronomeViewModel(application: Application) : AndroidViewModel(application) {
    private val _bpm = MutableStateFlow(MetronomeEngine.DEFAULT_BPM)
    val bpm = _bpm.asStateFlow()

    private val _beatsPerMeasure = MutableStateFlow(MetronomeEngine.DEFAULT_BEATS_PER_MEASURE)
    val beatsPerMeasure = _beatsPerMeasure.asStateFlow()

    private val _beatUnit = MutableStateFlow(BeatUnit.QUARTER)
    val beatUnit = _beatUnit.asStateFlow()

    private val _rhythmPattern = MutableStateFlow(RhythmPattern.BASIC)
    val rhythmPattern = _rhythmPattern.asStateFlow()

    private val _soundSet = MutableStateFlow(MetronomeSoundSet.ELECTRONIC)
    val soundSet = _soundSet.asStateFlow()

    private val _currentBeat = MutableStateFlow(-1)
    val currentBeat = _currentBeat.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val tapTimes = ArrayDeque<Long>()
    private val engine = MetronomeEngine(
        resources = application.resources,
        onBeat = { _currentBeat.value = it },
        onError = {
            _errorMessage.value = it
            _isPlaying.value = false
        },
    )

    fun setBpm(value: Int) {
        _bpm.value = value.coerceIn(MetronomeEngine.MIN_BPM, MetronomeEngine.MAX_BPM)
        applySettings()
    }

    fun adjustBpm(delta: Int) = setBpm(_bpm.value + delta)

    fun setBeatsPerMeasure(value: Int) {
        _beatsPerMeasure.value = value.coerceIn(
            MetronomeEngine.MIN_BEATS_PER_MEASURE,
            MetronomeEngine.MAX_BEATS_PER_MEASURE,
        )
        applySettings()
    }

    fun setBeatUnit(value: BeatUnit) {
        _beatUnit.value = value
        applySettings()
    }

    fun setRhythmPattern(value: RhythmPattern) {
        _rhythmPattern.value = value
        applySettings()
    }

    fun setSoundSet(value: MetronomeSoundSet) {
        _soundSet.value = value
        applySettings()
    }

    fun togglePlayback() {
        _errorMessage.value = null
        if (_isPlaying.value) {
            stopPlayback()
        } else {
            applySettings()
            _isPlaying.value = engine.start()
        }
    }

    fun stopPlayback() {
        engine.stop()
        _isPlaying.value = false
    }

    fun tapTempo() {
        val now = SystemClock.elapsedRealtime()
        if (tapTimes.isNotEmpty() && now - tapTimes.last() > TAP_RESET_MILLIS) {
            tapTimes.clear()
        }
        tapTimes.addLast(now)
        while (tapTimes.size > MAX_TAPS) tapTimes.removeFirst()

        if (tapTimes.size >= 2) {
            val intervals = tapTimes.zipWithNext { earlier, later -> later - earlier }
            val averageInterval = intervals.average()
            if (averageInterval > 0) setBpm((60_000.0 / averageInterval).toInt())
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    override fun onCleared() {
        stopPlayback()
        super.onCleared()
    }

    private fun applySettings() {
        engine.updateSettings(
            MetronomeSettings(
                bpm = _bpm.value,
                beatsPerMeasure = _beatsPerMeasure.value,
                beatUnit = _beatUnit.value,
                rhythmPattern = _rhythmPattern.value,
                soundSet = _soundSet.value,
            ),
        )
    }

    private companion object {
        const val TAP_RESET_MILLIS = 2_500L
        const val MAX_TAPS = 6
    }
}
