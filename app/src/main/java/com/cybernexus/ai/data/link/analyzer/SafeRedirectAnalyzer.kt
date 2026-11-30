package com.cybernexus.ai.data.link.analyzer

import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import com.cybernexus.ai.domain.link.model.RedirectAnalysisResult
import com.cybernexus.ai.domain.link.model.RedirectHop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URI
import java.net.URL
import java.util.Locale

/**
 * Safe, isolated redirect chain inspector with strict SSRF, DNS rebinding,
 * and intranet boundary protections.
 */
class SafeRedirectAnalyzer(
    private val httpConnectionProvider: ((url: String) -> Pair<Int, String?>)? = null,
    private val dnsResolver: ((host: String) -> List<String>)? = null
) {
    companion object {
        private const val TAG = "SafeRedirectAnalyzer"
        const val MAX_REDIRECT_HOPS = 5
        const val TIMEOUT_MS = 3500
    }

    /**
     * Safely follows and analyzes redirect chain starting from [normalizedUrl].
     */
    suspend fun analyze(normalizedUrl: NormalizedUrl): RedirectAnalysisResult = withContext(Dispatchers.IO) {
        val hops = mutableListOf<RedirectHop>()
        val visitedUrls = mutableSetOf<String>()

        var currentUrl = normalizedUrl.fullUrl
        visitedUrls.add(currentUrl)

        var isLoopDetected = false
        var isDepthExceeded = false
        var isHttpsDowngraded = false
        var isCrossDomain = false
        var isSafelyInspected = true
        var unverifiedReason: String? = null

        val originalHost = normalizedUrl.host

        // Pre-flight SSRF check on initial target URL
        if (normalizedUrl.isPrivateOrLoopback || isHostPrivateOrInternal(originalHost)) {
            return@withContext RedirectAnalysisResult(
                originalUrl = normalizedUrl.fullUrl,
                finalUrl = normalizedUrl.fullUrl,
                hops = listOf(
                    RedirectHop(
                        hopNumber = 1,
                        fromUrl = normalizedUrl.fullUrl,
                        toUrl = normalizedUrl.fullUrl,
                        statusCode = 0,
                        isCrossDomain = false,
                        isHttpsDowngrade = false,
                        isPrivateDestination = true
                    )
                ),
                totalHops = 1,
                isLoopDetected = false,
                isDepthExceeded = false,
                isHttpsDowngraded = false,
                isCrossDomainRedirect = false,
                isSafelyInspected = false,
                unverifiedReason = "Inspection halted: Initial target points to private or intranet network destination ($originalHost)."
            )
        }

        for (hopIndex in 1..MAX_REDIRECT_HOPS) {
            val response = try {
                queryHop(currentUrl)
            } catch (e: Exception) {
                NexusLogger.w(TAG, "Network inspection halted at hop $hopIndex: ${e.message}")
                isSafelyInspected = hops.isNotEmpty()
                unverifiedReason = "Network connection halted at hop $hopIndex: ${e.message}"
                break
            }

            val statusCode = response.first
            val locationHeader = response.second

            // Check if status code indicates redirection
            if (statusCode in listOf(301, 302, 303, 307, 308) && !locationHeader.isNullOrBlank()) {
                val nextUrl = resolveNextUrl(currentUrl, locationHeader)

                // Validate next URL safety
                val nextNormalized = try {
                    UrlNormalizer.normalize(nextUrl)
                } catch (e: Exception) {
                    hops.add(
                        RedirectHop(
                            hopNumber = hopIndex,
                            fromUrl = currentUrl,
                            toUrl = nextUrl,
                            statusCode = statusCode,
                            isCrossDomain = false,
                            isHttpsDowngrade = false,
                            isPrivateDestination = false
                        )
                    )
                    isSafelyInspected = false
                    unverifiedReason = "Redirect target is not a valid web URL: ${e.message}"
                    break
                }

                // SSRF & DNS Rebinding Firewall Guard on redirect destination
                if (nextNormalized.isPrivateOrLoopback || isHostPrivateOrInternal(nextNormalized.host)) {
                    hops.add(
                        RedirectHop(
                            hopNumber = hopIndex,
                            fromUrl = currentUrl,
                            toUrl = nextNormalized.fullUrl,
                            statusCode = statusCode,
                            isCrossDomain = true,
                            isHttpsDowngrade = false,
                            isPrivateDestination = true
                        )
                    )
                    isSafelyInspected = false
                    unverifiedReason = "Redirect halted: Target points to private/intranet network destination (${nextNormalized.host})."
                    break
                }

                val hopCrossDomain = !nextNormalized.host.equals(originalHost, ignoreCase = true)
                if (hopCrossDomain) isCrossDomain = true

                val hopDowngrade = currentUrl.startsWith("https://", ignoreCase = true) &&
                        nextNormalized.fullUrl.startsWith("http://", ignoreCase = true)
                if (hopDowngrade) isHttpsDowngraded = true

                hops.add(
                    RedirectHop(
                        hopNumber = hopIndex,
                        fromUrl = currentUrl,
                        toUrl = nextNormalized.fullUrl,
                        statusCode = statusCode,
                        isCrossDomain = hopCrossDomain,
                        isHttpsDowngrade = hopDowngrade,
                        isPrivateDestination = false
                    )
                )

                // Loop Detection
                if (visitedUrls.contains(nextNormalized.fullUrl)) {
                    isLoopDetected = true
                    break
                }

                visitedUrls.add(nextNormalized.fullUrl)
                currentUrl = nextNormalized.fullUrl

                if (hopIndex == MAX_REDIRECT_HOPS) {
                    isDepthExceeded = true
                }
            } else {
                // Reached final non-redirecting status
                break
            }
        }

        RedirectAnalysisResult(
            originalUrl = normalizedUrl.fullUrl,
            finalUrl = currentUrl,
            hops = hops,
            totalHops = hops.size,
            isLoopDetected = isLoopDetected,
            isDepthExceeded = isDepthExceeded,
            isHttpsDowngraded = isHttpsDowngraded,
            isCrossDomainRedirect = isCrossDomain,
            isSafelyInspected = isSafelyInspected,
            unverifiedReason = unverifiedReason
        )
    }

    private fun isHostPrivateOrInternal(host: String): Boolean {
        if (UrlNormalizer.isPrivateOrLoopbackAddress(host)) return true

        // When running with mock HTTP provider in unit tests and no custom DNS resolver is provided,
        // only inspect host string syntax to prevent non-deterministic local LAN/NetBIOS fallback resolution
        if (httpConnectionProvider != null && dnsResolver == null) {
            return false
        }

        val ips = if (dnsResolver != null) {
            dnsResolver.invoke(host)
        } else {
            try {
                InetAddress.getAllByName(host).mapNotNull { it.hostAddress }
            } catch (_: Exception) {
                emptyList()
            }
        }

        // If any resolved IP points to private/internal space, reject for SSRF defense
        return ips.isNotEmpty() && ips.any { UrlNormalizer.isPrivateOrLoopbackAddress(it) }
    }

    private fun resolveNextUrl(currentUrl: String, location: String): String {
        return try {
            val baseUri = URI(currentUrl)
            baseUri.resolve(location.trim()).toString()
        } catch (_: Exception) {
            location.trim()
        }
    }

    private fun queryHop(targetUrl: String): Pair<Int, String?> {
        if (httpConnectionProvider != null) {
            return httpConnectionProvider.invoke(targetUrl)
        }

        val url = URL(targetUrl)
        val host = url.host
        if (isHostPrivateOrInternal(host)) {
            throw SecurityException("SSRF blocked: Destination host resolves to private network.")
        }

        val connection = url.openConnection() as HttpURLConnection
        connection.instanceFollowRedirects = false // Strict manual inspection
        connection.requestMethod = "HEAD" // Fast, zero body download
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.useCaches = false
        connection.setRequestProperty("User-Agent", "CYBERNEXUS-SecurityShield/1.0")

        return try {
            val code = connection.responseCode
            val location = connection.getHeaderField("Location")
            Pair(code, location)
        } finally {
            connection.disconnect()
        }
    }
}
