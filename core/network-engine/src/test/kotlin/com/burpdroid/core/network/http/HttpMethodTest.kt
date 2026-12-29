package com.burpdroid.core.network.http

import org.junit.Assert.assertEquals
import org.junit.Test

class HttpMethodTest {

    @Test
    fun parseGet() {
        assertEquals(HttpMethod.GET, HttpMethod.parse("GET"))
    }

    @Test
    fun parsePostCaseInsensitive() {
        assertEquals(HttpMethod.POST, HttpMethod.parse("post"))
    }

    @Test
    fun parseUnknownReturnsUnknown() {
        assertEquals(HttpMethod.UNKNOWN, HttpMethod.parse("FOOBAR"))
    }
}
