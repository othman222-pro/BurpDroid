package com.burpdroid.core.network.intercept

import com.burpdroid.core.network.http.HttpRequest
import com.burpdroid.core.network.http.HttpResponse

object InterceptRuleMatcher {

    fun matches(rule: InterceptRule, request: HttpRequest): Boolean {
        if (!rule.enabled) return false
        if (rule.direction != InterceptDirection.REQUEST) return false

        rule.hostPattern?.let { pattern ->
            if (request.host.isEmpty()) return false
            if (!request.host.contains(pattern, ignoreCase = true)) return false
        }
        rule.urlPattern?.let { pattern ->
            if (!request.target.contains(pattern, ignoreCase = true)) return false
        }
        rule.methodFilter?.let { m ->
            if (request.method.name != m.uppercase()) return false
        }
        rule.contentTypeFilter?.let { ct ->
            val reqCt = request.contentType ?: return false
            if (!reqCt.contains(ct, ignoreCase = true)) return false
        }
        return true
    }

    fun matches(rule: InterceptRule, response: HttpResponse): Boolean {
        if (!rule.enabled) return false
        if (rule.direction != InterceptDirection.RESPONSE) return false

        rule.statusCodeFilter?.let { code ->
            if (response.statusCode != code) return false
        }
        rule.contentTypeFilter?.let { ct ->
            val respCt = response.contentType ?: return false
            if (!respCt.contains(ct, ignoreCase = true)) return false
        }
        return true
    }
}
