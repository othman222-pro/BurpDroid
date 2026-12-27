package com.burpdroid.feature.sequencer

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SequencerViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SequencerUiState())
    val uiState: StateFlow<SequencerUiState> = _uiState.asStateFlow()

    fun setSamples(v: String) = _uiState.update { it.copy(samplesText = v) }

    fun analyze() {
        val lines = _uiState.value.samplesText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) {
            _uiState.update { it.copy(error = "No samples provided") }
            return
        }
        try {
            val result = EntropyAnalyzer.analyze(lines)
            _uiState.update { it.copy(analysis = result, error = null) }
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message ?: "Analysis failed") }
        }
    }
}
