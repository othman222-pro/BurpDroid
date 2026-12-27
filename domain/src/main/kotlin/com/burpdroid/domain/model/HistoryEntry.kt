package com.burpdroid.domain.model

data class HistoryEntry(
    val id: Long,
    val method: String,
    val url: String,
    val host: String,
    val path: String,
    val requestHeaders: String,
    val requestBody: String?,
    val responseStatus: Int?,
    val responseHeaders: String?,
    val responseBody: String?,
    val responseTimeMs: Long?,
    val contentLength: Long?,
    val contentType: String?,
    val timestamp: Long
)
