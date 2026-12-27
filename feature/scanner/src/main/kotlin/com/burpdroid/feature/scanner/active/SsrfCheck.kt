package com.burpdroid.feature.scanner.active

import com.burpdroid.feature.scanner.CheckType
import com.burpdroid.feature.scanner.Finding
import com.burpdroid.feature.scanner.ScanRequest
import com.burpdroid.feature.scanner.ScannerHttpClient
import com.burpdroid.feature.scanner.Severity
import java.util.UUID

object SsrfCheck {

    private val urlParams = listOf("url", "uri", "target", "dest", "destination", "callback", "webhook")
    private val testUrls = listOf(
        "http://127.0.0.1:80/",
        "http://169.254.169.254/latest/meta-data/"
    )

    suspend fun scan(
        request: ScanRequest,
        client: ScannerHttpClient,
        parameter: String
    ): List<Finding> {
        if (parameter !in urlParams) return emptyList()

        val findings = mutableListOf<Finding>()

        for (testUrl in testUrls) {
            val encoded = java.net.URLEncoder.encode(testUrl, "UTF-8")
            val testPath = request.path + "?$parameter=$encoded"

            val response = client.send(
                method = "GET",
                host = request.host,
                port = request.port,
                isHttps = request.isHttps,
                path = testPath
            ) ?: continue

            val body = response.bodyAsString()

            // Check if we got a cloud metadata-like response
            if (body.contains("ami-id") || body.contains("instance-id") ||
                body.contains("localhost", ignoreCase = true)) {
                findings.add(
                    Finding(
                        id = UUID.randomUUID().toString(),
                        title = "Possible SSRF in parameter '$parameter'",
                        description = "The parameter may have caused the server to fetch an internal URL.",
                        severity = Severity.CRITICAL,
                        type = CheckType.ACTIVE,
                        url = request.url,
                        evidence = "Payload: $testUrl\nSnippet: ${body.take(200)}",
                        recommendation = "Validate and whitelist URLs. Block access to internal IPs and metadata endpoints."
                    )
                )
                break
            }
        }
        return findings
    }
}
