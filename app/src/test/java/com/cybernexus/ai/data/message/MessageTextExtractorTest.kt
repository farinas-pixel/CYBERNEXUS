package com.cybernexus.ai.data.message

import com.cybernexus.ai.data.message.analyzer.MessageTextExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageTextExtractorTest {

    private val extractor = MessageTextExtractor()

    @Test
    fun test_extractStandardUrls() {
        val message = "Your account has been suspended. Please verify at https://secure-bank-update.com/login immediately."
        val urls = extractor.extractUrls(message)
        assertEquals(1, urls.size)
        assertEquals("https://secure-bank-update.com/login", urls[0])
    }

    @Test
    fun test_extractMultipleUrlsInSingleMessage() {
        val message = "Primary portal: https://bank-login.com/auth and fallback: http://backup-portal.xyz/verify or shortlink bit.ly/3xY7z9"
        val urls = extractor.extractUrls(message)
        assertEquals(3, urls.size)
        assertTrue(urls.contains("https://bank-login.com/auth"))
        assertTrue(urls.contains("http://backup-portal.xyz/verify"))
        assertTrue(urls.contains("https://bit.ly/3xY7z9"))
    }

    @Test
    fun test_extractIpAddressUrl() {
        val message = "Access your documents at http://192.168.1.50:8080/files or http://104.28.14.99/payload"
        val urls = extractor.extractUrls(message)
        assertEquals(2, urls.size)
        assertTrue(urls.contains("http://192.168.1.50:8080/files"))
        assertTrue(urls.contains("http://104.28.14.99/payload"))
    }

    @Test
    fun test_extractObfuscatedUrls() {
        val message = "Visit hxxps://malicious[.]site[.]com/login or hxxp://evil(.)domain(.)org/dl to claim prize."
        val urls = extractor.extractUrls(message)
        assertEquals(2, urls.size)
        assertTrue(urls.contains("https://malicious.site.com/login"))
        assertTrue(urls.contains("http://evil.domain.org/dl"))
    }

    @Test
    fun test_trailingPunctuationCleaned() {
        val message = "Check your parcel status here: https://track-parcel.online/check, before it is returned!"
        val urls = extractor.extractUrls(message)
        assertEquals(1, urls.size)
        assertEquals("https://track-parcel.online/check", urls[0])
    }

    @Test
    fun test_emptyOrNoUrlMessage() {
        val message = "Hello, when are we meeting for coffee tomorrow?"
        val urls = extractor.extractUrls(message)
        assertTrue(urls.isEmpty())
    }

    @Test
    fun test_extractSchemelessDomainWithoutPath() {
        val message = "Update your KYC at sbi-kyc-verify.com immediately to avoid deactivation."
        val urls = extractor.extractUrls(message)
        assertEquals(1, urls.size)
        assertEquals("https://sbi-kyc-verify.com", urls[0])
    }

    @Test
    fun test_extractSpacedDotObfuscation() {
        val message = "Visit verify [dot] online or evil [.] top to complete review."
        val urls = extractor.extractUrls(message)
        assertEquals(2, urls.size)
        assertTrue(urls.contains("https://verify.online"))
        assertTrue(urls.contains("https://evil.top"))
    }
}
