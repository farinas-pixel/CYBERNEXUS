package com.cybernexus.ai.domain.ai.model

/**
 * Strict data privacy classification levels enforcing architectural egress boundaries.
 */
enum class PrivacyClassification {
    /**
     * Public URLs, general security definitions, non-confidential queries.
     * Can route through any provider tier (Cloud, On-Device, or Local).
     */
    PUBLIC,

    /**
     * Semi-private contextual information.
     * Cloud processing permitted with encrypted transport and sanitized payload.
     */
    SENSITIVE,

    /**
     * Highly confidential: user credentials, private messages, tokens, financial details,
     * internal IP targets, or Air-Gapped Mode.
     * INVIOLABLE INVARIANT: CLOUD ROUTING IS PERMANENTLY FORBIDDEN, EVEN ON FALLBACK.
     */
    STRICTLY_LOCAL
}
