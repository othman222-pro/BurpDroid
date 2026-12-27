package com.burpdroid.feature.intruder

data class RawHttpResult(
    val statusCode: Int?,
    val responseLength: Int,
    val responseTimeMs: Long,
    val error: String?
)
