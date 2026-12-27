package com.burpdroid.core.network.intercept

data class InterceptRule(
    val id: Long = 0,
    val name: String,
    val direction: InterceptDirection,
    val hostPattern: String? = null,
    val urlPattern: String? = null,
    val methodFilter: String? = null,
    val contentTypeFilter: String? = null,
    val statusCodeFilter: Int? = null,
    val enabled: Boolean = true,
    val priority: Int = 0
)
