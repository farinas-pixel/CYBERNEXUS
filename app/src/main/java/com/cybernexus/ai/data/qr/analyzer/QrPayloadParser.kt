package com.cybernexus.ai.data.qr.analyzer

import com.cybernexus.ai.domain.qr.model.ContactQrDetails
import com.cybernexus.ai.domain.qr.model.CryptoQrDetails
import com.cybernexus.ai.domain.qr.model.IntentQrDetails
import com.cybernexus.ai.domain.qr.model.ObfuscatedQrDetails
import com.cybernexus.ai.domain.qr.model.ParsedQrPayload
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import com.cybernexus.ai.domain.qr.model.SmsQrDetails
import com.cybernexus.ai.domain.qr.model.TelephonyQrDetails
import com.cybernexus.ai.domain.qr.model.UpiQrDetails
import com.cybernexus.ai.domain.qr.model.WifiQrDetails
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.regex.Pattern

/**
 * Robust, zero-execution parser for decoded QR payload strings.
 * Safely parses and normalizes 12 payload families while preserving the original payload evidence.
 */
class QrPayloadParser {

    companion object {
        private val URL_REGEX = Regex("https?://[a-zA-Z0-9.-]+(?:\\:[0-9]+)?(?:/[^\\s\"'<>`\\]]*)?", RegexOption.IGNORE_CASE)

        private val KNOWN_SHORTENERS = setOf(
            "bit.ly", "tinyurl.com", "t.co", "goo.gl", "is.gd", "buff.ly",
            "ow.ly", "cutt.ly", "rb.gy", "shorturl.at", "tiny.cc", "rebrand.ly",
            "bl.ink", "t.ly", "qr.ae", "v.gd"
        )

        private val DANGEROUS_SCHEMES = setOf(
            "javascript:", "file:", "content:", "blob:", "about:", "vbscript:", "data:"
        )

        private val CRYPTO_SCHEMES = setOf(
            "bitcoin:", "ethereum:", "solana:", "bitcoincash:", "litecoin:", "dogecoin:", "monero:"
        )

        private val PRIVILEGED_INTENT_ACTIONS = setOf(
            "android.intent.action.INSTALL_PACKAGE",
            "android.intent.action.UNINSTALL_PACKAGE",
            "android.intent.action.DELETE",
            "android.app.action.SET_NEW_PASSWORD",
            "android.app.action.ADD_DEVICE_ADMIN",
            "android.settings.SECURITY_SETTINGS",
            "android.settings.MANAGE_ALL_APPLICATIONS_SETTINGS",
            "android.intent.action.CALL",
            "android.intent.action.CALL_PRIVILEGED",
            "android.intent.action.MASTER_CLEAR",
            "android.intent.action.FACTORY_RESET",
            "android.intent.action.ACTION_REQUEST_SHUTDOWN",
            "android.intent.action.REBOOT",
            "android.app.action.DEVICE_ADMIN_ENABLED",
            "android.intent.action.PACKAGE_INSTALL"
        )

        private val PRIVILEGED_PACKAGES = setOf(
            "com.android.settings",
            "com.google.android.packageinstaller",
            "com.android.packageinstaller",
            "com.android.vending"
        )
    }

