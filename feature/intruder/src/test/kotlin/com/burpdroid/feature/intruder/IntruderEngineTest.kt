package com.burpdroid.feature.intruder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IntruderEngineTest {

    private val engine = IntruderEngine()

    @Test
    fun countPositionsNoMarkers() {
        assertEquals(0, engine.countPositions("GET / HTTP/1.1"))
    }

    @Test
    fun countPositionsTwo() {
        assertEquals(2, engine.countPositions("GET /§x§/§y§ HTTP/1.1"))
    }

    @Test
    fun generateSniperPayloads() {
        val template = "GET /?id=§1§ HTTP/1.1"
        val payloads = listOf("a", "b", "c")
        val subs = engine.generateRequestTexts(template, AttackType.SNIPER, payloads)
        assertEquals(3, subs.size)
        assertTrue(subs[0].requestText.contains("id=a"))
        assertTrue(subs[1].requestText.contains("id=b"))
        assertTrue(subs[2].requestText.contains("id=c"))
    }

    @Test
    fun generateBatteringRamPayloads() {
        val template = "GET /?a=§1§&b=§2§ HTTP/1.1"
        val payloads = listOf("x", "y")
        val subs = engine.generateRequestTexts(template, AttackType.BATTERING_RAM, payloads)
        assertEquals(2, subs.size)
        assertTrue(subs[0].requestText.contains("a=x&b=x"))
        assertTrue(subs[1].requestText.contains("a=y&b=y"))
    }
}
