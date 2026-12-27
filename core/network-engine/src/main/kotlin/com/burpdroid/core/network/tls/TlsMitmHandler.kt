package com.burpdroid.core.network.tls

import com.burpdroid.core.common.BurpLogger
import java.net.Socket
import java.security.KeyPair
import java.security.KeyStore
import java.security.cert.X509Certificate
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Builds SSL contexts for MITM:
 *  - serverContext: presents a fake host cert to the client
 *  - clientContext: trusts everything (we are MITM, we see everything anyway)
 */
object TlsMitmHandler {

    private const val PASSWORD = "burpdroid"

    fun createServerSslContext(
        hostKeyPair: KeyPair,
        hostCert: X509Certificate,
        caCert: X509Certificate
    ): SSLContext? {
        return try {
            val ks = KeyStore.getInstance("PKCS12")
            ks.load(null, null)
            ks.setKeyEntry(
                "host",
                hostKeyPair.private,
                PASSWORD.toCharArray(),
                arrayOf(hostCert, caCert)
            )

            val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
            kmf.init(ks, PASSWORD.toCharArray())

            val ctx = SSLContext.getInstance("TLS")
            ctx.init(kmf.keyManagers, null, null)
            ctx
        } catch (e: Exception) {
            BurpLogger.e("Server SSLContext create failed", e)
            null
        }
    }

    fun createClientSslContext(): SSLContext? {
        return try {
            val trustAll = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<X509Certificate>?, authType: String?) {}
                override fun checkServerTrusted(chain: Array<X509Certificate>?, authType: String?) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            })
            val ctx = SSLContext.getInstance("TLS")
            ctx.init(null, trustAll, null)
            ctx
        } catch (e: Exception) {
            BurpLogger.e("Client SSLContext create failed", e)
            null
        }
    }

    fun wrapAsServer(
        socket: Socket,
        sslContext: SSLContext,
        host: String,
        timeoutMs: Int = 30_000
    ): SSLSocket? {
        return try {
            val factory = sslContext.socketFactory
            val ssl = factory.createSocket(socket, host, socket.port, true) as SSLSocket
            ssl.useClientMode = false
            ssl.soTimeout = timeoutMs
            ssl.startHandshake()
            ssl
        } catch (e: Exception) {
            BurpLogger.e("wrapAsServer failed for $host: ${e.message}", e)
            null
        }
    }

    fun wrapAsClient(
        socket: Socket,
        sslContext: SSLContext,
        host: String,
        port: Int,
        timeoutMs: Int = 30_000
    ): SSLSocket? {
        return try {
            val factory = sslContext.socketFactory
            val ssl = factory.createSocket(socket, host, port, true) as SSLSocket
            ssl.useClientMode = true
            ssl.soTimeout = timeoutMs
            ssl.startHandshake()
            ssl
        } catch (e: Exception) {
            BurpLogger.e("wrapAsClient failed for $host:$port: ${e.message}", e)
            null
        }
    }
}
