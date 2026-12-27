package com.burpdroid.feature.decoder

import android.util.Base64
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.net.URLDecoder
import java.net.URLEncoder
import javax.inject.Inject

@HiltViewModel
class DecoderViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(DecoderUiState())
    val uiState: StateFlow<DecoderUiState> = _uiState.asStateFlow()

    fun setInput(v: String) = _uiState.update { it.copy(input = v, error = null) }
    fun setMode(v: String) = _uiState.update { it.copy(mode = v, error = null) }

    fun encode() = transform(true)
    fun decode() = transform(false)

    private fun transform(isEncode: Boolean) {
        val state = _uiState.value
        try {
            val result = when (state.mode) {
                "URL" -> if (isEncode) URLEncoder.encode(state.input, "UTF-8")
                         else URLDecoder.decode(state.input, "UTF-8")
                "Base64" -> if (isEncode) Base64.encodeToString(state.input.toByteArray(), Base64.NO_WRAP)
                            else String(Base64.decode(state.input, Base64.DEFAULT))
                "Hex" -> if (isEncode) state.input.toByteArray().joinToString("") { "%02x".format(it) }
                         else String(state.input.chunked(2).map { it.toInt(16).toByte() }.toByteArray())
                "HTML" -> if (isEncode) state.input
                            .replace("&", "&amp;").replace("<", "&lt;")
                            .replace(">", "&gt;").replace("\"", "&quot;")
                          else state.input
                            .replace("&lt;", "<").replace("&gt;", ">")
                            .replace("&quot;", "\"").replace("&amp;", "&")
                "JWT" -> decodeJwt(state.input)
                else -> state.input
            }
            _uiState.update { it.copy(output = result, error = null) }
        } catch (e: Exception) {
            _uiState.update { it.copy(error = e.message ?: "Error", output = "") }
        }
    }

    private fun decodeJwt(token: String): String {
        val parts = token.split(".")
        if (parts.size < 2) return "Not a valid JWT (need at least 2 parts)"
        return buildString {
            appendLine("Header:")
            appendLine(String(Base64.decode(parts[0], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)))
            appendLine()
            appendLine("Payload:")
            appendLine(String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)))
        }
    }
}
