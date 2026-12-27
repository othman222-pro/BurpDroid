package com.burpdroid.core.network.connection

data class ProxyConfig(
    val port: Int = 8080,
    val bindAddress: String = "127.0.0.1",
    val mitmEnabled: Boolean = false,
    val maxConnections: Int = 100,
    val connectTimeoutMs: Int = 15_000,
    val readTimeoutMs: Int = 30_000,
    val maxBodySize: Long = 50L * 1024 * 1024
)
