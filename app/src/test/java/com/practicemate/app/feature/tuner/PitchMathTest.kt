package com.practicemate.app.feature.tuner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin

class PitchMathTest {
    @Test
    fun `440 hertz maps to A4`() {
        val note = requireNotNull(PitchMath.noteFromFrequency(440f))

        assertEquals("A", note.name)
        assertEquals(4, note.octave)
        assertEquals(0f, note.cents, 0.01f)
    }

    @Test
    fun `middle C maps to C4`() {
        val note = requireNotNull(PitchMath.noteFromFrequency(261.626f))

        assertEquals("C", note.name)
        assertEquals(4, note.octave)
        assertEquals(0f, note.cents, 0.1f)
    }

    @Test
    fun `A4 stays at reference pitch for every temperament and tonic`() {
        Temperament.entries.forEach { temperament ->
            PitchClass.entries.forEach { tonic ->
                val frequency = PitchMath.frequencyForMidi(
                    midiNote = 69,
                    referenceA4 = 442f,
                    temperament = temperament,
                    tonic = tonic,
                )

                assertEquals(442f, frequency, 0.0001f)
            }
        }
    }

    @Test
    fun `C just intonation has a five to four major third`() {
        val c4 = PitchMath.frequencyForMidi(60, temperament = Temperament.JUST, tonic = PitchClass.C)
        val e4 = PitchMath.frequencyForMidi(64, temperament = Temperament.JUST, tonic = PitchClass.C)

        assertEquals(5.0 / 4.0, (e4 / c4).toDouble(), 0.00001)
    }

    @Test
    fun `C Pythagorean tuning has a three to two fifth`() {
        val c4 = PitchMath.frequencyForMidi(
            60,
            temperament = Temperament.PYTHAGOREAN,
            tonic = PitchClass.C,
        )
        val g4 = PitchMath.frequencyForMidi(
            67,
            temperament = Temperament.PYTHAGOREAN,
            tonic = PitchClass.C,
        )

        assertEquals(3.0 / 2.0, (g4 / c4).toDouble(), 0.00001)
    }

    @Test
    fun `equal temperament semitone uses twelfth root of two`() {
        val c4 = PitchMath.frequencyForMidi(60)
        val cSharp4 = PitchMath.frequencyForMidi(61)

        assertEquals(2.0.pow(1.0 / 12.0), (cSharp4 / c4).toDouble(), 0.00001)
    }

    @Test
    fun `just intonation target is recognized without cents error`() {
        val target = PitchMath.frequencyForMidi(
            midiNote = 64,
            temperament = Temperament.JUST,
            tonic = PitchClass.C,
        )
        val note = requireNotNull(
            PitchMath.noteFromFrequency(
                frequency = target,
                temperament = Temperament.JUST,
                tonic = PitchClass.C,
            ),
        )

        assertEquals(64, note.midiNote)
        assertEquals(0f, note.cents, 0.001f)
    }

    @Test
    fun `reference tone piano range has correct endpoints`() {
        assertEquals("A0", PitchMath.noteForMidi(TunerViewModel.MIN_REFERENCE_MIDI).displayName)
        assertEquals("C8", PitchMath.noteForMidi(TunerViewModel.MAX_REFERENCE_MIDI).displayName)
    }

    @Test
    fun `frequency above target reports positive cents`() {
        val note = requireNotNull(PitchMath.noteFromFrequency(445f))

        assertEquals("A", note.name)
        assertTrue(note.cents > 0f)
    }

    @Test
    fun `invalid frequency has no reading`() {
        assertNull(PitchMath.noteFromFrequency(0f))
    }

    @Test
    fun `yin detects concert A`() {
        val sampleRate = 44_100
        val bufferSize = 4_096
        val detector = YinPitchDetector(sampleRate, bufferSize)
        val samples = sineWave(frequency = 440f, sampleRate = sampleRate, size = bufferSize)

        val detected = requireNotNull(detector.detect(samples))

        assertEquals(440f, detected, 1f)
    }

    @Test
    fun `yin detects low guitar E`() {
        val sampleRate = 44_100
        val bufferSize = 4_096
        val detector = YinPitchDetector(sampleRate, bufferSize)
        val samples = sineWave(frequency = 82.41f, sampleRate = sampleRate, size = bufferSize)

        val detected = requireNotNull(detector.detect(samples))

        assertEquals(82.41f, detected, 0.5f)
    }

    private fun sineWave(frequency: Float, sampleRate: Int, size: Int): FloatArray {
        return FloatArray(size) { index ->
            (0.7 * sin(2.0 * PI * frequency * index / sampleRate)).toFloat()
        }
    }
}