    /**
     * Parses the raw string into a structured [ParsedQrPayload].
     * Guarantees zero execution, dials, installs, or network egress.
     */
    fun parse(rawInput: String): ParsedQrPayload {
        val trimmed = rawInput.trim()
        val lower = trimmed.lowercase(Locale.ROOT)

        // 1. Check for dangerous / malformed schemes
        for (scheme in DANGEROUS_SCHEMES) {
            if (lower.startsWith(scheme)) {
                return ParsedQrPayload(
                    rawPayload = rawInput,
                    payloadType = QrPayloadType.MALFORMED_UNSUPPORTED,
                    normalizedContent = trimmed,
                    extractedUrls = extractEmbeddedUrls(trimmed)
                )
            }
        }

        // Check for control characters or null bytes
        if (trimmed.contains("\u0000") || trimmed.contains("%00")) {
            return ParsedQrPayload(
                rawPayload = rawInput,
                payloadType = QrPayloadType.MALFORMED_UNSUPPORTED,
                normalizedContent = trimmed.replace("\u0000", "[NULL]"),
                extractedUrls = extractEmbeddedUrls(trimmed)
            )
        }

        // 2. Wi-Fi Payloads: WIFI:S:...;T:...;P:...;H:...;;
        if (lower.startsWith("wifi:")) {
            return parseWifiPayload(rawInput, trimmed)
        }

        // 3. UPI Payment: upi://pay?...
        if (lower.startsWith("upi://pay")) {
            return parseUpiPayload(rawInput, trimmed)
        }

        // 4. Cryptocurrency Payloads: bitcoin:..., ethereum:..., etc.
        for (cryptoScheme in CRYPTO_SCHEMES) {
            if (lower.startsWith(cryptoScheme)) {
                return parseCryptoPayload(rawInput, trimmed, cryptoScheme)
            }
        }

        // 5. Contact Cards: BEGIN:VCARD or MECARD:
        if (lower.startsWith("begin:vcard") || lower.startsWith("mecard:")) {
            return parseContactPayload(rawInput, trimmed)
        }

        // 6. Telephony: tel:... or wtai://wp/mc;...
        if (lower.startsWith("tel:") || lower.startsWith("wtai://wp/mc;")) {
            return parseTelephonyPayload(rawInput, trimmed)
        }

        // 7. SMS / MMS: sms:..., smsto:..., mmsto:..., mms:...
        if (lower.startsWith("sms:") || lower.startsWith("smsto:") ||
            lower.startsWith("mmsto:") || lower.startsWith("mms:")
        ) {
            return parseSmsPayload(rawInput, trimmed)
        }

        // 8. Android Intent: intent:...#Intent;... or #Intent;...
        if (lower.startsWith("intent:") || lower.startsWith("#intent;")) {
            return parseIntentPayload(rawInput, trimmed)
        }

        // 9. Market / Package Payloads: market://..., package:...
        if (lower.startsWith("market://") || lower.startsWith("package:")) {
            return parseMarketPayload(rawInput, trimmed)
        }

        // 10. Web URLs: http:// or https://
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return parseUrlPayload(rawInput, trimmed)
        }

        // 11. Base64 / Obfuscated content
        val base64Details = tryParseBase64(trimmed)
        if (base64Details != null) {
            val extractedUrls = mutableListOf<String>()
            extractedUrls.addAll(extractEmbeddedUrls(trimmed))
            base64Details.decodedPreview?.let { preview ->
                extractedUrls.addAll(extractEmbeddedUrls(preview))
            }
            return ParsedQrPayload(
                rawPayload = rawInput,
                payloadType = QrPayloadType.BASE64_OBFUSCATED,
                normalizedContent = base64Details.decodedPreview ?: trimmed,
                extractedUrls = extractedUrls.distinct(),
                obfuscatedDetails = base64Details
            )
        }

