package com.burpdroid.feature.sequencer

import kotlin.math.ln
import kotlin.math.pow

object EntropyAnalyzer {

    data class AnalysisResult(
        val sampleCount: Int,
        val uniqueCount: Int,
        val minLength: Int,
        val maxLength: Int,
        val charSetSize: Int,
        val bitsPerChar: Double,
        val totalEntropyBits: Double
    )

    fun analyze(samples: List<String>): AnalysisResult {
        if (samples.isEmpty()) {
            return AnalysisResult(0, 0, 0, 0, 0, 0.0, 0.0)
        }
        val unique = samples.distinct().size
        val minLen = samples.minOf { it.length }
        val maxLen = samples.maxOf { it.length }
        val charset = samples.flatMap { it.toList() }.distinct().size

        val length = samples.first().length
        val bitsPerChar = if (charset > 1) log2(charset.toDouble()) else 0.0
        val totalBits = bitsPerChar * length

        return AnalysisResult(
            sampleCount = samples.size,
            uniqueCount = unique,
            minLength = minLen,
            maxLength = maxLen,
            charSetSize = charset,
            bitsPerChar = bitsPerChar,
            totalEntropyBits = totalBits
        )
    }

    private fun log2(x: Double): Double = ln(x) / ln(2.0)
}
