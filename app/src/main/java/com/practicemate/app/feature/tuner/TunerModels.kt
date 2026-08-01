package com.practicemate.app.feature.tuner

import kotlin.math.pow

enum class TunerMode(val label: String) {
    LISTEN("听音校音"),
    REFERENCE_TONE("主动对音"),
}

enum class Temperament(
    val label: String,
    internal val ratios: DoubleArray,
) {
    EQUAL(
        "十二平均律",
        DoubleArray(12) { semitone -> 2.0.pow(semitone / 12.0) },
    ),
    JUST(
        "纯律（五限）",
        doubleArrayOf(
            1.0,
            16.0 / 15.0,
            9.0 / 8.0,
            6.0 / 5.0,
            5.0 / 4.0,
            4.0 / 3.0,
            45.0 / 32.0,
            3.0 / 2.0,
            8.0 / 5.0,
            5.0 / 3.0,
            9.0 / 5.0,
            15.0 / 8.0,
        ),
    ),
    PYTHAGOREAN(
        "五度相生律",
        doubleArrayOf(
            1.0,
            256.0 / 243.0,
            9.0 / 8.0,
            32.0 / 27.0,
            81.0 / 64.0,
            4.0 / 3.0,
            729.0 / 512.0,
            3.0 / 2.0,
            128.0 / 81.0,
            27.0 / 16.0,
            16.0 / 9.0,
            243.0 / 128.0,
        ),
    ),
}

enum class PitchClass(
    val semitone: Int,
    val label: String,
) {
    C(0, "C"),
    C_SHARP(1, "C♯/D♭"),
    D(2, "D"),
    E_FLAT(3, "E♭"),
    E(4, "E"),
    F(5, "F"),
    F_SHARP(6, "F♯/G♭"),
    G(7, "G"),
    A_FLAT(8, "A♭"),
    A(9, "A"),
    B_FLAT(10, "B♭"),
    B(11, "B"),
}
