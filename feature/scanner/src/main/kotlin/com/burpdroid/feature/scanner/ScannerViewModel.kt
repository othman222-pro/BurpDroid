package com.burpdroid.feature.scanner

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
class ScannerViewModel @Inject constructor(
    private val engine: ScannerEngine,
    private val reportGenerator: ReportGenerator
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private val _exportResult = MutableStateFlow<String?>(null)
    val exportResult: StateFlow<String?> = _exportResult.asStateFlow()

    fun setUrl(v: String) = _uiState.update { it.copy(url = v) }
    fun setParameters(v: String) = _uiState.update { it.copy(parametersText = v) }
    fun setPassive(v: Boolean) = _uiState.update { it.copy(passiveEnabled = v) }
    fun setActive(v: Boolean) = _uiState.update { it.copy(activeEnabled = v) }

    fun dismissExport() { _exportResult.value = null }

    fun start() {
        val s = _uiState.value
        if (s.url.isBlank()) {
            _uiState.update { it.copy(error = "URL is required") }
            return
        }

        val parsed = parseUrl(s.url) ?: run {
            _uiState.update { it.copy(error = "Invalid URL") }
            return
        }

        val params = s.parametersText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (s.activeEnabled && params.isEmpty()) {
            _uiState.update { it.copy(error = "Active scan requires at least one parameter") }
            return
        }

        _uiState.update {
            it.copy(
                running = true,
                findings = emptyList(),
                error = null,
                currentStep = "Starting..."
            )
        }

        viewModelScope.launch {
            try {
                if (s.passiveEnabled) {
                    _uiState.update { it.copy(currentStep = "Passive scan...") }
                    val passive = engine.runPassive(parsed)
                    _uiState.update { it.copy(findings = it.findings + passive) }
                }

                if (s.activeEnabled) {
                    _uiState.update { it.copy(currentStep = "Active scan (${params.size} params)...") }
                    val active = engine.runActive(parsed, params)
                    _uiState.update { it.copy(findings = it.findings + active) }
                }

                _uiState.update {
                    it.copy(running = false, currentStep = "Done · ${it.findings.size} findings")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(running = false, error = e.message ?: "Scan failed")
                }
            }
        }
    }

    fun exportJson() = exportFormat("json")
    fun exportHtml() = exportFormat("html")
    fun exportText() = exportFormat("txt")

    private fun exportFormat(format: String) {
        val findings = _uiState.value.findings
        if (findings.isEmpty()) {
            _exportResult.value = "No findings to export"
            return
        }
        viewModelScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    reportGenerator.saveToFile(findings, format)
                }
                _exportResult.value = "Saved: ${file.absolutePath}"
            } catch (e: Exception) {
                _exportResult.value = "Export failed: ${e.message}"
            }
        }
    }

    private fun parseUrl(url: String): ScanRequest? {
        try {
            val isHttps = url.startsWith("https://", ignoreCase = true)
            val without = url.removePrefix("https://").removePrefix("http://")
            val slash = without.indexOf('/')
            val hostPort = if (slash > 0) without.substring(0, slash) else without
            val path = if (slash > 0) without.substring(slash) else "/"

            val hostParts = hostPort.split(":")
            val host = hostParts[0]
            val port = hostParts.getOrNull(1)?.toIntOrNull() ?: if (isHttps) 443 else 80

            val finalPath = path.substringBefore('?')
            return ScanRequest(
                url = url,
                host = host,
                port = port,
                isHttps = isHttps,
                path = finalPath
            )
        } catch (_: Exception) {
            return null
        }
    }
}
