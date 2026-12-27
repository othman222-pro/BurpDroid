package com.burpdroid.feature.scanner.passive

import com.burpdroid.core.network.http.HttpResponse
import com.burpdroid.feature.scanner.CheckType
import com.burpdroid.feature.scanner.Finding
import com.burpdroid.feature.scanner.ScanRequest
import com.burpdroid.feature.scanner.Severity
import java.util.UUID

object InfoDisclosureCheck {

    private data class Signature(
        val name: String,
        val pattern: Regex,
        val severity: Severity,
        val recommendation: String
    )

    private val signatures = listOf(
        Signature(
            "Stack trace disclosed",
            Regex("(java\\.lang\\.[A-Za-z]+Exception|System\\.NullReferenceException|Fatal error:.*on line \\d+)"),
            Severity.MEDIUM,
            "Suppress detailed error pages in production."
        ),
        Signature(
            "SQL error message disclosed",
            Regex("(SQL syntax.*MySQL|Warning.*mysql_|PostgreSQL.*ERROR|ORA-\\d{5}|SQLite.*error)"),
            Severity.HIGH,
            "Use parameterized queries and hide DB errors."
        ),
        Signature(
            "Private key material exposed",
            Regex("-----BEGIN (RSA |DSA |EC )?PRIVATE KEY-----"),
            Severity.CRITICAL,
            "Immediately remove leaked private keys and rotate them."
        ),
        Signature(
            "Directory listing enabled",
            Regex("Index of /.*</title>"),
            Severity.LOW,
            "Disable directory indexing on the web server."
        ),
        Signature(
            "AWS access key exposed",
            Regex("AKIA[0-9A-Z]{16}"),
            Severity.CRITICAL,
            "Remove exposed AWS keys and rotate immediately."
        ),
        Signature(
            "JWT token in response",
            Regex("eyJ[A-Za-z0-9_-]+\\.eyJ[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+"),
            Severity.INFO,
            "Ensure JWTs are not leaked in untrusted responses."
        )
    )

    fun check(request: ScanRequest, response: HttpResponse): List<Finding> {
        val body = response.bodyAsString()
        if (body.isEmpty()) return emptyList()

        val findings = mutableListOf<Finding>()
        signatures.forEach { sig ->
            val match = sig.pattern.find(body)
            if (match != null) {
                findings.add(
                    Finding(
                        id = UUID.randomUUID().toString(),
                        title = sig.name,
                        description = "Response body matched pattern for '${sig.name}'.",
                        severity = sig.severity,
                        type = CheckType.PASSIVE,
                        url = request.url,
                        evidence = match.value.take(120),
                        recommendation = sig.recommendation
                    )
                )
            }
        }
        return findings
    }
}
