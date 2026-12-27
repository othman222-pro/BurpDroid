package com.burpdroid.feature.scanner

import com.burpdroid.core.common.AppResult
import com.burpdroid.core.network.connection.UpstreamConnection
import com.burpdroid.core.network.http.HttpHeaders
import com.burpdroid.core.network.http.HttpMethod
import com.burpdroid.core.network.http.HttpParser
import com.burpdroid.core.network.http.HttpRequest
import com.burpdroid.core.network.http.HttpResponse
import com.burpdroid.core.network.http.HttpSerializer
import com.burpdroid.core.network.http.HttpVersion
import com.burpdroid.core.network.proxy.SslUpstreamConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScannerHttpClient @Inject constructor() {

    suspend fun send(
        method: String,
        host: String,
        port: Int,
        isHttps: Boolean,
        path: String,
        extraHeaders: Map<String, String> = emptyMap(),
        body: String? = null
    ): HttpResponse? = withContext(Dispatchers.IO) {
        try {
            val headers = HttpHeaders.empty()
            headers.add("Host", "$host:$port")
            headers.add("User-Agent", "BurpDroid-Scanner/1.0")
            headers.add("Accept", "*/*")
            headers.add("Connection", "close")
            extraHeaders.forEach { (k, v) -> headers.set(k, v) }
            if (body != null) {
                headers.set("Content-Length", body.toByteArray().size.toString())
            }

            val request = HttpRequest(
                method = HttpMethod.parse(method),
                target = path.ifBlank { "/" },
                version = HttpVersion.HTTP_1_1,
                headers = headers,
                body = body?.toByteArray()
            )

            val inStream: java.io.InputStream
            val outStream: java.io.OutputStream
            val closer: () -> Unit

            if (isHttps) {
                val conn = SslUpstreamConnection(host, port, 15_000, 20_000)
                conn.connect()
                inStream = conn.inputStream()
                outStream = conn.outputStream()
                closer = { conn.close() }
            } else {
                val conn = UpstreamConnection(host, port, 15_000, 20_000)
                conn.connect()
                inStream = conn.inputStream()
                outStream = conn.outputStream()
                closer = { conn.close() }
            }

            try {
                HttpSerializer.writeRequest(outStream, request)
                val parsed = HttpParser.parseResponse(inStream)
                when (parsed) {
                    is AppResult.Success -> parsed.data
                    is AppResult.Failure -> null
                }
            } finally {
                closer()
            }
        } catch (_: Exception) {
            null
        }
    }
}
