package com.burpdroid.core.network.intercept

import com.burpdroid.core.network.http.HttpRequest
import com.burpdroid.core.network.http.HttpResponse
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InterceptManager @Inject constructor() {

    private val _rules = MutableStateFlow<List<InterceptRule>>(emptyList())
    val rules: StateFlow<List<InterceptRule>> = _rules

    private val _pendingRequests = MutableStateFlow<List<InterceptedRequest>>(emptyList())
    val pendingRequests: StateFlow<List<InterceptedRequest>> = _pendingRequests

    private val _pendingResponses = MutableStateFlow<List<InterceptedResponse>>(emptyList())
    val pendingResponses: StateFlow<List<InterceptedResponse>> = _pendingResponses

    @Volatile private var enabled: Boolean = false
    @Volatile private var interceptAll: Boolean = false

    private val requestDecisions = mutableMapOf<String, CompletableDeferred<HttpRequest?>>()
    private val responseDecisions = mutableMapOf<String, CompletableDeferred<HttpResponse?>>()

    fun setEnabled(value: Boolean) { enabled = value }
    fun isEnabled(): Boolean = enabled

    fun setInterceptAll(value: Boolean) { interceptAll = value }
    fun isInterceptAll(): Boolean = interceptAll

    fun setRules(newRules: List<InterceptRule>) {
        _rules.value = newRules.sortedByDescending { it.priority }
    }

    fun shouldIntercept(request: HttpRequest): Boolean {
        if (!enabled) return false
        if (interceptAll) return true
        return _rules.value.any { InterceptRuleMatcher.matches(it, request) }
    }

    fun shouldIntercept(response: HttpResponse): Boolean {
        if (!enabled) return false
        if (interceptAll) return true
        return _rules.value.any { InterceptRuleMatcher.matches(it, response) }
    }

    suspend fun pauseRequest(request: HttpRequest): HttpRequest? {
        val wrapped = InterceptedRequest(original = request)
        val deferred = CompletableDeferred<HttpRequest?>()
        requestDecisions[wrapped.id] = deferred
        _pendingRequests.update { it + wrapped }
        return try {
            deferred.await()
        } finally {
            _pendingRequests.update { list -> list.filter { it.id != wrapped.id } }
            requestDecisions.remove(wrapped.id)
        }
    }

    suspend fun pauseResponse(response: HttpResponse): HttpResponse? {
        val wrapped = InterceptedResponse(original = response)
        val deferred = CompletableDeferred<HttpResponse?>()
        responseDecisions[wrapped.id] = deferred
        _pendingResponses.update { it + wrapped }
        return try {
            deferred.await()
        } finally {
            _pendingResponses.update { list -> list.filter { it.id != wrapped.id } }
            responseDecisions.remove(wrapped.id)
        }
    }

    fun resolveRequest(id: String, modified: HttpRequest?) {
        requestDecisions[id]?.complete(modified)
    }

    fun resolveResponse(id: String, modified: HttpResponse?) {
        responseDecisions[id]?.complete(modified)
    }
}
