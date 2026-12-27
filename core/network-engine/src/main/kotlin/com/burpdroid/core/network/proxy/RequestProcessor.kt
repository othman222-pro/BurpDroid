package com.burpdroid.core.network.proxy

import com.burpdroid.core.network.connection.ProxyConfig
import com.burpdroid.core.network.connection.UpstreamConnection
import com.burpdroid.core.network.http.HttpParser
import com.burpdroid.core.network.http.HttpRequest
import com.burpdroid.core.network.http.HttpSerializer
import com.burpdroid.core.common.AppResult
import com.burpdroid.core.common.BurpLogger

class RequestProcessor(private val config: ProxyConfig) {

    fun forward(request: HttpRequest): AppResult<Pair<UpstreamConnection, Long>> {
        val host = request.host.ifEmpty { return AppResult.Failure(
            com.burpdroid.core.common.AppError.ParseError("Missing Host header")) }
        val port = if (request.headers.get("Host")?.contains(":") == true)
            request.hostPort else 80

        val startedAt = System.currentTimeMillis()
        return try {
            val upstream = UpstreamConnection(host, port, config.connectTimeoutMs, config.readTimeoutMs)
            upstream.connect()
            HttpSerializer.writeRequest(upstream.outputStream(), request)
            AppResult.Success(upstream to startedAt)
        } catch (e: Exception) {
            BurpLogger.e("Forward failed for $host:$port", e)
            AppResult.Failure(com.burpdroid.core.common.AppError.Network(e.message ?: "Forward failed", e))
        }
    }
}
