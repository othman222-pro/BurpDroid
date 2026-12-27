package com.burpdroid.core.network.tls

import android.content.Context
import com.burpdroid.core.common.BurpLogger
import java.io.File
import java.security.KeyPair
import java.security.KeyStore
import java.security.PrivateKey
import java.security.cert.X509Certificate

class KeyStoreManager(private val context: Context) {

    private val caDir: File
        get() = File(context.filesDir, "ca").apply { mkdirs() }

    private val caKeyStoreFile: File
        get() = File(caDir, "ca.p12")

    private val caPassword = "burpdroid".toCharArray()

    fun loadOrCreateCa(config: TlsConfig): Triple<KeyPair, X509Certificate, CertificateInfo>? {
        return try {
            if (caKeyStoreFile.exists()) {
                loadCa() ?: createCa(config)
            } else {
                createCa(config)
            }
        } catch (e: Exception) {
            BurpLogger.e("CA load/create failed", e)
            null
        }
    }

    private fun loadCa(): Triple<KeyPair, X509Certificate, CertificateInfo>? {
        return try {
            val ks = KeyStore.getInstance("PKCS12")
            caKeyStoreFile.inputStream().use { ks.load(it, caPassword) }

            val alias = ks.aliases().asSequence().firstOrNull() ?: return null
            val key = ks.getKey(alias, caPassword) as? PrivateKey ?: return null
            val cert = ks.getCertificate(alias) as? X509Certificate ?: return null

            val pubKey = cert.publicKey
            val kp = KeyPair(pubKey, key)
            val pem = CaPemExporter.export(cert)
            val info = CertificateInfo.from(cert, pem)
            Triple(kp, cert, info)
        } catch (e: Exception) {
            BurpLogger.e("CA load failed: ${e.message}", e)
            null
        }
    }

    private fun createCa(config: TlsConfig): Triple<KeyPair, X509Certificate, CertificateInfo> {
        val kp = CertificateAuthority.generateCaKeyPair(config.keySize)
        val cert = CertificateAuthority.generateCaCertificate(kp, config)
        val pem = CaPemExporter.export(cert)

        // Persist to PKCS12 file
        try {
            val ks = KeyStore.getInstance("PKCS12")
            ks.load(null, caPassword)
            ks.setKeyEntry("burpdroid-ca", kp.private, caPassword, arrayOf(cert))
            caKeyStoreFile.outputStream().use { ks.store(it, caPassword) }
        } catch (e: Exception) {
            BurpLogger.e("CA persist failed: ${e.message}", e)
        }

        File(caDir, "ca.pem").writeText(pem)
        val info = CertificateInfo.from(cert, pem)
        BurpLogger.i("Created new CA: ${info.subject}")
        return Triple(kp, cert, info)
    }

    fun caCertFile(): File = File(caDir, "ca.pem")
}
