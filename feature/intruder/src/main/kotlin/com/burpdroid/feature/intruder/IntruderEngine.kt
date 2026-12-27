package com.burpdroid.feature.intruder

import com.burpdroid.core.common.AppResult
import com.burpdroid.core.network.connection.UpstreamConnection
import com.burpdroid.core.network.http.HttpParser
import com.burpdroid.core.network.http.HttpSerializer
import com.burpdroid.core.network.proxy.SslUpstreamConnection
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IntruderEngine @Inject constructor() {

    private val marker = "\u00A7"

    fun countPositions(template: String): Int {
        return template.count { it.toString() == marker } / 2
    }

    fun generateRequestTexts(
        template: String,
        attackType: AttackType,
        payloads: List<String>
    ): List<PayloadSubstitution> {
        val positions = findPositions(template)
        if (positions.isEmpty() || payloads.isEmpty()) return emptyList()

        val results = mutableListOf<PayloadSubstitution>()
        var idx = 0

        when (attackType) {
            AttackType.SNIPER -> {
                for (pIdx in positions.indices) {
                    for (payload in payloads) {
                        val used = mutableMapOf<Int, String>()
                        used[pIdx] = payload
                        val text = substitute(template, positions, used)
                        results.add(PayloadSubstitution(idx++, used, text))
                    }
                }
            }
            AttackType.BATTERING_RAM -> {
                for (payload in payloads) {
                    val used = mutableMapOf<Int, String>()
                    positions.indices.forEach { used[it] = payload }
                    val text = substitute(template, positions, used)
                    results.add(PayloadSubstitution(idx++, used, text))
                }
            }
        }
        return results
    }

    private fun findPositions(template: String): List<Pair<Int, Int>> {
        val positions = mutableListOf<Pair<Int, Int>>()
        var start = -1
        for (i in template.indices) {
            if (template[i].toString() == marker) {
                if (start == -1) {
                    start = i
                } else {
                    positions.add(start to i)
                    start = -1
                }
            }
        }
        return positions
    }

    private fun substitute(
        template: String,
        positions: List<Pair<Int, Int>>,
        values: Map<Int, String>
    ): String {
        val sb = StringBuilder()
        var cursor = 0
        for ((idx, pos) in positions.withIndex()) {
            val (start, end) = pos
            sb.append(template, cursor, start)
            sb.append(values[idx] ?: "")
            cursor = end + 1
        }
        sb.append(template, cursor, template.length)
        return sb.toString()
    }

    suspend fun sendRequest(
        requestText: String,
        host: String,
        port: Int,
        isHttps: Boolean
    ): RawHttpResult {
        val startedAt = System.currentTimeMillis()
        return try {
            val parsed = HttpParser.parseRequest(requestText.byteInputStream())
            if (parsed is AppResult.Failure) {
                return RawHttpResult(null, 0, 0, "Parse error: ${parsed.error.message}")
            }
            val req = (parsed as AppResult.Success).data

            val inStream: java.io.InputStream
            val outStream: java.io.OutputStream
            val closer: () -> Unit

            if (isHttps) {
                val conn = SslUpstreamConnection(host, port, 15_000, 30_000)
                conn.connect()
                inStream = conn.inputStream()
                outStream = conn.outputStream()
                closer = { conn.close() }
            } else {
                val conn = UpstreamConnection(host, port, 15_000, 30_000)
                conn.connect()
                inStream = conn.inputStream()
                outStream = conn.outputStream()
                closer = { conn.close() }
            }

            try {
                HttpSerializer.writeRequest(outStream, req)
                val resp = HttpParser.parseResponse(inStream)
                val durationMs = System.currentTimeMillis() - startedAt
                when (resp) {
                    is AppResult.Success -> {
                        val r = resp.data
                        RawHttpResult(r.statusCode, r.body?.size ?: 0, durationMs, null)
                    }
                    is AppResult.Failure -> {
                        RawHttpResult(null, 0, durationMs, resp.error.message)
                    }
                }
            } finally {
                closer()
            }
        } catch (e: Exception) {
            RawHttpResult(null, 0, System.currentTimeMillis() - startedAt, e.message ?: "Unknown error")
        }
    }
}
