package com.burpdroid.feature.intruder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class IntruderViewModel @Inject constructor(
    private val engine: IntruderEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(IntruderUiState())
    val uiState: StateFlow<IntruderUiState> = _uiState.asStateFlow()

    fun setTemplate(v: String) = _uiState.update { it.copy(template = v) }
    fun setHost(v: String) = _uiState.update { it.copy(host = v) }
    fun setPort(v: String) = _uiState.update { it.copy(port = v) }
    fun setHttps(v: Boolean) = _uiState.update { it.copy(isHttps = v) }
    fun setAttackType(v: AttackType) = _uiState.update { it.copy(attackType = v) }
    fun setPayloads(v: String) = _uiState.update { it.copy(payloadsText = v) }

    fun start() {
        val s = _uiState.value
        val payloads = s.payloadsText.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        if (s.host.isBlank()) {
            _uiState.update { it.copy(error = "Host is required") }
            return
        }
        if (payloads.isEmpty()) {
            _uiState.update { it.copy(error = "At least one payload required") }
            return
        }
        val positions = engine.countPositions(s.template)
        if (positions == 0) {
            _uiState.update { it.copy(error = "Template must contain § markers") }
            return
        }
        val port = s.port.toIntOrNull() ?: 80
        val substitutions = engine.generateRequestTexts(s.template, s.attackType, payloads)
        if (substitutions.isEmpty()) {
            _uiState.update { it.copy(error = "No attacks generated") }
            return
        }

        _uiState.update {
            it.copy(
                running = true,
                error = null,
                results = emptyList(),
                progress = 0,
                total = substitutions.size
            )
        }

        viewModelScope.launch {
            for (sub in substitutions) {
                val result = withContext(Dispatchers.IO) {
                    engine.sendRequest(sub.requestText, s.host, port, s.isHttps)
                }
                val intruderResult = IntruderResult(
                    index = sub.index,
                    payloadsUsed = sub.payloadsUsed,
                    statusCode = result.statusCode,
                    responseLength = result.responseLength,
                    responseTimeMs = result.responseTimeMs,
                    error = result.error
                )
                _uiState.update {
                    it.copy(
                        results = it.results + intruderResult,
                        progress = it.progress + 1
                    )
                }
            }
            _uiState.update { it.copy(running = false) }
        }
    }

    fun clearResults() = _uiState.update { it.copy(results = emptyList(), progress = 0, total = 0) }
}
