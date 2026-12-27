package com.burpdroid.core.network.proxy

import com.burpdroid.core.network.tls.TlsMitmHandler
import java.io.BufferedInputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import javax.net.ssl.SSLSocket

class SslUpstreamConnection(
    private val host: String,
    private val port: Int,
    private val connectTimeoutMs: Int,
    private val readTimeoutMs: Int
) : AutoCloseable {

    private var socket: SSLSocket? = null

    fun connect() {
        val plain = Socket()
        try {
            plain.connect(InetSocketAddress(host, port), connectTimeoutMs)

            val ctx = TlsMitmHandler.createClientSslContext()
                ?: throw IllegalStateException("Cannot create client SSL context")

            val ssl = TlsMitmHandler.wrapAsClient(plain, ctx, host, port, readTimeoutMs)
                ?: throw IllegalStateException("TLS handshake failed for $host:$port")

            socket = ssl
        } catch (e: Exception) {
            try { plain.close() } catch (_: Exception) {}
            throw e
        }
    }

    fun inputStream(): InputStream =
        BufferedInputStream(
            socket?.inputStream ?: throw IllegalStateException("Not connected")
        )

    fun outputStream(): OutputStream =
        socket?.outputStream ?: throw IllegalStateException("Not connected")

    override fun close() {
        try { socket?.close() } catch (_: Exception) {}
        socket = null
    }
}
