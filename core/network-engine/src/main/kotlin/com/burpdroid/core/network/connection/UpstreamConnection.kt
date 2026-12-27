package com.burpdroid.core.network.connection

import java.io.BufferedInputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket

class UpstreamConnection(
    private val host: String,
    private val port: Int,
    private val connectTimeoutMs: Int,
    private val readTimeoutMs: Int
) : AutoCloseable {
    private var socket: Socket? = null

    fun connect() {
        val s = Socket()
        s.connect(InetSocketAddress(host, port), connectTimeoutMs)
        s.soTimeout = readTimeoutMs
        socket = s
    }

    fun inputStream(): InputStream =
        BufferedInputStream(socket?.getInputStream()
            ?: throw IllegalStateException("Not connected"))

    fun outputStream(): OutputStream =
        socket?.getOutputStream()
            ?: throw IllegalStateException("Not connected")

    fun rawSocket(): Socket =
        socket ?: throw IllegalStateException("Not connected")

    override fun close() {
        try { socket?.close() } catch (_: Exception) {}
        socket = null
    }
}
