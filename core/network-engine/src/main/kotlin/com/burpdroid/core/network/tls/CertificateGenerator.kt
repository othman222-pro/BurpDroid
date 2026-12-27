package com.burpdroid.core.network.tls

import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.asn1.x509.BasicConstraints
import org.bouncycastle.asn1.x509.Extension
import org.bouncycastle.asn1.x509.GeneralName
import org.bouncycastle.asn1.x509.GeneralNames
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.math.BigInteger
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.cert.X509Certificate
import java.util.Date

object CertificateGenerator {

    fun generateHostCertificate(
        host: String,
        caKeyPair: KeyPair,
        caCert: X509Certificate,
        validityDays: Int = 365
    ): Pair<KeyPair, X509Certificate> {
        val hostKeyPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }
            .generateKeyPair()

        val issuer = X500Name(caCert.subjectDN.name)
        val subject = X500Name("CN=$host")
        val serial = BigInteger.valueOf(System.currentTimeMillis())
        val notBefore = Date(System.currentTimeMillis() - 86_400_000L)
        val notAfter = Date(System.currentTimeMillis() + validityDays.toLong() * 86_400_000L)

        val builder = JcaX509v3CertificateBuilder(
            issuer, serial, notBefore, notAfter, subject, hostKeyPair.public
        )
        builder.addExtension(Extension.basicConstraints, true, BasicConstraints(false))

        val sans = GeneralNames(arrayOf(GeneralName(GeneralName.dNSName, host)))
        builder.addExtension(Extension.subjectAlternativeName, false, sans)

        val signer = JcaContentSignerBuilder("SHA256WithRSA").build(caKeyPair.private)
        val holder = builder.build(signer)
        val cert = JcaX509CertificateConverter().getCertificate(holder)

        return hostKeyPair to cert
    }
}
