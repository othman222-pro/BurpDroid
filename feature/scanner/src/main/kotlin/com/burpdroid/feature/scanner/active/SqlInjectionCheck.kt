package com.burpdroid.feature.scanner.active

import com.burpdroid.feature.scanner.CheckType
import com.burpdroid.feature.scanner.Finding
import com.burpdroid.feature.scanner.ScanRequest
import com.burpdroid.feature.scanner.ScannerHttpClient
import com.burpdroid.feature.scanner.Severity
import java.util.UUID

object SqlInjectionCheck {

    private val payloads = listOf(
        "'" to Regex("(SQL syntax|mysql_fetch|You have an error in your SQL|unclosed quotation|ORA-|PostgreSQL.*ERROR|SQLite)"),
        "' OR '1'='1" to Regex("(SQL syntax|mysql_|ORA-|PostgreSQL.*ERROR)"),
        "1'" to Regex("(SQL syntax|mysql_|ORA-|unclosed quotation)")
    )

    suspend fun scan(
        request: ScanRequest,
        client: ScannerHttpClient,
        parameter: String,
        parameterValue: String
    ): List<Finding> {
        val findings = mutableListOf<Finding>()

        // Baseline
        val baseline = client.send(
            method = "GET",
            host = request.host,
            port = request.port,
            isHttps = request.isHttps,
            path = request.path
        ) ?: return emptyList()

        val baselineBody = baseline.bodyAsString()

        // Send payloads
        for ((payload, errorPattern) in payloads) {
            val testPath = request.path + buildQuery(parameter, parameterValue + payload)
            val response = client.send(
                method = "GET",
                host = request.host,
                port = request.port,
                isHttps = request.isHttps,
                path = testPath
            ) ?: continue

            val body = response.bodyAsString()
            val errorMatch = errorPattern.find(body)

            if (errorMatch != null && !errorPattern.containsMatchIn(baselineBody)) {
                findings.add(
                    Finding(
                        id = UUID.randomUUID().toString(),
                        title = "Possible SQL Injection in parameter '$parameter'",
                        description = "Sending $payload triggered a database error signature different from baseline.",
                        severity = Severity.HIGH,
                        type = CheckType.ACTIVE,
                        url = request.url,
                        evidence = "Payload: $payload\nError snippet: ${errorMatch.value.take(120)}",
                        recommendation = "Use parameterized queries. Test manually to confirm (may be false positive)."
                    )
                )
                break
            }
        }
        return findings
    }

    private fun buildQuery(parameter: String, value: String): String {
        return "?$parameter=${java.net.URLEncoder.encode(value, "UTF-8")}"
    }
}
