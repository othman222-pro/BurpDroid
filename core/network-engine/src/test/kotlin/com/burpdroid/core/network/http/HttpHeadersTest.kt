package com.burpdroid.core.network.http

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HttpHeadersTest {

    @Test
    fun addAndGet() {
        val h = HttpHeaders.empty()
        h.add("X-Test", "value")
        assertEquals("value", h.get("X-Test"))
    }

    @Test
    fun caseInsensitiveGet() {
        val h = HttpHeaders.empty()
        h.add("Content-Type", "text/html")
        assertEquals("text/html", h.get("content-type"))
    }

    @Test
    fun setOverridesExisting() {
        val h = HttpHeaders.empty()
        h.add("X-Test", "old")
        h.set("X-Test", "new")
        assertEquals("new", h.get("X-Test"))
        assertEquals(1, h.getAll("X-Test").size)
    }

    @Test
    fun removeDeletes() {
        val h = HttpHeaders.empty()
        h.add("X-Test", "value")
        h.remove("X-Test")
        assertFalse(h.contains("X-Test"))
    }

    @Test
    fun copyIndependent() {
        val h1 = HttpHeaders.empty().apply { add("X-A", "1") }
        val h2 = h1.copy().apply { add("X-B", "2") }
        assertTrue(h1.contains("X-A"))
        assertFalse(h1.contains("X-B"))
        assertTrue(h2.contains("X-A"))
        assertTrue(h2.contains("X-B"))
    }
}
