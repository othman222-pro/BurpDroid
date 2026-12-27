package com.burpdroid.core.network.upstream

import java.io.IOException
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Minimal SOCKS5 client (no auth).
 * Used as an upstream proxy: we connect to the SOCKS5 proxy, ask it to
 * connect to the real target, and get back a plain socket.
 */
class Socks5Client(
    private val proxyHost: String,
    private val proxyPort: Int,
    private val timeoutMs: Int = 10_000
) {

    fun connect(targetHost: String, targetPort: Int): Socket {
        val socket = Socket()
        try {
            socket.connect(InetSocketAddress(proxyHost, proxyPort), timeoutMs)
            socket.soTimeout = timeoutMs

            val out = socket.getOutputStream()
            val inp = socket.getInputStream()

            // 1. Greeting: no auth
            out.write(byteArrayOf(0x05, 0x01, 0x00))
            out.flush()

            val greetingResp = ByteArray(2)
            readFully(inp, greetingResp)
            if (greetingResp[0] != 0x05.toByte() || greetingResp[1] != 0x00.toByte()) {
                throw IOException("SOCKS5 method negotiation failed")
            }

            // 2. CONNECT command with domain name
            val hostBytes = targetHost.toByteArray(Charsets.UTF_8)
            val portBytes = byteArrayOf(
                (targetPort shr 8 and 0xFF).toByte(),
                (targetPort and 0xFF).toByte()
            )

            val req = ByteArray(7 + hostBytes.size)
            req[0] = 0x05
            req[1] = 0x01  // CONNECT
            req[2] = 0x00  // RSV
            req[3] = 0x03  // ATYP: domain name
            req[4] = hostBytes.size.toByte()
            System.arraycopy(hostBytes, 0, req, 5, hostBytes.size)
            req[5 + hostBytes.size] = portBytes[0]
            req[6 + hostBytes.size] = portBytes[1]

            out.write(req)
            out.flush()

            // 3. Read response
            val respHeader = ByteArray(4)
            readFully(inp, respHeader)

            if (respHeader[0] != 0x05.toByte()) {
                throw IOException("Invalid SOCKS5 version: ${respHeader[0]}")
            }
            if (respHeader[1] != 0x00.toByte()) {
                throw IOException("SOCKS5 connect failed: code=${respHeader[1]}")
            }

            // 4. Skip bound address
            when (respHeader[3]) {
                0x01.toByte() -> readFully(inp, ByteArray(4 + 2))
                0x03.toByte() -> {
                    val len = inp.read()
                    if (len < 0) throw IOException("Unexpected EOF reading bound addr length")
                    readFully(inp, ByteArray(len + 2))
                }
                0x04.toByte() -> readFully(inp, ByteArray(16 + 2))
                else -> throw IOException("Unknown ATYP: ${respHeader[3]}")
            }

            return socket
        } catch (e: Exception) {
            try { socket.close() } catch (_: Exception) {}
            throw e
        }
    }

    private fun readFully(inp: InputStream, buf: ByteArray) {
        var offset = 0
        while (offset < buf.size) {
            val n = inp.read(buf, offset, buf.size - offset)
            if (n == -1) throw IOException("Unexpected EOF")
            offset += n
        }
    }
}
