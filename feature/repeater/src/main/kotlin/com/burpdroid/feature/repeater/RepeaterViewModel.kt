package com.burpdroid.feature.repeater

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burpdroid.core.common.AppResult
import com.burpdroid.core.network.connection.UpstreamConnection
import com.burpdroid.core.network.http.HttpHeaders
import com.burpdroid.core.network.http.HttpMethod
import com.burpdroid.core.network.http.HttpParser
import com.burpdroid.core.network.http.HttpRequest
import com.burpdroid.core.network.http.HttpSerializer
import com.burpdroid.core.network.proxy.SslUpstreamConnection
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
class RepeaterViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(RepeaterUiState())
    val uiState: StateFlow<RepeaterUiState> = _uiState.asStateFlow()

    fun onMethodChange(v: String) = _uiState.update { it.copy(method = v.uppercase()) }
    fun onHostChange(v: String) = _uiState.update { it.copy(host = v) }
    fun onPathChange(v: String) = _uiState.update { it.copy(path = v) }
    fun onHeadersChange(v: String) = _uiState.update { it.copy(headers = v) }
    fun onBodyChange(v: String) = _uiState.update { it.copy(body = v) }

    fun send() {
        val state = _uiState.value
        if (state.host.isBlank()) {
            _uiState.update { it.copy(error = "Host is required") }
            return
        }
        _uiState.update { it.copy(isSending = true, error = null, response = "") }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { executeRequest(state) }
            result.fold(
                onSuccess = { (respText, durationMs) ->
                    _uiState.update {
                        it.copy(isSending = false, response = respText, durationMs = durationMs)
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isSending = false, error = e.message ?: "Unknown error")
                    }
                }
            )
        }
    }

    private fun executeRequest(state: RepeaterUiState): Result<Pair<String, Long>> = try {
        val hostPort = state.host.split(":")
        val host = hostPort[0]
        val port = hostPort.getOrNull(1)?.toIntOrNull() ?: 80
        val isHttps = port == 443 || state.host.startsWith("https://")

        val headersObj = HttpHeaders.empty()
        state.headers.split("\n").filter { it.contains(":") }.forEach { line ->
            val idx = line.indexOf(':')
            headersObj.add(line.substring(0, idx).trim(), line.substring(idx + 1).trim())
        }
        if (!headersObj.contains("Host")) headersObj.add("Host", "$host:$port")
        if (state.body.isNotEmpty() && !headersObj.contains("Content-Length")) {
            headersObj.add("Content-Length", state.body.toByteArray().size.toString())
        }

        val request = HttpRequest(
            method = HttpMethod.parse(state.method),
            target = state.path.ifBlank { "/" },
            headers = headersObj,
            body = if (state.body.isNotEmpty()) state.body.toByteArray() else null
        )

        val startedAt = System.currentTimeMillis()
        val inStream: java.io.InputStream
        val outStream: java.io.OutputStream
        val closer: () -> Unit

        if (isHttps) {
            val conn = SslUpstreamConnection(host, port, 15_000, 30_000)
            conn.connect()
            inStream = conn.inputStream()
            outStream = conn.outputStream()
            closer = { conn.close() }
        } else {
            val conn = UpstreamConnection(host, port, 15_000, 30_000)
            conn.connect()
            inStream = conn.inputStream()
            outStream = conn.outputStream()
            closer = { conn.close() }
        }

        try {
            HttpSerializer.writeRequest(outStream, request)
            val parsed = HttpParser.parseResponse(inStream)
            val durationMs = System.currentTimeMillis() - startedAt
            when (parsed) {
                is AppResult.Success -> {
                    val resp = parsed.data
                    val text = buildString {
                        appendLine("${resp.version.label} ${resp.statusCode} ${resp.reasonPhrase}")
                        resp.headers.all().forEach { appendLine("${it.first}: ${it.second}") }
                        appendLine()
                        resp.body?.let { append(String(it, Charsets.UTF_8)) }
                    }
                    Result.success(text to durationMs)
                }
                is AppResult.Failure -> Result.failure(Exception(parsed.error.message))
            }
        } finally {
            closer()
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}
