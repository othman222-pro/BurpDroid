package com.burpdroid.feature.apitools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burpdroid.core.common.AppResult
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
class ApiToolsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(ApiToolsUiState())
    val uiState: StateFlow<ApiToolsUiState> = _uiState.asStateFlow()

    fun setBaseUrl(v: String) = _uiState.update { it.copy(baseUrl = v) }
    fun setEndpoint(v: String) = _uiState.update { it.copy(endpoint = v) }
    fun setMethod(v: String) = _uiState.update { it.copy(method = v.uppercase()) }
    fun setBearer(v: String) = _uiState.update { it.copy(bearerToken = v) }
    fun setBody(v: String) = _uiState.update { it.copy(body = v) }

    fun send() {
        val s = _uiState.value
        if (s.baseUrl.isBlank()) {
            _uiState.update { it.copy(error = "Base URL required") }
            return
        }
        _uiState.update { it.copy(isSending = true, error = null, response = "") }

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { execute(s) }
            result.fold(
                onSuccess = { (text, duration) ->
                    _uiState.update {
                        it.copy(isSending = false, response = text, durationMs = duration)
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(isSending = false, error = e.message ?: "Error")
                    }
                }
            )
        }
    }

    private fun execute(s: ApiToolsUiState): Result<Pair<String, Long>> = try {
        val withoutProtocol = s.baseUrl.removePrefix("https://").removePrefix("http://")
        val isHttps = s.baseUrl.startsWith("https://")
        val hostPort = withoutProtocol.split("/").first()
        val parts = hostPort.split(":")
        val host = parts[0]
        val port = parts.getOrNull(1)?.toIntOrNull() ?: if (isHttps) 443 else 80

        val headers = HttpHeaders.empty()
        headers.add("Host", "$host:$port")
        headers.add("Accept", "application/json, */*")
        if (s.bearerToken.isNotBlank()) {
            headers.add("Authorization", "Bearer ${s.bearerToken}")
        }
        if (s.body.isNotBlank()) {
            headers.add("Content-Type", "application/json")
            headers.add("Content-Length", s.body.toByteArray().size.toString())
        }

        val request = HttpRequest(
            method = HttpMethod.parse(s.method),
            target = s.endpoint.ifBlank { "/" },
            headers = headers,
            body = if (s.body.isNotBlank()) s.body.toByteArray() else null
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
            val conn = com.burpdroid.core.network.connection.UpstreamConnection(host, port, 15_000, 30_000)
            conn.connect()
            inStream = conn.inputStream()
            outStream = conn.outputStream()
            closer = { conn.close() }
        }

        try {
            HttpSerializer.writeRequest(outStream, request)
            val parsed = HttpParser.parseResponse(inStream)
            val duration = System.currentTimeMillis() - startedAt
            when (parsed) {
                is AppResult.Success -> {
                    val resp = parsed.data
                    val text = buildString {
                        appendLine("${resp.version.label} ${resp.statusCode} ${resp.reasonPhrase}")
                        resp.headers.all().forEach { appendLine("${it.first}: ${it.second}") }
                        appendLine()
                        resp.body?.let { append(String(it, Charsets.UTF_8)) }
                    }
                    Result.success(text to duration)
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
