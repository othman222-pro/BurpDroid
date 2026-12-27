package com.burpdroid.core.network.proxy

sealed interface ProxyEngineState {
    data object Stopped : ProxyEngineState
    data object Starting : ProxyEngineState
    data class Running(val port: Int) : ProxyEngineState
    data class Error(val message: String) : ProxyEngineState
}
