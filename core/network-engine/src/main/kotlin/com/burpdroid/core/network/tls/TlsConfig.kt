package com.burpdroid.core.network.tls

data class TlsConfig(
    val caCommonName: String = "BurpDroid Root CA",
    val caOrganization: String = "BurpDroid",
    val caCountry: String = "XX",
    val keySize: Int = 2048,
    val caValidityDays: Int = 3650,
    val hostValidityDays: Int = 365
)
