package com.burpdroid.core.network.http

import com.burpdroid.core.common.AppResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HttpParserTest {

    @Test
    fun parseSimpleGet() {
        val raw = "GET /test HTTP/1.1\r\nHost: example.com\r\nAccept: */*\r\n\r\n"
        val result = HttpParser.parseRequest(raw.byteInputStream())
        assertTrue(result is AppResult.Success)
        val req = (result as AppResult.Success).data
        assertEquals(HttpMethod.GET, req.method)
        assertEquals("/test", req.target)
        assertEquals("example.com", req.host)
    }

    @Test
    fun parsePostWithBody() {
        val body = "hello=world"
        val raw = "POST /api HTTP/1.1\r\nHost: example.com\r\nContent-Length: ${body.length}\r\n\r\n$body"
        val result = HttpParser.parseRequest(raw.byteInputStream())
        assertTrue(result is AppResult.Success)
        val req = (result as AppResult.Success).data
        assertEquals(HttpMethod.POST, req.method)
        assertEquals("hello=world", req.bodyAsString())
    }

    @Test
    fun parseResponse() {
        val raw = "HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nContent-Length: 5\r\n\r\nhello"
        val result = HttpParser.parseResponse(raw.byteInputStream())
        assertTrue(result is AppResult.Success)
        val resp = (result as AppResult.Success).data
        assertEquals(200, resp.statusCode)
        assertEquals("hello", resp.bodyAsString())
    }

    @Test
    fun parseMalformedReturnsFailure() {
        val result = HttpParser.parseRequest("garbage".byteInputStream())
        assertTrue(result is AppResult.Failure)
    }
}
