package com.burpdroid.core.network.proxy

import com.burpdroid.core.network.http.HttpRequest
import com.burpdroid.core.network.http.HttpResponse

interface HistorySink {
    suspend fun record(request: HttpRequest, response: HttpResponse?, durationMs: Long)
}
