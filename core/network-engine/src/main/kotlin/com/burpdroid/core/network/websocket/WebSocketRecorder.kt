package com.burpdroid.core.network.websocket

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

data class WebSocketConnection(
    val id: String,
    val url: String,
    val host: String,
    val path: String,
    val startedAt: Long,
    val closedAt: Long? = null,
    val state: String = "OPEN"
)

@Singleton
class WebSocketRecorder @Inject constructor() {

    private val _connections = MutableStateFlow<List<WebSocketConnection>>(emptyList())
    val connections: StateFlow<List<WebSocketConnection>> = _connections

    private val _frames = MutableStateFlow<List<WebSocketFrame>>(emptyList())
    val frames: StateFlow<List<WebSocketFrame>> = _frames

    fun recordConnection(connection: WebSocketConnection) {
        _connections.update { it + connection }
    }

    fun closeConnection(id: String, closedAt: Long = System.currentTimeMillis()) {
        _connections.update { list ->
            list.map {
                if (it.id == id) it.copy(closedAt = closedAt, state = "CLOSED") else it
            }
        }
    }

    fun recordFrame(frame: WebSocketFrame) {
        _frames.update { it + frame }
    }

    fun framesFor(connectionId: String): List<WebSocketFrame> =
        _frames.value.filter { it.connectionId == connectionId }

    fun clear() {
        _connections.value = emptyList()
        _frames.value = emptyList()
    }
}
