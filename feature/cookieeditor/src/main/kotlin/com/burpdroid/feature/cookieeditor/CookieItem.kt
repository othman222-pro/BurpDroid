package com.burpdroid.feature.cookieeditor

data class CookieItem(
    val name: String,
    val value: String,
    val domain: String,
    val path: String = "/",
    val secure: Boolean = false,
    val httpOnly: Boolean = false,
    val sameSite: String? = null
)
