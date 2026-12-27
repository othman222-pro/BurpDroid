package com.burpdroid.core.network.http

import java.io.ByteArrayOutputStream
import java.io.OutputStream

object HttpSerializer {
    private const val CRLF = "\r\n"

    fun serializeRequest(request: HttpRequest): ByteArray {
        val out = ByteArrayOutputStream()
        writeRequest(out, request)
        return out.toByteArray()
    }

    fun serializeResponse(response: HttpResponse): ByteArray {
        val out = ByteArrayOutputStream()
        writeResponse(out, response)
        return out.toByteArray()
    }

    fun writeRequest(out: OutputStream, request: HttpRequest) {
        val sb = StringBuilder()
        sb.append(request.method.name).append(' ')
            .append(request.target).append(' ')
            .append(request.version.label).append(CRLF)
        for ((name, value) in request.headers.all()) {
            sb.append(name).append(": ").append(value).append(CRLF)
        }
        sb.append(CRLF)
        out.write(sb.toString().toByteArray(Charsets.ISO_8859_1))
        request.body?.let { out.write(it) }
        out.flush()
    }

    fun writeResponse(out: OutputStream, response: HttpResponse) {
        val sb = StringBuilder()
        sb.append(response.version.label).append(' ')
            .append(response.statusCode).append(' ')
            .append(response.reasonPhrase).append(CRLF)
        for ((name, value) in response.headers.all()) {
            sb.append(name).append(": ").append(value).append(CRLF)
        }
        sb.append(CRLF)
        out.write(sb.toString().toByteArray(Charsets.ISO_8859_1))
        response.body?.let { out.write(it) }
        out.flush()
    }
}
