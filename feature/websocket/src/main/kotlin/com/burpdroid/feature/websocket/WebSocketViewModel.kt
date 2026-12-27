package com.burpdroid.feature.websocket

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burpdroid.core.network.websocket.WebSocketConnection
import com.burpdroid.core.network.websocket.WebSocketFrame
import com.burpdroid.core.network.websocket.WebSocketRecorder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WebSocketUiState(
    val connections: List<WebSocketConnection> = emptyList(),
    val frames: List<WebSocketFrame> = emptyList(),
    val selectedConnectionId: String? = null
)

@HiltViewModel
class WebSocketViewModel @Inject constructor(
    private val recorder: WebSocketRecorder
) : ViewModel() {

    private val _uiState = MutableStateFlow(WebSocketUiState())
    val uiState: StateFlow<WebSocketUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            recorder.connections.collect { conns ->
                _uiState.value = _uiState.value.copy(connections = conns)
            }
        }
        viewModelScope.launch {
            recorder.frames.collect { frames ->
                _uiState.value = _uiState.value.copy(frames = frames)
            }
        }
    }

    fun selectConnection(id: String?) {
        _uiState.value = _uiState.value.copy(selectedConnectionId = id)
    }

    fun clear() = recorder.clear()
}
