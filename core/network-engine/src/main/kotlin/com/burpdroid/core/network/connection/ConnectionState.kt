package com.burpdroid.core.network.connection

enum class ConnectionState {
    NEW,
    CONNECTING,
    ESTABLISHED,
    TUNNELING,
    CLOSING,
    CLOSED,
    ERROR
}
