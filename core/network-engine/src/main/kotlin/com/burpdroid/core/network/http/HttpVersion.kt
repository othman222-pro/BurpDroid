package com.burpdroid.core.network.http

enum class HttpVersion(val label: String) {
    HTTP_1_0("HTTP/1.0"),
    HTTP_1_1("HTTP/1.1"),
    HTTP_2("HTTP/2.0"),
    UNKNOWN("HTTP/1.1");

    companion object {
        fun parse(raw: String): HttpVersion = when (raw.trim()) {
            "HTTP/1.0" -> HTTP_1_0
            "HTTP/1.1" -> HTTP_1_1
            "HTTP/2", "HTTP/2.0" -> HTTP_2
            else -> UNKNOWN
        }
    }
}
