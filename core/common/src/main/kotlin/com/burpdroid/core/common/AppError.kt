package com.burpdroid.core.common

sealed class AppError(
    override val message: String,
    override val cause: Throwable? = null
) : Throwable(message, cause) {
    class Network(message: String, cause: Throwable? = null) : AppError(message, cause)
    class Database(message: String, cause: Throwable? = null) : AppError(message, cause)
    class ProxyError(message: String, cause: Throwable? = null) : AppError(message, cause)
    class SecurityError(message: String, cause: Throwable? = null) : AppError(message, cause)
    class ParseError(message: String, cause: Throwable? = null) : AppError(message, cause)
    class ScopeViolation(message: String) : AppError(message)
    class Unknown(message: String, cause: Throwable? = null) : AppError(message, cause)
}
