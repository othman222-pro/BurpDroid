package com.burpdroid.feature.sequencer

data class SequencerUiState(
    val samplesText: String = "",
    val analysis: EntropyAnalyzer.AnalysisResult? = null,
    val error: String? = null
)
