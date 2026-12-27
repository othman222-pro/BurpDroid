package com.burpdroid.feature.intercept

import com.burpdroid.core.network.intercept.InterceptedRequest
import com.burpdroid.core.network.intercept.InterceptedResponse

data class InterceptUiState(
    val enabled: Boolean = false,
    val pendingRequests: List<InterceptedRequest> = emptyList(),
    val pendingResponses: List<InterceptedResponse> = emptyList()
) {
    val totalPending: Int get() = pendingRequests.size + pendingResponses.size
}
