package com.practicemate.app.feature.tuner

import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToInt

data class NoteReading(
    val midiNote: Int,
    val name: String,
    val octave: Int,
    val cents: Float,
    val targetFrequency: Float,
) {
    val displayName: String = "$name$octave"
}

object PitchMath {
    private val noteNames = arrayOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun noteFromFrequency(
        frequency: Float,
        referenceA4: Float = 440f,
        temperament: Temperament = Temperament.EQUAL,
        tonic: PitchClass = PitchClass.C,
    ): NoteReading? {
        if (!frequency.isFinite() || frequency <= 0f || !referenceA4.isFinite() || referenceA4 <= 0f) {
            return null
        }

        val equalTemperamentEstimate = (
            69.0 + 12.0 * log2(frequency / referenceA4)
            ).roundToInt()

        return (equalTemperamentEstimate - SEARCH_RADIUS..equalTemperamentEstimate + SEARCH_RADIUS)
            .map { midiNote ->
                val targetFrequency = frequencyForMidi(midiNote, referenceA4, temperament, tonic)
                val cents = (1_200.0 * log2(frequency / targetFrequency)).toFloat()
                noteForMidi(midiNote, targetFrequency, cents)
            }
            .minByOrNull { abs(it.cents) }
    }

    fun noteForMidi(
        midiNote: Int,
        referenceA4: Float = 440f,
        temperament: Temperament = Temperament.EQUAL,
        tonic: PitchClass = PitchClass.C,
    ): NoteReading {
        val targetFrequency = frequencyForMidi(midiNote, referenceA4, temperament, tonic)
        return noteForMidi(midiNote, targetFrequency, cents = 0f)
    }

    fun frequencyForMidi(
        midiNote: Int,
        referenceA4: Float = 440f,
        temperament: Temperament = Temperament.EQUAL,
        tonic: PitchClass = PitchClass.C,
    ): Float {
        require(referenceA4.isFinite() && referenceA4 > 0f) { "A4 基准频率必须大于 0" }

        val targetRatio = rawRatioForMidi(midiNote, temperament, tonic)
        val referenceRatio = rawRatioForMidi(A4_MIDI_NOTE, temperament, tonic)
        return (referenceA4 * targetRatio / referenceRatio).toFloat()
    }

    private fun noteForMidi(midiNote: Int, targetFrequency: Float, cents: Float): NoteReading {
        val noteIndex = Math.floorMod(midiNote, NOTES_PER_OCTAVE)
        return NoteReading(
            midiNote = midiNote,
            name = noteNames[noteIndex],
            octave = Math.floorDiv(midiNote, NOTES_PER_OCTAVE) - 1,
            cents = cents,
            targetFrequency = targetFrequency,
        )
    }

    private fun rawRatioForMidi(
        midiNote: Int,
        temperament: Temperament,
        tonic: PitchClass,
    ): Double {
        val relativeSemitones = midiNote - tonic.semitone
        val octave = Math.floorDiv(relativeSemitones, NOTES_PER_OCTAVE)
        val scaleDegree = Math.floorMod(relativeSemitones, NOTES_PER_OCTAVE)
        return temperament.ratios[scaleDegree] * 2.0.pow(octave)
    }

    private const val A4_MIDI_NOTE = 69
    private const val NOTES_PER_OCTAVE = 12
    private const val SEARCH_RADIUS = 2
}
