package com.burpdroid.core.network.tls

import android.util.Base64
import java.security.cert.X509Certificate

object CaPemExporter {
    fun export(cert: X509Certificate): String {
        val encoded = Base64.encodeToString(cert.encoded, Base64.NO_WRAP)
        val sb = StringBuilder()
        sb.append("-----BEGIN CERTIFICATE-----\n")
        var i = 0
        while (i < encoded.length) {
            val end = minOf(i + 64, encoded.length)
            sb.append(encoded, i, end).append('\n')
            i = end
        }
        sb.append("-----END CERTIFICATE-----\n")
        return sb.toString()
    }
}
