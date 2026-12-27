package com.burpdroid.feature.scanner.active

import com.burpdroid.feature.scanner.CheckType
import com.burpdroid.feature.scanner.Finding
import com.burpdroid.feature.scanner.ScanRequest
import com.burpdroid.feature.scanner.ScannerHttpClient
import com.burpdroid.feature.scanner.Severity
import java.util.UUID

object OpenRedirectCheck {

    private val testDestination = "https://burpdroid.invalid.test"
    private val redirectParams = listOf("redirect", "url", "next", "return", "returnUrl", "goto", "target")

    suspend fun scan(
        request: ScanRequest,
        client: ScannerHttpClient,
        parameter: String
    ): List<Finding> {
        if (parameter !in redirectParams) return emptyList()

        val findings = mutableListOf<Finding>()
        val encoded = java.net.URLEncoder.encode(testDestination, "UTF-8")
        val testPath = request.path + "?$parameter=$encoded"

        val response = client.send(
            method = "GET",
            host = request.host,
            port = request.port,
            isHttps = request.isHttps,
            path = testPath
        ) ?: return emptyList()

        val location = response.headers.get("Location")
        if (location != null && location.contains("burpdroid.invalid.test")) {
            findings.add(
                Finding(
                    id = UUID.randomUUID().toString(),
                    title = "Possible Open Redirect in parameter '$parameter'",
                    description = "Server responded with redirect to attacker-controlled URL.",
                    severity = Severity.MEDIUM,
                    type = CheckType.ACTIVE,
                    url = request.url,
                    evidence = "Location: $location",
                    recommendation = "Validate redirect targets against a whitelist. Reject external URLs."
                )
            )
        }
        return findings
    }
}
