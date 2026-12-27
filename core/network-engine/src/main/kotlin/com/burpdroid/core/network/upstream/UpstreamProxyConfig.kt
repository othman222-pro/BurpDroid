package com.burpdroid.core.network.upstream

data class UpstreamProxyConfig(
    val enabled: Boolean = false,
    val type: Type = Type.HTTP,
    val host: String = "",
    val port: Int = 8080,
    val username: String? = null,
    val password: String? = null
) {
    enum class Type { HTTP, SOCKS5 }
}
