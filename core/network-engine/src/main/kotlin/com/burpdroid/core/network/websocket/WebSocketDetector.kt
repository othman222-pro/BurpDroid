package com.burpdroid.core.network.websocket

import com.burpdroid.core.network.http.HttpRequest

object WebSocketDetector {

    fun isUpgradeRequest(request: HttpRequest): Boolean {
        val upgrade = request.headers.get("Upgrade") ?: return false
        if (!upgrade.equals("websocket", ignoreCase = true)) return false
        return request.headers.contains("Sec-WebSocket-Key")
    }

    fun isUpgradeResponse(statusCode: Int): Boolean = statusCode == 101
}
