package com.burpdroid.core.network.connection

import java.io.BufferedInputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.Socket

class ClientConnection(val socket: Socket) : AutoCloseable {
    private var _input: InputStream? = null
    private var _output: OutputStream? = null

    fun inputStream(): InputStream {
        return _input ?: BufferedInputStream(socket.getInputStream()).also { _input = it }
    }

    fun outputStream(): OutputStream {
        return _output ?: socket.getOutputStream().also { _output = it }
    }

    val remoteAddress: String
        get() = socket.inetAddress?.hostAddress ?: "unknown"

    override fun close() {
        try { socket.close() } catch (_: Exception) {}
    }
}
