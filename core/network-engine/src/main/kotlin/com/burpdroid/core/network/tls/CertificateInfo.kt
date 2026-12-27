package com.burpdroid.core.network.tls

import java.security.cert.X509Certificate

data class CertificateInfo(
    val subject: String,
    val issuer: String,
    val serialNumber: String,
    val notBefore: Long,
    val notAfter: Long,
    val isCa: Boolean,
    val pem: String
) {
    companion object {
        fun from(cert: X509Certificate, pem: String): CertificateInfo =
            CertificateInfo(
                subject = cert.subjectDN.name,
                issuer = cert.issuerDN.name,
                serialNumber = cert.serialNumber.toString(),
                notBefore = cert.notBefore.time,
                notAfter = cert.notAfter.time,
                isCa = cert.basicConstraints >= 0,
                pem = pem
            )
    }
}
