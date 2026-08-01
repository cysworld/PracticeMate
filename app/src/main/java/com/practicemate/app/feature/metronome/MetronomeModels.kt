package com.practicemate.app.feature.metronome

enum class MetronomeSoundSet(val label: String) {
    ELECTRONIC("电子"),
    MECHANICAL("机械"),
}

enum class BeatUnit(
    val denominator: Int,
    val label: String,
) {
    HALF(2, "1/2"),
    QUARTER(4, "1/4"),
    EIGHTH(8, "1/8"),
    SIXTEENTH(16, "1/16"),
}

enum class RhythmPattern(
    val label: String,
    val eventFractions: List<Double>,
    val keepMeasureAccent: Boolean = false,
) {
    BASIC("基本拍", listOf(0.0)),
    DUPLET("二连音", listOf(0.0, 0.5)),
    TRIPLET("三连音", listOf(0.0, 1.0 / 3.0, 2.0 / 3.0)),
    QUADRUPLET("四连音", listOf(0.0, 0.25, 0.5, 0.75)),
    QUINTUPLET("五连音", List(5) { it / 5.0 }),
    SEXTUPLET("六连音", List(6) { it / 6.0 }),
    DOTTED("附点（长短）", listOf(0.0, 0.75)),
    REVERSE_DOTTED("反附点（短长）", listOf(0.0, 0.25)),
    OFFBEAT_SYNCOPATION("反拍切分", listOf(0.5), keepMeasureAccent = true),
}

data class MetronomeSettings(
    val bpm: Int = MetronomeEngine.DEFAULT_BPM,
    val beatsPerMeasure: Int = MetronomeEngine.DEFAULT_BEATS_PER_MEASURE,
    val beatUnit: BeatUnit = BeatUnit.QUARTER,
    val rhythmPattern: RhythmPattern = RhythmPattern.BASIC,
    val soundSet: MetronomeSoundSet = MetronomeSoundSet.ELECTRONIC,
) {
    fun normalized(): MetronomeSettings = copy(
        bpm = bpm.coerceIn(MetronomeEngine.MIN_BPM, MetronomeEngine.MAX_BPM),
        beatsPerMeasure = beatsPerMeasure.coerceIn(
            MetronomeEngine.MIN_BEATS_PER_MEASURE,
            MetronomeEngine.MAX_BEATS_PER_MEASURE,
        ),
    )
}
