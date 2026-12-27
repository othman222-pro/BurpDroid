package com.burpdroid.core.network.intercept

sealed interface InterceptAction {
    data object Forward : InterceptAction
    data object Drop : InterceptAction
    data class Modified(val modified: Any) : InterceptAction
}
