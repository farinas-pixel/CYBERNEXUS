package com.cybernexus.ai.data.link.analyzer

import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.domain.link.model.DomainIntelligenceResult
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.URL
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Locale
import javax.net.ssl.HttpsURLConnection

/**
 * Safe domain intelligence querying DNS resolution and TLS certificate telemetry.
 */
class DomainIntelligenceAnalyzer(
    private val dnsResolver: ((host: String) -> List<String>)? = null,
    private val tlsCertProvider: ((host: String) -> TlsCertInfo?)? = null
) {
    data class TlsCertInfo(
        val isValid: Boolean,
        val issuer: String,
        val subject: String,
        val expiry: String,
        val isHostnameMismatch: Boolean
    )

    companion object {
        private const val TAG = "DomainIntelligence"
        private const val TLS_TIMEOUT_MS = 3500

        // Common multi-part public suffixes
        private val MULTI_PART_SUFFIXES = setOf(
            "co.uk", "org.uk", "gov.uk", "ac.uk", "com.au", "net.au",
            "co.nz", "co.jp", "co.in", "net.in", "org.in", "com.br"
        )
    }

    suspend fun analyze(normalizedUrl: NormalizedUrl): DomainIntelligenceResult = withContext(Dispatchers.IO) {
        val host = normalizedUrl.host
        val registrableDomain = extractRegistrableDomain(host)

        if (normalizedUrl.isPrivateOrLoopback) {
            return@withContext DomainIntelligenceResult(
                host = host,
                registrableDomain = registrableDomain,
                resolvedIps = listOf(host),
                isDnsResolved = true,
                isTlsValid = null,
                unverifiedReason = "Private/Intranet destination. External domain resolution skipped."
            )
        }

        // 1. DNS Resolution
        val (resolvedIps, isDnsResolved) = resolveDns(host)

        // SSRF Defense: If any resolved IP points to private or intranet network, abort TLS connection
        if (resolvedIps.any { UrlNormalizer.isPrivateOrLoopbackAddress(it) }) {
            return@withContext DomainIntelligenceResult(
                host = host,
                registrableDomain = registrableDomain,
                resolvedIps = resolvedIps,
                isDnsResolved = isDnsResolved,
                isTlsValid = null,
                unverifiedReason = "Hostname resolves to private/intranet IP destination. TLS handshake halted for SSRF defense."
            )
        }

        // 2. TLS Certificate Scrutiny (only attempted if scheme is https or standard web port)
        var tlsValid: Boolean? = null
        var tlsIssuer: String? = null
        var tlsSubject: String? = null
        var tlsExpiry: String? = null
        var isHostnameMismatch = false
        var unverifiedReason: String? = null

        if (normalizedUrl.scheme == "https") {
            try {
                val certInfo = queryTlsCertificate(host)
                if (certInfo != null) {
                    tlsValid = certInfo.isValid
                    tlsIssuer = certInfo.issuer
                    tlsSubject = certInfo.subject
                    tlsExpiry = certInfo.expiry
                    isHostnameMismatch = certInfo.isHostnameMismatch
                } else {
                    unverifiedReason = "TLS handshake could not be established or certificate unavailable."
                }
            } catch (e: Exception) {
                NexusLogger.w(TAG, "TLS certificate evaluation failed for $host: ${e.message}")
                tlsValid = false
                unverifiedReason = "TLS error: ${e.message}"
            }
        } else {
            unverifiedReason = "Scheme is HTTP; no TLS certificate deployed on target endpoint."
        }

        DomainIntelligenceResult(
            host = host,
            registrableDomain = registrableDomain,
            resolvedIps = resolvedIps,
            isDnsResolved = isDnsResolved,
            isTlsValid = tlsValid,
            tlsIssuer = tlsIssuer,
            tlsSubject = tlsSubject,
            tlsExpiry = tlsExpiry,
            isHostnameMismatch = isHostnameMismatch,
            unverifiedReason = unverifiedReason
        )
    }

    private fun resolveDns(host: String): Pair<List<String>, Boolean> {
        if (dnsResolver != null) {
            val ips = dnsResolver.invoke(host)
            return Pair(ips, ips.isNotEmpty())
        }

        return try {
            val addresses = InetAddress.getAllByName(host)
            val ips = addresses.map { it.hostAddress ?: "" }.filter { it.isNotBlank() }
            Pair(ips, ips.isNotEmpty())
        } catch (_: Exception) {
            Pair(emptyList(), false)
        }
    }

    private fun queryTlsCertificate(host: String): TlsCertInfo? {
        if (tlsCertProvider != null) {
            return tlsCertProvider.invoke(host)
        }

        val url = URL("https://$host")
        val connection = url.openConnection() as? HttpsURLConnection ?: return null
        connection.connectTimeout = TLS_TIMEOUT_MS
        connection.readTimeout = TLS_TIMEOUT_MS
        connection.instanceFollowRedirects = false

        return try {
            connection.connect()
            val certs = connection.serverCertificates
            if (certs.isNotEmpty() && certs[0] is X509Certificate) {
                val x509 = certs[0] as X509Certificate
                var isValid = true
                try {
                    x509.checkValidity()
                } catch (_: Exception) {
                    isValid = false
                }

                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val expiry = dateFormat.format(x509.notAfter)

                TlsCertInfo(
                    isValid = isValid,
                    issuer = x509.issuerX500Principal.name,
                    subject = x509.subjectX500Principal.name,
                    expiry = expiry,
                    isHostnameMismatch = false
                )
            } else {
                null
            }
        } catch (e: javax.net.ssl.SSLPeerUnverifiedException) {
            TlsCertInfo(
                isValid = false,
                issuer = "Peer unverified",
                subject = "Hostname mismatch / Untrusted: ${e.message}",
                expiry = "N/A",
                isHostnameMismatch = true
            )
        } finally {
            connection.disconnect()
        }
    }

    fun extractRegistrableDomain(host: String): String {
        val cleanHost = host.lowercase(Locale.ROOT).trimEnd('.')
        val parts = cleanHost.split(".")
        if (parts.size <= 2) return cleanHost

        val lastTwo = "${parts[parts.size - 2]}.${parts.last()}"
        return if (MULTI_PART_SUFFIXES.contains(lastTwo) && parts.size >= 3) {
            "${parts[parts.size - 3]}.$lastTwo"
        } else {
            "${parts[parts.size - 2]}.${parts.last()}"
        }
    }
}
