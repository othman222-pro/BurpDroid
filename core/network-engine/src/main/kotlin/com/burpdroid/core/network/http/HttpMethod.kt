package com.burpdroid.core.network.http

enum class HttpMethod {
    GET, POST, PUT, DELETE, PATCH, HEAD, OPTIONS, TRACE, CONNECT, UNKNOWN;

    companion object {
        fun parse(raw: String): HttpMethod =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UNKNOWN
    }
}
