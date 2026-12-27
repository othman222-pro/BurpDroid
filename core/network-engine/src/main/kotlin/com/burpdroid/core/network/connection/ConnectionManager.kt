package com.burpdroid.core.network.connection

import com.burpdroid.core.common.BurpLogger
import java.util.concurrent.atomic.AtomicInteger

class ConnectionManager(private val config: ProxyConfig) {
    private val activeConnections = AtomicInteger(0)

    fun tryAcquire(): Boolean {
        val current = activeConnections.incrementAndGet()
        if (current > config.maxConnections) {
            activeConnections.decrementAndGet()
            BurpLogger.w("Connection limit reached: ${config.maxConnections}")
            return false
        }
        return true
    }

    fun release() {
        activeConnections.decrementAndGet()
    }

    fun activeCount(): Int = activeConnections.get()
}
