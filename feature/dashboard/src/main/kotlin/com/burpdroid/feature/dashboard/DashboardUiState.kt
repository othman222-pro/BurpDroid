package com.burpdroid.feature.dashboard

data class DashboardUiState(
    val proxyRunning: Boolean = false,
    val proxyPort: Int = 8080,
    val requestCount: Int = 0,
    val responseCount: Int = 0,
    val error: String? = null
)
