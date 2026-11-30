package com.cybernexus.ai.data.message.analyzer

import com.cybernexus.ai.domain.message.model.DetectedLanguage
import java.util.Locale

/**
 * Deterministic heuristic language detector optimized for scam and fraud communications.
 * Supports English, Tamil (Native Script & Tanglish), Spanish, and French, with mixed-language detection.
 */
class LanguageDetector {

    companion object {
        // Tamil Unicode range: \u0B80 - \u0BFF
        private val TAMIL_SCRIPT_REGEX = Regex("[\u0B80-\u0BFF]")

        // Tanglish (transliterated Tamil) common keywords and markers
        private val TANGLISH_KEYWORDS = setOf(
            "ungaldaiya", "ungal", "ungalukku", "kadavuchol", "panam", "vetri",
            "kattayam", "udane", "kodu", "anuppavum", "petreergal", "kanaku",
            "thodarbu", "peravum", "aagum", "kidaikkum", "pannunga", "pannavum",
            "seiyavum", "seyyavum", "vaazhthukkal", "mudiyathu", "mutriyilum",
            "illaiyel", "anjal", "seyalpaduthavum", "kattanam", "kaipesi"
        )

        // Spanish diacritics & indicators
        private val SPANISH_SPECIAL_CHARS = Regex("[¿¡ñáéíóúÁÉÍÓÚÑ]")
        private val SPANISH_KEYWORDS = setOf(
            "cuenta", "banco", "urgente", "bloqueada", "contraseña", "paquete",
            "haga", "clic", "tarjeta", "pago", "inmediatamente", "estimado",
            "cliente", "seguridad", "verificar", "lotería", "ganador", "actualizar",
            "envío", "premio", "suspensión", "acceso", "código", "favor"
        )

        // French diacritics & indicators
        private val FRENCH_SPECIAL_CHARS = Regex("[œçàèêëîïôùûÀÈÊËÎÏÔÙÛÇ]")
        private val FRENCH_KEYWORDS = setOf(
            "compte", "banque", "urgent", "suspendu", "mot", "passe", "livraison",
            "colis", "cliquez", "immédiatement", "carte", "paiement", "sécurité",
            "vérifier", "veuillez", "votre", "bancaire", "frais", "douane",
            "gagné", "remboursement", "numéro", "bloqué", "tentative"
        )

        // English common keywords
        private val ENGLISH_KEYWORDS = setOf(
            "your", "account", "bank", "urgent", "suspended", "password", "otp",
            "package", "delivery", "click", "verify", "immediate", "immediately",
            "congratulations", "won", "prize", "lottery", "job", "card", "payment"
        )
    }

    /**
     * Evaluates text to identify the primary language and confidence score.
     */
    fun detectLanguage(text: String): Pair<DetectedLanguage, Float> {
        val trimmed = text.trim()
        if (trimmed.isBlank()) {
            return DetectedLanguage.UNKNOWN to 0.0f
        }

        val totalLength = trimmed.length
        val tamilScriptCount = TAMIL_SCRIPT_REGEX.findAll(trimmed).count()
        val tamilScriptRatio = tamilScriptCount.toFloat() / totalLength

        // If high density of native Tamil script
        if (tamilScriptRatio > 0.15f) {
            val containsEnglishWords = containsEnglishWords(trimmed)
            return if (containsEnglishWords && tamilScriptRatio < 0.60f) {
                DetectedLanguage.MIXED to 0.90f
            } else {
                DetectedLanguage.TAMIL to (0.75f + (tamilScriptRatio * 0.25f)).coerceAtMost(0.99f)
            }
        }

        val tokens = tokenize(trimmed)
        if (tokens.isEmpty()) {
            return DetectedLanguage.UNKNOWN to 0.0f
        }

        var tamilScore = 0
        var spanishScore = 0
        var frenchScore = 0
        var englishScore = 0

        // Check character-level indicators
        if (SPANISH_SPECIAL_CHARS.containsMatchIn(trimmed)) {
            spanishScore += 3
        }
        if (FRENCH_SPECIAL_CHARS.containsMatchIn(trimmed)) {
            frenchScore += 3
        }

        // Token matching
        for (token in tokens) {
            if (TANGLISH_KEYWORDS.contains(token)) tamilScore += 2
            if (SPANISH_KEYWORDS.contains(token)) spanishScore += 2
            if (FRENCH_KEYWORDS.contains(token)) frenchScore += 2
            if (ENGLISH_KEYWORDS.contains(token)) englishScore += 1
        }

        val totalScores = listOf(
            DetectedLanguage.TAMIL to tamilScore,
            DetectedLanguage.SPANISH to spanishScore,
            DetectedLanguage.FRENCH to frenchScore,
            DetectedLanguage.ENGLISH to englishScore
        )

        val nonZeroCount = totalScores.count { it.second > 0 }
        val maxScore = totalScores.maxByOrNull { it.second } ?: (DetectedLanguage.UNKNOWN to 0)

        // Detect mixed language (e.g. English + Tanglish or English + French)
        if (nonZeroCount >= 2 && maxScore.second > 0) {
            val secondMax = totalScores.filter { it.first != maxScore.first }.maxByOrNull { it.second }
            if (secondMax != null && secondMax.second >= 2 && (maxScore.second - secondMax.second) <= 2) {
                return DetectedLanguage.MIXED to 0.85f
            }
        }

        return when {
            maxScore.second >= 2 -> {
                val confidence = (0.70f + (maxScore.second * 0.05f)).coerceAtMost(0.98f)
                maxScore.first to confidence
            }
            englishScore > 0 -> DetectedLanguage.ENGLISH to 0.80f
            trimmed.all { it.code in 32..126 } -> DetectedLanguage.ENGLISH to 0.70f
            else -> DetectedLanguage.UNKNOWN to 0.30f
        }
    }

    private fun containsEnglishWords(text: String): Boolean {
        val tokens = tokenize(text)
        return tokens.any { ENGLISH_KEYWORDS.contains(it) }
    }

    private fun tokenize(text: String): List<String> {
        return text.lowercase(Locale.ROOT)
            .split(Regex("[^\\p{L}\\p{Nd}]+"))
            .filter { it.length >= 2 }
    }
}
