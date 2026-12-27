package com.burpdroid.feature.scanner

import com.burpdroid.feature.scanner.active.OpenRedirectCheck
import com.burpdroid.feature.scanner.active.PathTraversalCheck
import com.burpdroid.feature.scanner.active.SqlInjectionCheck
import com.burpdroid.feature.scanner.active.SsrfCheck
import com.burpdroid.feature.scanner.active.XssCheck
import com.burpdroid.feature.scanner.passive.HeadersCheck
import com.burpdroid.feature.scanner.passive.InfoDisclosureCheck
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScannerEngine @Inject constructor(
    private val client: ScannerHttpClient
) {

    suspend fun runPassive(request: ScanRequest): List<Finding> {
        val response = client.send(
            method = "GET",
            host = request.host,
            port = request.port,
            isHttps = request.isHttps,
            path = request.path
        ) ?: return emptyList()

        val findings = mutableListOf<Finding>()
        findings.addAll(HeadersCheck.check(request, response))
        findings.addAll(InfoDisclosureCheck.check(request, response))
        return findings
    }

    suspend fun runActive(request: ScanRequest, parameters: List<String>): List<Finding> {
        val findings = mutableListOf<Finding>()
        for (param in parameters) {
            findings.addAll(XssCheck.scan(request, client, param))
            findings.addAll(SqlInjectionCheck.scan(request, client, param, "1"))
            findings.addAll(PathTraversalCheck.scan(request, client, param))
            findings.addAll(OpenRedirectCheck.scan(request, client, param))
            findings.addAll(SsrfCheck.scan(request, client, param))
        }
        return findings
    }
}
