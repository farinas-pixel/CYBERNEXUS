package com.cybernexus.ai.data.qr

import com.cybernexus.ai.data.qr.analyzer.QrPayloadParser
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class QrPayloadParserTest {

    private lateinit var parser: QrPayloadParser

    @Before
    fun setUp() {
        parser = QrPayloadParser()
    }

    @Test
    fun `parse standard HTTPS URL`() {
        val payload = "https://cybernexus.security/docs"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.URL, result.payloadType)
        assertEquals(payload, result.normalizedContent)
        assertEquals(listOf(payload), result.extractedUrls)
    }

    @Test
    fun `parse URL shortener classifies as URL_SHORTENER`() {
        val payload = "https://bit.ly/3xYz9AB"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.URL_SHORTENER, result.payloadType)
        assertEquals(listOf(payload), result.extractedUrls)
    }

    @Test
    fun `parse telephony standard number`() {
        val payload = "tel:+12025550199"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.TELEPHONY, result.payloadType)
        assertNotNull(result.telephonyDetails)
        assertEquals("+12025550199", result.telephonyDetails?.phoneNumber)
        assertFalse(result.telephonyDetails?.isCallForwardingExploit == true)
        assertFalse(result.telephonyDetails?.isUssdOrDtmf == true)
    }

    @Test
    fun `parse telephony call forwarding exploit star 21 star`() {
        val payload = "tel:*21*9876543210#"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.TELEPHONY, result.payloadType)
        assertNotNull(result.telephonyDetails)
        assertTrue(result.telephonyDetails?.isCallForwardingExploit == true)
        assertTrue(result.telephonyDetails?.isUssdOrDtmf == true)
    }

    @Test
    fun `parse SMS payload with query params`() {
        val payload = "sms:9876543210?body=Verify%20your%20account%20at%20https://phish.com"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.SMS, result.payloadType)
        assertNotNull(result.smsDetails)
        assertEquals("9876543210", result.smsDetails?.recipient)
        assertEquals("Verify your account at https://phish.com", result.smsDetails?.body)
        assertEquals(listOf("https://phish.com"), result.extractedUrls)
    }

    @Test
    fun `parse SMSTO colon format with premium shortcode`() {
        val payload = "smsto:190055:WINNER"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.SMS, result.payloadType)
        assertNotNull(result.smsDetails)
        assertEquals("190055", result.smsDetails?.recipient)
        assertEquals("WINNER", result.smsDetails?.body)
        assertTrue(result.smsDetails?.isPremiumShortcode == true)
    }

    @Test
    fun `parse Android Intent with privileged target`() {
        val payload = "intent:#Intent;action=android.intent.action.INSTALL_PACKAGE;package=com.google.android.packageinstaller;end"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.ANDROID_INTENT, result.payloadType)
        assertNotNull(result.intentDetails)
        assertEquals("android.intent.action.INSTALL_PACKAGE", result.intentDetails?.action)
        assertEquals("com.google.android.packageinstaller", result.intentDetails?.packageTarget)
        assertTrue(result.intentDetails?.isPrivilegedTarget == true)
    }

    @Test
    fun `parse Market payload`() {
        val payload = "market://details?id=com.malicious.trojan&referrer=campaign"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.MARKET_APP, result.payloadType)
        assertTrue(result.normalizedContent.contains("com.malicious.trojan"))
    }

    @Test
    fun `parse Wi-Fi configuration with WPA and hidden flag`() {
        val payload = "WIFI:S:OfficeSecure;T:WPA2;P:SuperSecret123;H:true;;"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.WIFI, result.payloadType)
        assertNotNull(result.wifiDetails)
        assertEquals("OfficeSecure", result.wifiDetails?.ssid)
        assertEquals("WPA2", result.wifiDetails?.encryptionType)
        assertEquals("SuperSecret123", result.wifiDetails?.password)
        assertTrue(result.wifiDetails?.isHidden == true)
    }

    @Test
    fun `parse UPI payment payload`() {
        val payload = "upi://pay?pa=merchant@icici&pn=CoffeeShop&am=150.00&cu=INR&tn=LatteOrder"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.UPI_PAYMENT, result.payloadType)
        assertNotNull(result.upiDetails)
        assertEquals("merchant@icici", result.upiDetails?.payeeVpa)
        assertEquals("CoffeeShop", result.upiDetails?.payeeName)
        assertEquals(150.00, result.upiDetails?.amount ?: 0.0, 0.001)
        assertEquals("INR", result.upiDetails?.currency)
        assertEquals("LatteOrder", result.upiDetails?.transactionNote)
    }

    @Test
    fun `parse cryptocurrency Bitcoin payload`() {
        val payload = "bitcoin:1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa?amount=0.05&label=Donation"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.CRYPTO, result.payloadType)
        assertNotNull(result.cryptoDetails)
        assertEquals("BITCOIN", result.cryptoDetails?.cryptocurrency)
        assertEquals("1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa", result.cryptoDetails?.address)
        assertEquals("0.05", result.cryptoDetails?.amount)
        assertEquals("Donation", result.cryptoDetails?.label)
    }

    @Test
    fun `parse vCard contact with embedded URLs`() {
        val payload = """
            BEGIN:VCARD
            VERSION:3.0
            FN:Security Team
            ORG:Nexus Cyber
            TEL:+18005550199
            EMAIL:soc@cybernexus.ai
            URL:https://cybernexus.ai/verify
            END:VCARD
        """.trimIndent()

        val result = parser.parse(payload)

        assertEquals(QrPayloadType.CONTACT, result.payloadType)
        assertNotNull(result.contactDetails)
        assertEquals("Security Team", result.contactDetails?.name)
        assertEquals("+18005550199", result.contactDetails?.phoneNumber)
        assertEquals(listOf("https://cybernexus.ai/verify"), result.contactDetails?.urls)
        assertEquals(listOf("https://cybernexus.ai/verify"), result.extractedUrls)
    }

    @Test
    fun `parse Base64 obfuscated payload`() {
        // "https://malware.evil/payload.sh" in Base64
        val payload = "aHR0cHM6Ly9tYWx3YXJlLmV2aWwvcGF5bG9hZC5zaA=="
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.BASE64_OBFUSCATED, result.payloadType)
        assertNotNull(result.obfuscatedDetails)
        assertTrue(result.obfuscatedDetails?.isDecodable == true)
        assertTrue(result.obfuscatedDetails?.containsEmbeddedPayload == true)
        assertTrue(result.extractedUrls.contains("https://malware.evil/payload.sh"))
    }

    @Test
    fun `parse malformed JavaScript scheme`() {
        val payload = "javascript:alert(document.cookie)"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.MALFORMED_UNSUPPORTED, result.payloadType)
    }

    @Test
    fun `parse malformed null byte sequence`() {
        val payload = "https://safe.com\u0000malicious_execution"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.MALFORMED_UNSUPPORTED, result.payloadType)
    }

    @Test
    fun `parse plain text extracts embedded URLs`() {
        val payload = "Meeting notes: review findings at https://audit.corp and https://staging.corp."
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.PLAIN_TEXT, result.payloadType)
        assertEquals(2, result.extractedUrls.size)
        assertTrue(result.extractedUrls.contains("https://audit.corp"))
        assertTrue(result.extractedUrls.contains("https://staging.corp"))
    }

    @Test
    fun `parse percent-encoded USSD call forwarding payload`() {
        val payload = "tel:%2A21%2A9876543210%23"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.TELEPHONY, result.payloadType)
        assertNotNull(result.telephonyDetails)
        assertEquals("*21*9876543210#", result.telephonyDetails?.phoneNumber)
        assertTrue(result.telephonyDetails?.isCallForwardingExploit == true)
        assertTrue(result.telephonyDetails?.isUssdOrDtmf == true)
    }

    @Test
    fun `parse WTAI telephony URI scheme`() {
        val payload = "wtai://wp/mc;*21*9876543210#"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.TELEPHONY, result.payloadType)
        assertNotNull(result.telephonyDetails)
        assertEquals("*21*9876543210#", result.telephonyDetails?.phoneNumber)
        assertTrue(result.telephonyDetails?.isCallForwardingExploit == true)
    }

    @Test
    fun `parse Android Intent wrapping web URL target extracts embedded URL`() {
        val payload = "intent://phishing-site.com/login#Intent;scheme=https;action=android.intent.action.VIEW;end"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.ANDROID_INTENT, result.payloadType)
        assertTrue(result.extractedUrls.contains("https://phishing-site.com/login"))
    }

    @Test
    fun `parse Android Intent with fallback URL extra extracts embedded URL`() {
        val payload = "intent:#Intent;action=android.intent.action.VIEW;S.browser_fallback_url=https%3A%2F%2Ffallback-site.com%2Fauth;end"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.ANDROID_INTENT, result.payloadType)
        assertTrue(result.extractedUrls.contains("https://fallback-site.com/auth"))
    }

    @Test
    fun `parse case-insensitive MARKET URI with package details`() {
        val payload = "MARKET://details?id=com.malicious.target&referrer=utm"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.MARKET_APP, result.payloadType)
        assertEquals("Market App ID: com.malicious.target", result.normalizedContent)
    }

    @Test
    fun `parse Base64URL obfuscated payload`() {
        // Base64URL encoding of "https://evil.org/malware.apk" (using - and _ instead of + and /)
        // aHR0cHM6Ly9ldmlsLm9yZy9tYWx3YXJlLmFwaw
        val payload = "aHR0cHM6Ly9ldmlsLm9yZy9tYWx3YXJlLmFwaw"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.BASE64_OBFUSCATED, result.payloadType)
        assertNotNull(result.obfuscatedDetails)
        assertTrue(result.obfuscatedDetails?.isDecodable == true)
        assertTrue(result.extractedUrls.contains("https://evil.org/malware.apk"))
    }

    @Test
    fun `parse cryptocurrency Ethereum with value parameter`() {
        val payload = "ethereum:0x1234567890abcdef1234567890abcdef12345678?value=1.5"
        val result = parser.parse(payload)

        assertEquals(QrPayloadType.CRYPTO, result.payloadType)
        assertNotNull(result.cryptoDetails)
        assertEquals("1.5", result.cryptoDetails?.amount)
    }
}
