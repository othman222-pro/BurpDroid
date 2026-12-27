package com.burpdroid.core.network.websocket

data class WebSocketFrame(
    val id: String,
    val connectionId: String,
    val direction: Direction,
    val isText: Boolean,
    val isFinal: Boolean,
    val payload: String,
    val timestamp: Long
) {
    enum class Direction {
        CLIENT_TO_SERVER,
        SERVER_TO_CLIENT
    }
}