        // 12. Plain Text (extract any embedded URLs)
        val embeddedUrls = extractEmbeddedUrls(trimmed)
        return ParsedQrPayload(
            rawPayload = rawInput,
            payloadType = QrPayloadType.PLAIN_TEXT,
            normalizedContent = trimmed,
            extractedUrls = embeddedUrls
        )
    }

    private fun parseUrlPayload(raw: String, trimmed: String): ParsedQrPayload {
        val host = extractHost(trimmed)
        val isShortener = KNOWN_SHORTENERS.any { host == it || host.endsWith(".$it") }
        val payloadType = if (isShortener) QrPayloadType.URL_SHORTENER else QrPayloadType.URL

        return ParsedQrPayload(
            rawPayload = raw,
            payloadType = payloadType,
            normalizedContent = trimmed,
            extractedUrls = listOf(trimmed)
        )
    }

    private fun parseWifiPayload(raw: String, trimmed: String): ParsedQrPayload {
        val content = trimmed.substring(5) // Remove "WIFI:"
        val fields = mutableMapOf<String, String>()

        // Split by semicolon, supporting escaped semicolons
        val regex = Regex("""(?<!\\);""")
        val tokens = content.split(regex)
        for (token in tokens) {
            val unescaped = token.replace("\\;", ";").replace("\\:", ":").replace("\\\\", "\\")
            val colonIndex = unescaped.indexOf(':')
            if (colonIndex > 0) {
                val key = unescaped.substring(0, colonIndex).trim().uppercase(Locale.ROOT)
                val value = unescaped.substring(colonIndex + 1)
                fields[key] = value
            }
        }

        val ssid = fields["S"] ?: ""
        val type = fields["T"] ?: "nopass"
        val password = fields["P"] ?: ""
        val isHidden = fields["H"]?.equals("true", ignoreCase = true) == true

        val details = WifiQrDetails(
            ssid = ssid,
            encryptionType = type,
            password = password,
            isHidden = isHidden
        )

        return ParsedQrPayload(
            rawPayload = raw,
            payloadType = QrPayloadType.WIFI,
            normalizedContent = "SSID: $ssid, Security: $type, Hidden: $isHidden",
            wifiDetails = details
        )
    }

    private fun parseUpiPayload(raw: String, trimmed: String): ParsedQrPayload {
        return try {
            val queryParams = extractQueryParams(trimmed)
            val pa = queryParams["pa"] ?: ""
            val pn = queryParams["pn"]
            val amStr = queryParams["am"]
            val am = amStr?.toDoubleOrNull()
            val cu = queryParams["cu"] ?: "INR"
            val tr = queryParams["tr"]
            val mc = queryParams["mc"]
            val tn = queryParams["tn"]
            val url = queryParams["url"]

            val extractedUrls = mutableListOf<String>()
            url?.let { extractedUrls.add(it) }
            tn?.let { extractedUrls.addAll(extractEmbeddedUrls(it)) }

            val details = UpiQrDetails(
                payeeVpa = pa,
                payeeName = pn,
                amount = am,
                currency = cu,
                transactionRef = tr,
                merchantCode = mc,
                transactionNote = tn,
                embeddedUrl = url
            )

            ParsedQrPayload(
                rawPayload = raw,
                payloadType = QrPayloadType.UPI_PAYMENT,
                normalizedContent = "UPI Payee: $pa, Name: ${pn ?: "N/A"}, Amount: ${am ?: 0.0} $cu",
                extractedUrls = extractedUrls.distinct(),
                upiDetails = details
            )
        } catch (_: Exception) {
            ParsedQrPayload(
                rawPayload = raw,
                payloadType = QrPayloadType.UPI_PAYMENT,
                normalizedContent = trimmed,
                extractedUrls = extractEmbeddedUrls(trimmed)
            )
        }
    }

    private fun parseCryptoPayload(raw: String, trimmed: String, scheme: String): ParsedQrPayload {
        val cryptoType = scheme.removeSuffix(":").uppercase(Locale.ROOT)
        val remainder = trimmed.substring(scheme.length)
        val parts = remainder.split("?", limit = 2)
        val address = parts[0]
        var amount: String? = null
        var label: String? = null
        var message: String? = null

        if (parts.size > 1) {
            val queryParams = extractQueryParams("crypto:?${parts[1]}")
            amount = queryParams["amount"] ?: queryParams["value"]
            label = queryParams["label"]
            message = queryParams["message"]
        }

        val details = CryptoQrDetails(
            cryptocurrency = cryptoType,
            address = address,
            amount = amount,
            label = label,
            message = message
        )

        return ParsedQrPayload(
            rawPayload = raw,
            payloadType = QrPayloadType.CRYPTO,
            normalizedContent = "$cryptoType Address: $address, Amount: ${amount ?: "Open"}",
            cryptoDetails = details
        )
    }

    private fun parseContactPayload(raw: String, trimmed: String): ParsedQrPayload {
        val lower = trimmed.lowercase(Locale.ROOT)
        var name: String? = null
        var org: String? = null
        var phone: String? = null
        var email: String? = null
        var note: String? = null
        var address: String? = null
        val urls = mutableListOf<String>()

        if (lower.startsWith("begin:vcard")) {
            val lines = trimmed.split("\r\n", "\n", "\r")
            for (line in lines) {
                val colonIdx = line.indexOf(':')
                if (colonIdx > 0) {
                    val key = line.substring(0, colonIdx).uppercase(Locale.ROOT)
                    val value = line.substring(colonIdx + 1).trim()
                    when {
                        key.startsWith("FN") || key == "N" -> if (name == null) name = value
                        key.startsWith("ORG") -> org = value
                        key.startsWith("TEL") -> phone = value
                        key.startsWith("EMAIL") -> email = value
                        key.startsWith("NOTE") -> note = value
                        key.startsWith("ADR") -> address = value
                        key.startsWith("URL") -> urls.add(value)
                    }
                }
            }
        } else if (lower.startsWith("mecard:")) {
            val content = trimmed.substring(7)
            val tokens = content.split(';')
            for (token in tokens) {
                val colonIdx = token.indexOf(':')
                if (colonIdx > 0) {
                    val key = token.substring(0, colonIdx).uppercase(Locale.ROOT)
                    val value = token.substring(colonIdx + 1).trim()
                    when (key) {
                        "N" -> name = value
                        "ORG" -> org = value
                        "TEL" -> phone = value
                        "EMAIL" -> email = value
                        "NOTE" -> note = value
                        "ADR" -> address = value
                        "URL" -> urls.add(value)
                    }
                }
            }
        }

        // Also extract any embedded URLs in note
        note?.let { urls.addAll(extractEmbeddedUrls(it)) }

        val details = ContactQrDetails(
            name = name,
            organization = org,
            phoneNumber = phone,
            email = email,
            urls = urls.distinct(),
            address = address,
            note = note
        )

        return ParsedQrPayload(
            rawPayload = raw,
            payloadType = QrPayloadType.CONTACT,
            normalizedContent = "Contact: ${name ?: "N/A"}, Phone: ${phone ?: "N/A"}, Email: ${email ?: "N/A"}",
            extractedUrls = urls.distinct(),
            contactDetails = details
        )
    }

    private fun parseTelephonyPayload(raw: String, trimmed: String): ParsedQrPayload {
        val rawNumber = if (trimmed.startsWith("wtai://wp/mc;", ignoreCase = true)) {
            trimmed.substring("wtai://wp/mc;".length)
        } else if (trimmed.startsWith("tel:", ignoreCase = true)) {
            trimmed.substring(4)
        } else {
            trimmed
        }.removePrefix("//")

        val decodedNumber = safeDecodePhone(rawNumber).trim()
        val isUssdOrDtmf = decodedNumber.contains("*") || decodedNumber.contains("#") ||
                decodedNumber.contains(",") || decodedNumber.contains(";")
        val isCallForwarding = decodedNumber.contains("*21*") || decodedNumber.contains("##21#") ||
                decodedNumber.contains("*72") || decodedNumber.contains("*67") ||
                decodedNumber.contains("*61*") || decodedNumber.contains("*62*") ||
                decodedNumber.contains("*004*")

        val details = TelephonyQrDetails(
            phoneNumber = decodedNumber,
            isUssdOrDtmf = isUssdOrDtmf,
            isCallForwardingExploit = isCallForwarding
        )

        return ParsedQrPayload(
            rawPayload = raw,
            payloadType = QrPayloadType.TELEPHONY,
            normalizedContent = "Telephone Number: $decodedNumber (USSD/DTMF: $isUssdOrDtmf)",
            telephonyDetails = details
        )
    }

    private fun parseSmsPayload(raw: String, trimmed: String): ParsedQrPayload {
        var recipient = ""
        var body: String? = null

        val schemeEnd = trimmed.indexOf(':')
        if (schemeEnd > 0) {
            val content = trimmed.substring(schemeEnd + 1)
            val questionIdx = content.indexOf('?')
            if (questionIdx >= 0) {
                recipient = safeDecodePhone(content.substring(0, questionIdx)).removePrefix("//")
                val queryParams = extractQueryParams(content)
                body = queryParams["body"] ?: queryParams["BODY"]
                if (body == null) {
                    val rawQuery = content.substring(questionIdx + 1)
                    if (rawQuery.startsWith("body=", ignoreCase = true)) {
                        body = safeUrlDecode(rawQuery.substring(5))
                    }
                }
            } else if (content.contains(":")) {
                val parts = content.split(":", limit = 2)
                recipient = safeDecodePhone(parts[0]).removePrefix("//")
                body = safeUrlDecode(parts[1])
            } else {
                recipient = safeDecodePhone(content).removePrefix("//")
            }
        }

        val digitsOnly = recipient.filter { it.isDigit() }
        val isPremium = digitsOnly.length in 3..6 || digitsOnly.startsWith("1900") ||
                digitsOnly.startsWith("900") || digitsOnly.startsWith("976")

        val extractedUrls = mutableListOf<String>()
        body?.let { extractedUrls.addAll(extractEmbeddedUrls(it)) }

        val details = SmsQrDetails(
            recipient = recipient,
            body = body,
            isPremiumShortcode = isPremium
        )

        return ParsedQrPayload(
            rawPayload = raw,
            payloadType = QrPayloadType.SMS,
            normalizedContent = "SMS Recipient: $recipient, Body: ${body ?: "None"}",
            extractedUrls = extractedUrls.distinct(),
            smsDetails = details
        )
    }

    private fun parseIntentPayload(raw: String, trimmed: String): ParsedQrPayload {
        var action: String? = null
        var pkg: String? = null
        var component: String? = null
        var scheme: String? = null
        val categories = mutableListOf<String>()
        val extras = mutableMapOf<String, String>()

        val tokens = trimmed.split(";")
        for (token in tokens) {
            val trimmedToken = token.trim()
            val eqIdx = trimmedToken.indexOf('=')
            if (eqIdx > 0) {
                val key = trimmedToken.substring(0, eqIdx)
                val value = trimmedToken.substring(eqIdx + 1)
                when (key) {
                    "action" -> action = value
                    "package" -> pkg = value
                    "component" -> component = value
                    "scheme" -> scheme = value
                    "category" -> categories.add(value)
                    else -> if (key.length > 2 && key[1] == '.') {
                        extras[key.substring(2)] = value
                    }
                }
            }
        }

        val extractedUrls = mutableListOf<String>()
        extractedUrls.addAll(extractEmbeddedUrls(trimmed))

        // Reconstruct target web URL if intent URI wraps an HTTP/HTTPS address
        if (trimmed.startsWith("intent://", ignoreCase = true)) {
            val uriPart = trimmed.substring("intent://".length).substringBefore("#")
            val targetScheme = scheme ?: if (uriPart.contains("/")) "https" else null
            if (targetScheme != null && (targetScheme.equals("http", ignoreCase = true) || targetScheme.equals("https", ignoreCase = true))) {
                val reconstructed = "$targetScheme://$uriPart"
                extractedUrls.add(reconstructed)
            }
        }

        // Check fallback and extra URL parameters
        for ((k, v) in extras) {
            val decodedVal = safeUrlDecode(v)
            if (k.contains("url", ignoreCase = true) || decodedVal.startsWith("http://", ignoreCase = true) || decodedVal.startsWith("https://", ignoreCase = true)) {
                extractedUrls.addAll(extractEmbeddedUrls(decodedVal))
            }
        }

        val isPrivileged = PRIVILEGED_INTENT_ACTIONS.any { action.equals(it, ignoreCase = true) } ||
                PRIVILEGED_PACKAGES.any { pkg.equals(it, ignoreCase = true) } ||
                component?.contains("installer", ignoreCase = true) == true ||
                component?.contains("settings", ignoreCase = true) == true

        val details = IntentQrDetails(
            action = action,
            packageTarget = pkg,
            component = component,
            scheme = scheme,
            categories = categories,
            extras = extras,
            isPrivilegedTarget = isPrivileged
        )

        return ParsedQrPayload(
            rawPayload = raw,
            payloadType = QrPayloadType.ANDROID_INTENT,
            normalizedContent = "Intent Action: ${action ?: "N/A"}, Package: ${pkg ?: "N/A"}, Privileged: $isPrivileged",
            extractedUrls = extractedUrls.distinct(),
            intentDetails = details
        )
    }

    private fun parseMarketPayload(raw: String, trimmed: String): ParsedQrPayload {
        val target = if (trimmed.startsWith("market://details?id=", ignoreCase = true)) {
            trimmed.substring("market://details?id=".length).substringBefore("&")
        } else if (trimmed.startsWith("package:", ignoreCase = true)) {
            trimmed.substring("package:".length)
        } else {
            trimmed
        }

        return ParsedQrPayload(
            rawPayload = raw,
            payloadType = QrPayloadType.MARKET_APP,
            normalizedContent = "Market App ID: $target",
            extractedUrls = extractEmbeddedUrls(trimmed)
        )
    }

    private fun tryParseBase64(input: String): ObfuscatedQrDetails? {
        val clean = input.replace("\r", "").replace("\n", "").trim()
        if (clean.length < 16) return null

        // Support standard Base64 and Base64URL with optional padding
        val isBase64Standard = clean.matches(Regex("^[A-Za-z0-9+/]+={0,2}$"))
        val isBase64Url = clean.matches(Regex("^[A-Za-z0-9_-]+={0,2}$"))
        if (!isBase64Standard && !isBase64Url) return null

        // Add padding if missing
        val padded = when (clean.length % 4) {
            2 -> "$clean=="
            3 -> "$clean="
            else -> clean
        }

        return try {
            val decodedBytes = if (isBase64Url && !isBase64Standard) {
                java.util.Base64.getUrlDecoder().decode(padded)
            } else {
                java.util.Base64.getDecoder().decode(padded)
            }
            val decodedString = String(decodedBytes, StandardCharsets.UTF_8)
            val printableRatio = decodedString.count { it.code in 32..126 || it == '\n' || it == '\r' || it == '\t' }
                .toFloat() / decodedString.length.coerceAtLeast(1)

            if (printableRatio > 0.85f && decodedString.isNotBlank()) {
                val lowerDecoded = decodedString.lowercase(Locale.ROOT)
                val hasEmbeddedPayload = lowerDecoded.contains("http://") ||
                        lowerDecoded.contains("https://") ||
                        lowerDecoded.contains("sh ") ||
                        lowerDecoded.contains("curl ") ||
                        lowerDecoded.contains("wget ") ||
                        lowerDecoded.contains("bash ") ||
                        lowerDecoded.contains("chmod ") ||
                        lowerDecoded.contains("cmd.exe") ||
                        lowerDecoded.contains("powershell") ||
                        lowerDecoded.contains("rm ") ||
                        lowerDecoded.contains("iex ") ||
                        lowerDecoded.contains("invoke-expression") ||
                        lowerDecoded.contains(".apk")

                ObfuscatedQrDetails(
                    encodingType = if (isBase64Url && !isBase64Standard) "Base64URL" else "Base64",
                    decodedPreview = decodedString.take(200),
                    isDecodable = true,
                    containsEmbeddedPayload = hasEmbeddedPayload
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Extracts all valid HTTP and HTTPS URLs embedded within any payload text.
     */
    fun extractEmbeddedUrls(text: String): List<String> {
        val matches = URL_REGEX.findAll(text)
        return matches.map { match ->
            var url = match.value
            while (url.endsWith(".") || url.endsWith(",") || url.endsWith(";") || url.endsWith(")")) {
                url = url.substring(0, url.length - 1)
            }
            url
        }.filter { it.isNotBlank() }.distinct().toList()
    }

    private fun extractHost(url: String): String {
        return try {
            val cleanUrl = if (!url.contains("://")) "http://$url" else url
            val uri = URI(cleanUrl)
            val host = uri.host
            if (!host.isNullOrBlank()) {
                host.lowercase(Locale.ROOT)
            } else {
                extractHostFallback(cleanUrl)
            }
        } catch (_: Exception) {
            extractHostFallback(url)
        }
    }

    private fun extractHostFallback(url: String): String {
        val withoutScheme = if (url.contains("://")) url.substringAfter("://") else url
        val authority = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        val hostPart = authority.substringBefore(':')
        return hostPart.lowercase(Locale.ROOT).trim()
    }

    private fun extractQueryParams(urlString: String): Map<String, String> {
        val params = mutableMapOf<String, String>()
        val queryPart = if (urlString.contains('?')) {
            urlString.substringAfter('?').substringBefore('#')
        } else {
            return emptyMap()
        }
        val pairs = queryPart.split('&')
        for (pair in pairs) {
            if (pair.isBlank()) continue
            val eqIdx = pair.indexOf('=')
            if (eqIdx >= 0) {
                val key = safeUrlDecode(pair.substring(0, eqIdx).trim())
                val value = safeUrlDecode(pair.substring(eqIdx + 1).trim())
                params[key] = value
            }
        }
        return params
    }

    private fun safeUrlDecode(value: String): String {
        return try {
            URLDecoder.decode(value, StandardCharsets.UTF_8.name())
        } catch (_: Exception) {
            value
        }
    }

    private fun safeDecodePhone(value: String): String {
        return try {
            val protected = value.replace("+", "%2B")
            URLDecoder.decode(protected, StandardCharsets.UTF_8.name())
        } catch (_: Exception) {
            value
        }
    }
}
