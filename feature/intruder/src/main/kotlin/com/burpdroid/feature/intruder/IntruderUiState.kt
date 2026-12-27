package com.burpdroid.feature.intruder

data class IntruderUiState(
    val template: String = "GET / HTTP/1.1\nHost: example.com\n\n",
    val host: String = "",
    val port: String = "80",
    val isHttps: Boolean = false,
    val attackType: AttackType = AttackType.SNIPER,
    val payloadsText: String = "",
    val running: Boolean = false,
    val progress: Int = 0,
    val total: Int = 0,
    val results: List<IntruderResult> = emptyList(),
    val error: String? = null
)
