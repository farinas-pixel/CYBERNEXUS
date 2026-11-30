package com.cybernexus.ai.domain.ai.model

/**
 * Structured error details when AI execution fails or is restricted.
 */
sealed class AiError(val message: String, val cause: Throwable? = null) {
    class NetworkError(msg: String, cause: Throwable? = null) : AiError(msg, cause)
    class PrivacyViolationError(msg: String) : AiError(msg)
    class ModelNotReadyError(msg: String) : AiError(msg)
    class UnsupportedDeviceError(msg: String) : AiError(msg)
    class TimeoutError(msg: String) : AiError(msg)
    class AuthenticationError(msg: String) : AiError(msg)
    class ExecutionError(msg: String, cause: Throwable? = null) : AiError(msg, cause)
}
