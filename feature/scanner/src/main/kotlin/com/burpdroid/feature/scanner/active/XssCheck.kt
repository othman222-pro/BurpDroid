package com.burpdroid.feature.scanner.active

import com.burpdroid.feature.scanner.CheckType
import com.burpdroid.feature.scanner.Finding
import com.burpdroid.feature.scanner.ScanRequest
import com.burpdroid.feature.scanner.ScannerHttpClient
import com.burpdroid.feature.scanner.Severity
import java.util.UUID

object XssCheck {

    private val marker = "bd7x9z"

    suspend fun scan(
        request: ScanRequest,
        client: ScannerHttpClient,
        parameter: String
    ): List<Finding> {
        val findings = mutableListOf<Finding>()
        val payload = "<$marker>"

        val testPath = request.path + "?$parameter=${java.net.URLEncoder.encode(payload, "UTF-8")}"
        val response = client.send(
            method = "GET",
            host = request.host,
            port = request.port,
            isHttps = request.isHttps,
            path = testPath
        ) ?: return emptyList()

        val body = response.bodyAsString()
        if (body.contains(payload)) {
            findings.add(
                Finding(
                    id = UUID.randomUUID().toString(),
                    title = "Possible Reflected XSS in parameter '$parameter'",
                    description = "The parameter value was reflected unencoded in the response body.",
                    severity = Severity.HIGH,
                    type = CheckType.ACTIVE,
                    url = request.url,
                    evidence = "Payload: $payload\nReflected in: ${body.substringAround(payload, 80)}",
                    recommendation = "Encode output based on context. Verify content-type and CSP."
                )
            )
        }
        return findings
    }

    private fun String.substringAround(sub: String, radius: Int): String {
        val idx = indexOf(sub)
        if (idx < 0) return sub
        val start = (idx - radius).coerceAtLeast(0)
        val end = (idx + sub.length + radius).coerceAtMost(length)
        return substring(start, end)
    }
}
