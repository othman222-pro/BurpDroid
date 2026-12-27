package com.burpdroid.feature.intruder

data class IntruderResult(
    val index: Int,
    val payloadsUsed: Map<Int, String>,
    val statusCode: Int?,
    val responseLength: Int,
    val responseTimeMs: Long,
    val error: String?
)
