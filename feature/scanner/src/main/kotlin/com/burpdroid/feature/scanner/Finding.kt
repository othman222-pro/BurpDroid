package com.burpdroid.feature.scanner

data class Finding(
    val id: String,
    val title: String,
    val description: String,
    val severity: Severity,
    val type: CheckType,
    val url: String,
    val evidence: String,
    val recommendation: String
)
