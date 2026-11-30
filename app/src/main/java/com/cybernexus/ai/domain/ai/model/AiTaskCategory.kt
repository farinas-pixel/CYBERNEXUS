package com.cybernexus.ai.domain.ai.model

/**
 * Functional cybersecurity and opportunity intelligence task categories.
 */
enum class AiTaskCategory {
    /**
     * URL phishing, homoglyph attack, punycode, malicious redirect detection.
     */
    LINK,

    /**
     * SMS/IM phishing (smishing), urgency lures, credential harvesting.
     */
    MESSAGE,

    /**
     * Quishing defense, malicious URI scheme analysis, payload unpacking.
     */
    QR,

    /**
     * Investment scams, Ponzi scheme detection, recruitment fraud X-ray.
     */
    OPPORTUNITY,

    /**
     * Multi-vector attack correlation & device posture anomaly detection.
     */
    THREAT,

    /**
     * Interactive conversational cybersecurity advisor.
     */
    ASSISTANT
}
