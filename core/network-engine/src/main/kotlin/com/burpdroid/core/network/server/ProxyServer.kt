package com.burpdroid.core.network.server

import com.burpdroid.core.common.BurpLogger
import com.burpdroid.core.network.connection.ProxyConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket

class ProxyServer(
    private val config: ProxyConfig,
    private val onClient: (Socket) -> Unit
) {
    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    @Volatile private var running = false

    fun start() {
        if (running) return
        val sock = ServerSocket()
        sock.reuseAddress = true
        sock.bind(InetSocketAddress(config.bindAddress, config.port))
        serverSocket = sock
        running = true

        acceptJob = scope.launch {
            BurpLogger.i("Proxy listening on ${config.bindAddress}:${config.port}")
            while (isActive) {
                try {
                    val client = sock.accept()
                    client.tcpNoDelay = true
                    scope.launch { onClient(client) }
                } catch (e: Exception) {
                    if (!isActive) break
                    BurpLogger.e("Accept error: ${e.message}", e)
                }
            }
        }
    }

    fun stop() {
        running = false
        acceptJob?.cancel()
        try { serverSocket?.close() } catch (_: Exception) {}
        serverSocket = null
        scope.cancel()
        BurpLogger.i("Proxy stopped")
    }

    fun isRunning(): Boolean = running
}
