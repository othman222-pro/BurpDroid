package com.burpdroid.feature.intruder

data class PayloadSubstitution(
    val index: Int,
    val payloadsUsed: Map<Int, String>,
    val requestText: String
)
