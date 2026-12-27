package com.burpdroid.feature.scanner.passive

import com.burpdroid.core.network.http.HttpResponse
import com.burpdroid.feature.scanner.CheckType
import com.burpdroid.feature.scanner.Finding
import com.burpdroid.feature.scanner.ScanRequest
import com.burpdroid.feature.scanner.Severity
import java.util.UUID

object HeadersCheck {

    private val requiredHeaders = mapOf(
        "Strict-Transport-Security" to Severity.MEDIUM,
        "Content-Security-Policy" to Severity.MEDIUM,
        "X-Content-Type-Options" to Severity.LOW,
        "X-Frame-Options" to Severity.LOW,
        "Referrer-Policy" to Severity.LOW
    )

    fun check(request: ScanRequest, response: HttpResponse): List<Finding> {
        val findings = mutableListOf<Finding>()

        // Missing security headers
        requiredHeaders.forEach { (header, severity) ->
            if (!response.headers.contains(header)) {
                findings.add(
                    Finding(
                        id = UUID.randomUUID().toString(),
                        title = "Missing security header: $header",
                        description = "The server did not set the $header header, which helps mitigate common client-side attacks.",
                        severity = severity,
                        type = CheckType.PASSIVE,
                        url = request.url,
                        evidence = "Header $header not present in response",
                        recommendation = "Add the $header header to server responses."
                    )
                )
            }
        }

        // Server version disclosure
        response.headers.get("Server")?.let { server ->
            if (server.matches(Regex(".*\\d+\\.\\d+.*"))) {
                findings.add(
                    Finding(
                        id = UUID.randomUUID().toString(),
                        title = "Server version disclosed",
                        description = "The Server header exposes software version information.",
                        severity = Severity.LOW,
                        type = CheckType.PASSIVE,
                        url = request.url,
                        evidence = "Server: $server",
                        recommendation = "Remove or genericize the Server header."
                    )
                )
            }
        }

        // X-Powered-By disclosure
        response.headers.get("X-Powered-By")?.let { powered ->
            findings.add(
                Finding(
                    id = UUID.randomUUID().toString(),
                    title = "X-Powered-By header discloses technology stack",
                    description = "The X-Powered-By header reveals backend technology.",
                    severity = Severity.LOW,
                    type = CheckType.PASSIVE,
                    url = request.url,
                    evidence = "X-Powered-By: $powered",
                    recommendation = "Remove the X-Powered-By header."
                )
            )
        }

        return findings
    }
}
