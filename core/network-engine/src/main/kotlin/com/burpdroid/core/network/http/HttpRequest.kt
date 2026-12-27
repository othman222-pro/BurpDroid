package com.burpdroid.core.network.http

data class HttpRequest(
    val method: HttpMethod,
    val target: String,
    val version: HttpVersion = HttpVersion.HTTP_1_1,
    val headers: HttpHeaders,
    val body: ByteArray? = null
) {
    val host: String
        get() = headers.get("Host")?.substringBefore(":") ?: ""

    val hostPort: Int
        get() = headers.get("Host")?.substringAfter(":", "80")?.toIntOrNull() ?: 80

    val contentType: String?
        get() = headers.get("Content-Type")

    val contentLength: Long
        get() = body?.size?.toLong() ?: 0L

    fun bodyAsString(): String = body?.toString(Charsets.UTF_8) ?: ""
}
