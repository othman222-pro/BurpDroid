package com.burpdroid.core.network.proxy

import com.burpdroid.core.common.AppResult
import com.burpdroid.core.network.connection.UpstreamConnection
import com.burpdroid.core.network.http.HttpParser
import com.burpdroid.core.network.http.HttpResponse

class ResponseProcessor {
    fun readResponse(upstream: UpstreamConnection): AppResult<HttpResponse> {
        return try {
            HttpParser.parseResponse(upstream.inputStream())
        } catch (e: Exception) {
            AppResult.Failure(com.burpdroid.core.common.AppError.ParseError(
                "Response read failed: ${e.message}", e))
        }
    }
}
