package com.practicemate.app.feature.tuner

import kotlin.math.max
import kotlin.math.min

class YinPitchDetector(
    private val sampleRate: Int,
    private val bufferSize: Int,
    private val threshold: Float = 0.15f,
) {
    private val difference = FloatArray(bufferSize / 2)

    fun detect(samples: FloatArray): Float? {
        if (samples.size < bufferSize) return null

        val minimumTau = max(2, sampleRate / MAX_FREQUENCY)
        val maximumTau = min(difference.lastIndex, sampleRate / MIN_FREQUENCY)
        difference.fill(0f)

        for (tau in 1..maximumTau) {
            var sum = 0f
            val comparisonLength = bufferSize - tau
            for (index in 0 until comparisonLength) {
                val delta = samples[index] - samples[index + tau]
                sum += delta * delta
            }
            difference[tau] = sum
        }

        var runningSum = 0f
        difference[0] = 1f
        for (tau in 1..maximumTau) {
            runningSum += difference[tau]
            difference[tau] = if (runningSum == 0f) {
                1f
            } else {
                difference[tau] * tau / runningSum
            }
        }

        var tauEstimate = -1
        var tau = minimumTau
        while (tau <= maximumTau) {
            if (difference[tau] < threshold) {
                while (tau + 1 <= maximumTau && difference[tau + 1] < difference[tau]) {
                    tau++
                }
                tauEstimate = tau
                break
            }
            tau++
        }

        if (tauEstimate == -1) return null
        val refinedTau = parabolicInterpolation(tauEstimate, maximumTau)
        if (refinedTau <= 0f) return null

        return (sampleRate / refinedTau).takeIf { it in MIN_FREQUENCY.toFloat()..MAX_FREQUENCY.toFloat() }
    }

    private fun parabolicInterpolation(tau: Int, maximumTau: Int): Float {
        if (tau <= 1 || tau >= maximumTau) return tau.toFloat()

        val left = difference[tau - 1]
        val center = difference[tau]
        val right = difference[tau + 1]
        val denominator = 2f * (2f * center - right - left)
        if (denominator == 0f) return tau.toFloat()
        return tau + (right - left) / denominator
    }

    private companion object {
        const val MIN_FREQUENCY = 45
        const val MAX_FREQUENCY = 1_500
    }
}

