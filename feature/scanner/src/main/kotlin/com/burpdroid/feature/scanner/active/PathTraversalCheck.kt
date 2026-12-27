package com.burpdroid.feature.scanner.active

import com.burpdroid.feature.scanner.CheckType
import com.burpdroid.feature.scanner.Finding
import com.burpdroid.feature.scanner.ScanRequest
import com.burpdroid.feature.scanner.ScannerHttpClient
import com.burpdroid.feature.scanner.Severity
import java.util.UUID

object PathTraversalCheck {

    private val payloads = listOf(
        "../../../../etc/passwd",
        "..%2f..%2f..%2f..%2fetc%2fpasswd",
        "....//....//....//etc/passwd"
    )

    private val passwdSignature = Regex("root:[x*]:0:0:")

    suspend fun scan(
        request: ScanRequest,
        client: ScannerHttpClient,
        parameter: String
    ): List<Finding> {
        val findings = mutableListOf<Finding>()

        for (payload in payloads) {
            val testPath = request.path + "?$parameter=${java.net.URLEncoder.encode(payload, "UTF-8")}"
            val response = client.send(
                method = "GET",
                host = request.host,
                port = request.port,
                isHttps = request.isHttps,
                path = testPath
            ) ?: continue

            val body = response.bodyAsString()
            if (passwdSignature.containsMatchIn(body)) {
                findings.add(
                    Finding(
                        id = UUID.randomUUID().toString(),
                        title = "Path Traversal in parameter '$parameter'",
                        description = "The parameter allowed reading /etc/passwd.",
                        severity = Severity.CRITICAL,
                        type = CheckType.ACTIVE,
                        url = request.url,
                        evidence = "Payload: $payload\nResponse contains: ${passwdSignature.find(body)?.value}",
                        recommendation = "Sanitize file paths. Use whitelists. Never trust user-supplied paths."
                    )
                )
                break
            }
        }
        return findings
    }
}
