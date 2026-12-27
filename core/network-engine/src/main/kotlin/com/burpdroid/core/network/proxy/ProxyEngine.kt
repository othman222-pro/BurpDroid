package com.burpdroid.core.network.proxy

import com.burpdroid.core.common.AppResult
import com.burpdroid.core.common.BurpLogger
import com.burpdroid.core.network.connection.ClientConnection
import com.burpdroid.core.network.connection.ConnectionManager
import com.burpdroid.core.network.connection.ProxyConfig
import com.burpdroid.core.network.http.HttpHeaders
import com.burpdroid.core.network.http.HttpMethod
import com.burpdroid.core.network.http.HttpParser
import com.burpdroid.core.network.http.HttpRequest
import com.burpdroid.core.network.http.HttpResponse
import com.burpdroid.core.network.http.HttpSerializer
import com.burpdroid.core.network.http.HttpVersion
import com.burpdroid.core.network.intercept.InterceptManager
import com.burpdroid.core.network.server.ProxyServer
import com.burpdroid.core.network.tls.CertificateGenerator
import com.burpdroid.core.network.tls.KeyStoreManager
import com.burpdroid.core.network.tls.TlsConfig
import com.burpdroid.core.network.tls.TlsMitmHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.net.Socket
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProxyEngine @Inject constructor(
    private val interceptManager: InterceptManager,
    private val historySink: HistorySink,
    private val keyStoreManager: KeyStoreManager
) {
    private var config: ProxyConfig = ProxyConfig()
    private var server: ProxyServer? = null
    private var connectionManager: ConnectionManager? = null
    private val requestProcessor = RequestProcessor(config)
    private val responseProcessor = ResponseProcessor()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val requestCount = AtomicInteger(0)
    private val responseCount = AtomicInteger(0)

    fun start(port: Int = 8080): ProxyEngineState {
        return try {
            if (server?.isRunning() == true) {
                return ProxyEngineState.Running(config.port)
            }
            config = config.copy(port = port)
            connectionManager = ConnectionManager(config)
            server = ProxyServer(config) { socket -> handleClient(socket) }
            server?.start()
            BurpLogger.i("ProxyEngine started on port $port")
            ProxyEngineState.Running(port)
        } catch (e: Exception) {
            BurpLogger.e("ProxyEngine start failed", e)
            ProxyEngineState.Error(e.message ?: "Unknown error")
        }
    }

    fun stop() {
        server?.stop()
        server = null
    }

    fun isRunning(): Boolean = server?.isRunning() == true
    fun stats(): Pair<Int, Int> = requestCount.get() to responseCount.get()

    private fun handleClient(socket: Socket) {
        val cm = connectionManager ?: return
        if (!cm.tryAcquire()) {
            try { socket.close() } catch (_: Exception) {}
            return
        }
        val client = ClientConnection(socket)
        try {
            handleRequest(client)
        } catch (e: Exception) {
            BurpLogger.e("Client handling error: ${e.message}", e)
        } finally {
            client.close()
            cm.release()
        }
    }

    private fun handleRequest(client: ClientConnection) {
        val parsed = HttpParser.parseRequest(client.inputStream())
        when (parsed) {
            is AppResult.Failure -> {
                BurpLogger.w("Parse failed: ${parsed.error.message}")
                return
            }
            is AppResult.Success -> {
                var request = parsed.data
                requestCount.incrementAndGet()

                if (request.method == HttpMethod.CONNECT) {
                    handleConnect(client, request.target)
                    return
                }

                // Intercept: pause if enabled + matching
                if (interceptManager.shouldIntercept(request)) {
                    val modified = runBlocking { interceptManager.pauseRequest(request) }
                    if (modified == null) {
                        BurpLogger.i("HTTP request dropped by user")
                        return
                    }
                    request = modified
                }

                val forwardResult = requestProcessor.forward(request)
                when (forwardResult) {
                    is AppResult.Failure -> sendError(client, 502, "Bad Gateway")
                    is AppResult.Success -> {
                        val (upstream, startedAt) = forwardResult.data
                        try {
                            val respResult = responseProcessor.readResponse(upstream)
                            when (respResult) {
                                is AppResult.Success -> {
                                    var response = respResult.data
                                    responseCount.incrementAndGet()

                                    if (interceptManager.shouldIntercept(response)) {
                                        val modified = runBlocking {
                                            interceptManager.pauseResponse(response)
                                        }
                                        if (modified == null) {
                                            BurpLogger.i("HTTP response dropped by user")
                                            return
                                        }
                                        response = modified
                                    }

                                    HttpSerializer.writeResponse(client.outputStream(), response)
                                    recordHistory(
                                        request,
                                        response,
                                        System.currentTimeMillis() - startedAt
                                    )
                                }
                                is AppResult.Failure -> sendError(client, 502, "Bad Gateway")
                            }
                        } finally {
                            upstream.close()
                        }
                    }
                }
            }
        }
    }

    private fun handleConnect(client: ClientConnection, target: String) {
        val parts = target.split(":")
        if (parts.size != 2) {
            sendError(client, 400, "Bad Request")
            return
        }
        val host = parts[0]
        val port = parts[1].toIntOrNull() ?: 443

        // 1. Acknowledge CONNECT (plain text, before TLS)
        try {
            val established = "HTTP/1.1 200 Connection Established\r\n\r\n"
            client.outputStream().write(established.toByteArray())
            client.outputStream().flush()
        } catch (e: Exception) {
            BurpLogger.e("CONNECT ack failed: ${e.message}", e)
            return
        }

        // 2. Load or create CA
        val ca = keyStoreManager.loadOrCreateCa(TlsConfig())
        if (ca == null) {
            BurpLogger.e("No CA available for MITM on $host:$port")
            return
        }
        val (caKeyPair, caCert, _) = ca

        // 3. Generate fake host cert signed by our CA
        val (hostKeyPair, hostCert) =
            CertificateGenerator.generateHostCertificate(host, caKeyPair, caCert)

        // 4. Server SSL context that presents our fake cert
        val serverCtx = TlsMitmHandler.createServerSslContext(hostKeyPair, hostCert, caCert)
        if (serverCtx == null) {
            BurpLogger.e("Server SSLContext failed for $host")
            return
        }

        // 5. Wrap client socket as server TLS socket
        val clientSsl = TlsMitmHandler.wrapAsServer(client.socket, serverCtx, host)
        if (clientSsl == null) {
            BurpLogger.e("Client TLS wrap failed for $host:$port")
            return
        }

        try {
            // 6. Read the HTTP request over TLS
            val parsed = HttpParser.parseRequest(clientSsl.inputStream)
            if (parsed is AppResult.Failure) {
                BurpLogger.w("MITM: request parse failed: ${parsed.error.message}")
                return
            }
            var request = (parsed as AppResult.Success).data
            requestCount.incrementAndGet()

            // Ensure Host header is present
            if (!request.headers.contains("Host")) {
                request = request.copy(
                    headers = request.headers.copy().apply { add("Host", "$host:$port") }
                )
            }

            // Intercept
            if (interceptManager.shouldIntercept(request)) {
                val modified = runBlocking { interceptManager.pauseRequest(request) }
                if (modified == null) {
                    BurpLogger.i("HTTPS request dropped by user")
                    return
                }
                request = modified
            }

            // 7. Connect to real upstream over TLS
            val upstream = SslUpstreamConnection(host, port, 15_000, 30_000)
            val startedAt = System.currentTimeMillis()
            try {
                try {
                    upstream.connect()
                } catch (e: Exception) {
                    BurpLogger.e("MITM upstream connect failed for $host:$port: ${e.message}", e)
                    return
                }

                HttpSerializer.writeRequest(upstream.outputStream(), request)

                // 8. Read upstream response
                val respParsed = HttpParser.parseResponse(upstream.inputStream())
                if (respParsed is AppResult.Failure) {
                    BurpLogger.w("MITM: response parse failed: ${respParsed.error.message}")
                    return
                }
                var response = (respParsed as AppResult.Success).data
                responseCount.incrementAndGet()

                if (interceptManager.shouldIntercept(response)) {
                    val modified = runBlocking { interceptManager.pauseResponse(response) }
                    if (modified == null) {
                        BurpLogger.i("HTTPS response dropped by user")
                        return
                    }
                    response = modified
                }

                // 9. Send response back over TLS to client
                HttpSerializer.writeResponse(clientSsl.outputStream, response)
                recordHistory(request, response, System.currentTimeMillis() - startedAt)
            } finally {
                upstream.close()
            }
        } catch (e: Exception) {
            BurpLogger.e("MITM handler error for $host:$port: ${e.message}", e)
        } finally {
            try { clientSsl.close() } catch (_: Exception) {}
        }
    }

    private fun sendError(client: ClientConnection, code: Int, reason: String) {
        val body = "BurpDroid error: $code $reason".toByteArray()
        val response = HttpResponse(
            version = HttpVersion.HTTP_1_1,
            statusCode = code,
            reasonPhrase = reason,
            headers = HttpHeaders.empty().apply {
                add("Content-Type", "text/plain; charset=utf-8")
                add("Content-Length", body.size.toString())
                add("Connection", "close")
            },
            body = body
        )
        try {
            HttpSerializer.writeResponse(client.outputStream(), response)
        } catch (_: Exception) {}
    }

    private fun recordHistory(request: HttpRequest, response: HttpResponse?, durationMs: Long) {
        scope.launch {
            try {
                historySink.record(request, response, durationMs)
            } catch (e: Exception) {
                BurpLogger.e("History record failed: ${e.message}", e)
            }
        }
    }
}
