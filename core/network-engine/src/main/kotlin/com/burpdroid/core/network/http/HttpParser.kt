package com.burpdroid.core.network.http

import com.burpdroid.core.common.AppError
import com.burpdroid.core.common.AppResult
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream

object HttpParser {
    private const val MAX_LINE_LENGTH = 8192
    private const val MAX_HEADER_COUNT = 100
    private const val MAX_BODY_SIZE = 50 * 1024 * 1024

    fun parseRequest(input: InputStream): AppResult<HttpRequest> {
        return try {
            val buffered = input as? BufferedInputStream ?: BufferedInputStream(input)
            val requestLine = readLine(buffered)
                ?: return AppResult.Failure(AppError.ParseError("Empty request"))

            val parts = requestLine.split(" ")
            if (parts.size < 2) {
                return AppResult.Failure(AppError.ParseError("Malformed request line: $requestLine"))
            }

            val method = HttpMethod.parse(parts[0])
            val target = parts[1]
            val version = if (parts.size >= 3) HttpVersion.parse(parts[2]) else HttpVersion.HTTP_1_1

            val headers = parseHeaders(buffered)
                ?: return AppResult.Failure(AppError.ParseError("Malformed headers"))

            val body = readBody(buffered, headers)

            AppResult.Success(HttpRequest(method, target, version, headers, body))
        } catch (e: Exception) {
            AppResult.Failure(AppError.ParseError("Request parse failed: ${e.message}", e))
        }
    }

    fun parseResponse(input: InputStream): AppResult<HttpResponse> {
        return try {
            val buffered = input as? BufferedInputStream ?: BufferedInputStream(input)
            val statusLine = readLine(buffered)
                ?: return AppResult.Failure(AppError.ParseError("Empty response"))

            val parts = statusLine.split(" ", limit = 3)
            if (parts.size < 2) {
                return AppResult.Failure(AppError.ParseError("Malformed status line: $statusLine"))
            }

            val version = HttpVersion.parse(parts[0])
            val statusCode = parts[1].toIntOrNull()
                ?: return AppResult.Failure(AppError.ParseError("Invalid status code: ${parts[1]}"))
            val reasonPhrase = if (parts.size >= 3) parts[2] else ""

            val headers = parseHeaders(buffered)
                ?: return AppResult.Failure(AppError.ParseError("Malformed headers"))

            val body = readBody(buffered, headers)

            AppResult.Success(HttpResponse(version, statusCode, reasonPhrase, headers, body))
        } catch (e: Exception) {
            AppResult.Failure(AppError.ParseError("Response parse failed: ${e.message}", e))
        }
    }

    private fun parseHeaders(input: InputStream): HttpHeaders? {
        val headers = HttpHeaders.empty()
        var count = 0
        while (true) {
            val line = readLine(input) ?: return null
            if (line.isEmpty()) break
            if (count++ > MAX_HEADER_COUNT) return null
            val colon = line.indexOf(':')
            if (colon <= 0) return null
            val name = line.substring(0, colon).trim()
            val value = line.substring(colon + 1).trim()
            headers.add(name, value)
        }
        return headers
    }

    private fun readLine(input: InputStream): String? {
        val buffer = ByteArrayOutputStream()
        var prev = -1
        while (true) {
            val curr = input.read()
            if (curr == -1) {
                if (buffer.size() == 0) return null
                break
            }
            if (prev == '\r'.code && curr == '\n'.code) {
                val bytes = buffer.toByteArray()
                return String(bytes, 0, bytes.size - 1, Charsets.ISO_8859_1)
            }
            if (buffer.size() > MAX_LINE_LENGTH) {
                throw IllegalStateException("Line too long")
            }
            buffer.write(curr)
            prev = curr
        }
        return buffer.toString(Charsets.ISO_8859_1.name())
    }

    private fun readBody(input: InputStream, headers: HttpHeaders): ByteArray? {
        val te = headers.get("Transfer-Encoding")
        if (te?.contains("chunked", ignoreCase = true) == true) {
            return readChunkedBody(input)
        }

        val cl = headers.get("Content-Length")?.toLongOrNull()
        if (cl != null && cl > 0) {
            if (cl > MAX_BODY_SIZE) {
                throw IllegalStateException("Body too large: $cl")
            }
            return readFixedBody(input, cl.toInt())
        }
        return null
    }

    private fun readFixedBody(input: InputStream, length: Int): ByteArray {
        val buf = ByteArray(length)
        var total = 0
        while (total < length) {
            val r = input.read(buf, total, length - total)
            if (r == -1) break
            total += r
        }
        return if (total == length) buf else buf.copyOf(total)
    }

    private fun readChunkedBody(input: InputStream): ByteArray {
        val out = ByteArrayOutputStream()
        while (true) {
            val sizeLine = readLine(input) ?: break
            val size = sizeLine.substringBefore(';').trim().toIntOrNull(16) ?: break
            if (size == 0) {
                while (true) {
                    val trailer = readLine(input) ?: break
                    if (trailer.isEmpty()) break
                }
                break
            }
            val data = readFixedBody(input, size)
            out.write(data)
            readLine(input)
        }
        return out.toByteArray()
    }
}
