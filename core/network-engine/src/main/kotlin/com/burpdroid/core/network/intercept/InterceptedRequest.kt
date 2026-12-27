package com.burpdroid.core.network.intercept

import com.burpdroid.core.network.http.HttpRequest
import java.util.UUID

data class InterceptedRequest(
    val id: String = UUID.randomUUID().toString(),
    val original: HttpRequest,
    val startedAt: Long = System.currentTimeMillis()
) {
    val isRequest: Boolean get() = true
}
