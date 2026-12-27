package com.burpdroid.core.network.history

import com.burpdroid.core.database.dao.HistoryDao
import com.burpdroid.core.database.entity.HistoryEntity
import com.burpdroid.core.network.http.HttpHeaders
import com.burpdroid.core.network.http.HttpRequest
import com.burpdroid.core.network.http.HttpResponse
import com.burpdroid.core.network.proxy.HistorySink

class RoomHistorySink(
    private val historyDao: HistoryDao
) : HistorySink {

    override suspend fun record(request: HttpRequest, response: HttpResponse?, durationMs: Long) {
        val entity = HistoryEntity(
            method = request.method.name,
            url = buildUrl(request),
            host = request.host,
            path = request.target,
            requestHeaders = formatHeaders(request.headers),
            requestBody = request.body?.let { String(it, Charsets.UTF_8) }
                ?.takeIf { it.isNotEmpty() },
            responseStatus = response?.statusCode,
            responseHeaders = response?.let { formatHeaders(it.headers) },
            responseBody = response?.body?.let { String(it, Charsets.UTF_8) }
                ?.takeIf { it.isNotEmpty() },
            responseTimeMs = durationMs,
            contentLength = response?.contentLength,
            contentType = response?.contentType,
            timestamp = System.currentTimeMillis()
        )
        historyDao.insert(entity)
    }

    private fun buildUrl(request: HttpRequest): String {
        val scheme = if (request.headers.get("X-BurpDroid-Scheme") == "https") "https" else "http"
        val host = request.host
        val target = if (request.target.startsWith("/")) request.target else "/${request.target}"
        return "$scheme://$host$target"
    }

    private fun formatHeaders(headers: HttpHeaders): String =
        headers.all().joinToString("\r\n") { "${it.first}: ${it.second}" }
}
