package com.practicemate.app.feature.metronome

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MetronomeModelsTest {
    @Test
    fun `tuplet patterns contain the expected number of events`() {
        assertEquals(2, RhythmPattern.DUPLET.eventFractions.size)
        assertEquals(3, RhythmPattern.TRIPLET.eventFractions.size)
        assertEquals(4, RhythmPattern.QUADRUPLET.eventFractions.size)
        assertEquals(5, RhythmPattern.QUINTUPLET.eventFractions.size)
        assertEquals(6, RhythmPattern.SEXTUPLET.eventFractions.size)
    }

    @Test
    fun `dotted patterns use long short and short long positions`() {
        assertEquals(listOf(0.0, 0.75), RhythmPattern.DOTTED.eventFractions)
        assertEquals(listOf(0.0, 0.25), RhythmPattern.REVERSE_DOTTED.eventFractions)
    }

    @Test
    fun `offbeat syncopation sounds at the midpoint and keeps measure accent`() {
        assertEquals(listOf(0.5), RhythmPattern.OFFBEAT_SYNCOPATION.eventFractions)
        assertTrue(RhythmPattern.OFFBEAT_SYNCOPATION.keepMeasureAccent)
        assertFalse(RhythmPattern.BASIC.keepMeasureAccent)
    }

    @Test
    fun `settings keep custom measure size within one to sixteen beats`() {
        val belowMinimum = MetronomeSettings(beatsPerMeasure = -3).normalized()
        val aboveMaximum = MetronomeSettings(beatsPerMeasure = 24).normalized()

        assertEquals(1, belowMinimum.beatsPerMeasure)
        assertEquals(16, aboveMaximum.beatsPerMeasure)
    }

    @Test
    fun `beat units expose standard time signature denominators`() {
        assertEquals(listOf(2, 4, 8, 16), BeatUnit.entries.map { it.denominator })
    }
}
