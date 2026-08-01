package com.practicemate.app.feature.tuner

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TunerViewModel : ViewModel() {
    private val _mode = MutableStateFlow(TunerMode.LISTEN)
    val mode = _mode.asStateFlow()

    private val _reading = MutableStateFlow<TunerReading?>(null)
    val reading = _reading.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening = _isListening.asStateFlow()

    private val _isReferenceTonePlaying = MutableStateFlow(false)
    val isReferenceTonePlaying = _isReferenceTonePlaying.asStateFlow()

    private val _referenceToneMidi = MutableStateFlow(DEFAULT_REFERENCE_MIDI)
    val referenceToneMidi = _referenceToneMidi.asStateFlow()

    private val _referencePitch = MutableStateFlow(440)
    val referencePitch = _referencePitch.asStateFlow()

    private val _temperament = MutableStateFlow(Temperament.EQUAL)
    val temperament = _temperament.asStateFlow()

    private val _tonic = MutableStateFlow(PitchClass.C)
    val tonic = _tonic.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    private val tunerEngine = TunerEngine(
        onReading = { _reading.value = it },
        onError = {
            _errorMessage.value = it
            _isListening.value = false
        },
    )
    private val referenceToneEngine = ReferenceToneEngine(
        onError = {
            _errorMessage.value = it
            _isReferenceTonePlaying.value = false
        },
    )

    fun setMode(value: TunerMode) {
        if (_mode.value == value) return
        stopAll()
        _mode.value = value
    }

    fun startListening() {
        if (_mode.value != TunerMode.LISTEN) return
        _errorMessage.value = null
        stopReferenceTone()
        _isListening.value = tunerEngine.start()
    }

    fun stopListening() {
        tunerEngine.stop()
        _isListening.value = false
    }

    fun toggleReferenceTone() {
        if (_mode.value != TunerMode.REFERENCE_TONE) return
        _errorMessage.value = null
        if (_isReferenceTonePlaying.value) {
            stopReferenceTone()
        } else {
            stopListening()
            _isReferenceTonePlaying.value = referenceToneEngine.start(referenceToneFrequency())
        }
    }

    fun stopReferenceTone() {
        referenceToneEngine.stop()
        _isReferenceTonePlaying.value = false
    }

    fun adjustReferenceTone(semitones: Int) {
        _referenceToneMidi.value = (_referenceToneMidi.value + semitones)
            .coerceIn(MIN_REFERENCE_MIDI, MAX_REFERENCE_MIDI)
        updateReferenceToneFrequency()
    }

    fun setReferencePitch(value: Int) {
        _referencePitch.value = value.coerceIn(430, 450)
        updateReferenceToneFrequency()
    }

    fun setTemperament(value: Temperament) {
        _temperament.value = value
        updateReferenceToneFrequency()
    }

    fun setTonic(value: PitchClass) {
        _tonic.value = value
        updateReferenceToneFrequency()
    }

    fun stopAll() {
        stopListening()
        stopReferenceTone()
    }

    fun clearError() {
        _errorMessage.value = null
    }

    override fun onCleared() {
        stopAll()
        super.onCleared()
    }

    private fun updateReferenceToneFrequency() {
        if (_isReferenceTonePlaying.value) {
            referenceToneEngine.updateFrequency(referenceToneFrequency())
        }
    }

    private fun referenceToneFrequency(): Float {
        return PitchMath.frequencyForMidi(
            midiNote = _referenceToneMidi.value,
            referenceA4 = _referencePitch.value.toFloat(),
            temperament = _temperament.value,
            tonic = _tonic.value,
        )
    }

    companion object {
        const val MIN_REFERENCE_MIDI = 21
        const val MAX_REFERENCE_MIDI = 108
        const val DEFAULT_REFERENCE_MIDI = 69
    }
}
