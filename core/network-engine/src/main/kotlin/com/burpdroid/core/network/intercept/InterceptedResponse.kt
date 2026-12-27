package com.burpdroid.core.network.intercept

import com.burpdroid.core.network.http.HttpResponse
import java.util.UUID

data class InterceptedResponse(
    val id: String = UUID.randomUUID().toString(),
    val original: HttpResponse,
    val startedAt: Long = System.currentTimeMillis()
) {
    val isResponse: Boolean get() = true
}
