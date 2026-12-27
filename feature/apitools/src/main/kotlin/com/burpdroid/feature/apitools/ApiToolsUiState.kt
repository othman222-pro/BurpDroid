package com.burpdroid.feature.apitools

data class ApiToolsUiState(
    val baseUrl: String = "https://api.example.com",
    val endpoint: String = "/v1/resource",
    val method: String = "GET",
    val bearerToken: String = "",
    val body: String = "",
    val response: String = "",
    val durationMs: Long = 0L,
    val isSending: Boolean = false,
    val error: String? = null
)
