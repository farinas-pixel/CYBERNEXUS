package com.cybernexus.ai.data.message

import com.cybernexus.ai.data.message.analyzer.LanguageDetector
import com.cybernexus.ai.domain.message.model.DetectedLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageDetectorTest {

    private val detector = LanguageDetector()

    @Test
    fun test_detectEnglish() {
        val message = "Your bank account has been suspended due to unauthorized access. Please verify your identity."
        val (lang, conf) = detector.detectLanguage(message)
        assertEquals(DetectedLanguage.ENGLISH, lang)
        assertTrue(conf >= 0.70f)
    }

    @Test
    fun test_detectTamilNativeScript() {
        val message = "உங்கள் வங்கி கணக்கு முடக்கப்பட்டுள்ளது. உடனடியாக சரிபார்க்கவும்."
        val (lang, conf) = detector.detectLanguage(message)
        assertEquals(DetectedLanguage.TAMIL, lang)
        assertTrue(conf >= 0.80f)
    }

    @Test
    fun test_detectTanglishTransliteratedTamil() {
        val message = "Ungal kanaku udane thodarbu kollavum panam kattayam anuppavum illaiyel mudakkappadum."
        val (lang, conf) = detector.detectLanguage(message)
        assertEquals(DetectedLanguage.TAMIL, lang)
        assertTrue(conf >= 0.70f)
    }

    @Test
    fun test_detectSpanish() {
        val message = "Estimado cliente, su cuenta ha sido bloqueada. Ingrese su contraseña inmediatamente para verificar."
        val (lang, conf) = detector.detectLanguage(message)
        assertEquals(DetectedLanguage.SPANISH, lang)
        assertTrue(conf >= 0.75f)
    }

    @Test
    fun test_detectFrench() {
        val message = "Votre compte bancaire a été suspendu pour des raisons de sécurité. Veuillez cliquer pour régulariser."
        val (lang, conf) = detector.detectLanguage(message)
        assertEquals(DetectedLanguage.FRENCH, lang)
        assertTrue(conf >= 0.75f)
    }

    @Test
    fun test_detectMixedLanguage() {
        val message = "Dear user, உங்கள் OTP கடவுச்சொல் confidential. Do not share with anyone."
        val (lang, conf) = detector.detectLanguage(message)
        assertTrue(lang == DetectedLanguage.MIXED || lang == DetectedLanguage.TAMIL)
        assertTrue(conf >= 0.70f)
    }

    @Test
    fun test_emptyAndBlankText() {
        val (lang, conf) = detector.detectLanguage("   ")
        assertEquals(DetectedLanguage.UNKNOWN, lang)
        assertEquals(0.0f, conf, 0.01f)
    }
}
