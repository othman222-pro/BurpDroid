package com.burpdroid.core.network.http

data class HttpResponse(
    val version: HttpVersion,
    val statusCode: Int,
    val reasonPhrase: String,
    val headers: HttpHeaders,
    val body: ByteArray? = null
) {
    val contentType: String?
        get() = headers.get("Content-Type")

    val contentLength: Long
        get() = body?.size?.toLong() ?: headers.get("Content-Length")?.toLongOrNull() ?: 0L

    fun isSuccess(): Boolean = statusCode in 200..299
    fun isRedirect(): Boolean = statusCode in 300..399
    fun isClientError(): Boolean = statusCode in 400..499
    fun isServerError(): Boolean = statusCode in 500..599

    fun bodyAsString(): String = body?.toString(Charsets.UTF_8) ?: ""
}
