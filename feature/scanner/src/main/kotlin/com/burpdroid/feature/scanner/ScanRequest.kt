package com.burpdroid.feature.scanner

data class ScanRequest(
    val url: String,
    val host: String,
    val port: Int,
    val isHttps: Boolean,
    val path: String
)
