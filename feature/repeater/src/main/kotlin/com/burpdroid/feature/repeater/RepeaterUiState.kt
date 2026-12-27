package com.burpdroid.feature.repeater

data class RepeaterUiState(
    val method: String = "GET",
    val host: String = "",
    val path: String = "/",
    val headers: String = "User-Agent: BurpDroid-Repeater\nAccept: */*",
    val body: String = "",
    val response: String = "",
    val isSending: Boolean = false,
    val error: String? = null,
    val durationMs: Long = 0L
)
