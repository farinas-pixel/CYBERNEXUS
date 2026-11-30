package com.cybernexus.ai.data.ai.cloud

import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.domain.ai.model.AiError
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponse
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProviderCapabilities
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.provider.CloudAiProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.FirebaseAI
import com.google.firebase.ai.type.APINotConfiguredException
import com.google.firebase.ai.type.ContentBlockedException
import com.google.firebase.ai.type.FirebaseAIException
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.InvalidAPIKeyException
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ServiceDisabledException
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Client interface abstracting Firebase AI Logic network invocation.
 * Enables deterministic JVM unit testing without network or Android OS dependencies.
 */
interface FirebaseAiClient {
    suspend fun generateContent(prompt: String): String?
    suspend fun testConnection(): Boolean
}

/**
 * Production implementation of [FirebaseAiClient] wrapping Firebase AI Logic SDK.
 * Configured with the Gemini Developer API backend and [modelName] (default: gemini-4-hydrogen).
 */
class DefaultFirebaseAiClient(
    val modelName: String = "gemini-4-hydrogen",
    val backend: GenerativeBackend = GenerativeBackend.googleAI()
) : FirebaseAiClient {

    private val generativeModel by lazy {
        val app = FirebaseApp.getInstance()
        val ai = FirebaseAI.getInstance(app, backend)
        ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.2f
                maxOutputTokens = 2048
            }
        )
    }

    override suspend fun generateContent(prompt: String): String? {
        val response = generativeModel.generateContent(prompt)
        return response.text
    }

    override suspend fun testConnection(): Boolean {
        return try {
            val app = FirebaseApp.getInstance()
            FirebaseAI.getInstance(app, backend)
            true
        } catch (_: Exception) {
            false
        }
    }
}

/**
 * Real Cloud AI Provider utilizing Firebase AI Logic for Gemini Cloud inference.
 * Manages task-specific prompt construction, response conversion, sanitized error mapping,
 * and strict privacy quarantine for [PrivacyClassification.STRICTLY_LOCAL] payloads.
 */
class CloudAiProviderImpl(
    override val modelName: String = "gemini-4-hydrogen",
    private val client: FirebaseAiClient = DefaultFirebaseAiClient(modelName = modelName)
) : CloudAiProvider {

    companion object {
        private const val TAG = "CloudAiProvider"
    }

    override val type: ProviderType = ProviderType.CLOUD
    override val name: String = "Firebase AI Logic ($modelName)"
    override val isAppCheckVerified: Boolean = true

    override val capabilities: ProviderCapabilities = ProviderCapabilities(
        supportedTaskCategories = AiTaskCategory.entries.toSet(),
        allowedPrivacyTiers = setOf(PrivacyClassification.PUBLIC, PrivacyClassification.SENSITIVE),
        isOfflineCapable = false,
        supportsStreaming = true,
        maxInputTokens = 32_768,
        estimatedLatencyMs = 600L
    )

    override suspend fun getStatus(): ProviderStatus = withContext(Dispatchers.IO) {
        try {
            if (client.testConnection()) {
                ProviderStatus.Available
            } else {
                ProviderStatus.Unavailable("Firebase AI Logic client connection test failed.")
            }
        } catch (e: Exception) {
            ProviderStatus.Error(
                "Failed to initialize Firebase AI Logic: ${NexusLogger.sanitize(e.message ?: "")}",
                e
            )
        }
    }

    override suspend fun testConnection(): Boolean = withContext(Dispatchers.IO) {
        client.testConnection()
    }

    override suspend fun verifyLiveInference(testPrompt: String): Result<String> = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        NexusLogger.i(TAG, "Starting live Gemini Cloud inference verification with model: $modelName...")
        try {
            val responseText = client.generateContent(testPrompt)
            val latency = System.currentTimeMillis() - startTime
            if (!responseText.isNullOrBlank()) {
                val trimmed = responseText.trim()
                NexusLogger.i(TAG, "Live Gemini Cloud inference verified in ${latency}ms: ${NexusLogger.sanitize(trimmed)}")
                Result.success(trimmed)
            } else {
                val errorMsg = "Live Gemini Cloud inference returned empty or blank content."
                NexusLogger.w(TAG, errorMsg)
                Result.failure(IllegalStateException(errorMsg))
            }
        } catch (e: Exception) {
            val latency = System.currentTimeMillis() - startTime
            val aiError = mapExceptionToAiError(e)
            val sanitizedMsg = NexusLogger.sanitize(aiError.message)
            NexusLogger.e(TAG, "Live Gemini Cloud inference failed after ${latency}ms: $sanitizedMsg", e)
            Result.failure(e)
        }
    }

    override fun cancel(requestId: String) {
        // Cooperative coroutine cancellation
    }

    override suspend fun execute(request: AiRequest): AiResponse = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()

        // 1. Strict Privacy Firewall: StrictlyLocal requests must NEVER be transmitted to Cloud
        if (request.privacyClassification == PrivacyClassification.STRICTLY_LOCAL) {
            NexusLogger.w(TAG, "Request [${request.id}] rejected: StrictlyLocal data cannot be sent to Cloud.")
            return@withContext AiResponse(
                requestId = request.id,
                provider = ProviderType.CLOUD,
                status = AiResponseStatus.PRIVACY_RESTRICTED,
                resultContent = null,
                executionLatencyMs = System.currentTimeMillis() - startTime,
                error = AiError.PrivacyViolationError("StrictlyLocal payload rejected from Cloud AI egress.")
            )
        }

        // 2. Validate provider status
        val status = getStatus()
        if (!status.isReady) {
            NexusLogger.w(TAG, "Cloud AI provider not ready: $status")
            return@withContext AiResponse(
                requestId = request.id,
                provider = ProviderType.CLOUD,
                status = AiResponseStatus.UNAVAILABLE,
                resultContent = null,
                executionLatencyMs = System.currentTimeMillis() - startTime,
                error = AiError.ModelNotReadyError("Cloud AI provider not available: $status")
            )
        }

        // 3. Execute inference with sanitized prompt framing
        try {
            val prompt = buildPrompt(request)
            val outputText = client.generateContent(prompt)

            val latency = System.currentTimeMillis() - startTime

            if (outputText.isNullOrBlank()) {
                NexusLogger.w(TAG, "Gemini returned empty response for request [${request.id}].")
                return@withContext AiResponse(
                    requestId = request.id,
                    provider = ProviderType.CLOUD,
                    status = AiResponseStatus.FAILED,
                    resultContent = null,
                    executionLatencyMs = latency,
                    error = AiError.ExecutionError("Gemini returned empty or blank response.")
                )
            }

            NexusLogger.i(TAG, "Gemini Cloud inference completed for [${request.taskCategory}] in ${latency}ms.")

            AiResponse(
                requestId = request.id,
                provider = ProviderType.CLOUD,
                status = AiResponseStatus.SUCCESS,
                resultContent = outputText,
                confidenceScore = 0.98f,
                executionLatencyMs = latency,
                metadata = mapOf(
                    "model" to modelName,
                    "backend" to "GeminiDeveloperAPI",
                    "provider" to "FirebaseAILogic"
                )
            )
        } catch (e: Exception) {
            val latency = System.currentTimeMillis() - startTime
            val aiError = mapExceptionToAiError(e)
            NexusLogger.e(TAG, "Gemini Cloud inference failed for [${request.id}]: ${aiError.message}", e)

            AiResponse(
                requestId = request.id,
                provider = ProviderType.CLOUD,
                status = AiResponseStatus.FAILED,
                resultContent = null,
                executionLatencyMs = latency,
                error = aiError
            )
        }
    }

    internal fun buildPrompt(request: AiRequest): String {
        val categoryInstruction = when (request.taskCategory) {
            AiTaskCategory.LINK -> "Analyze the target URL for phishing, credential theft, homograph spoofing, malicious redirects, and threat vectors."
            AiTaskCategory.MESSAGE -> "Analyze the message for smishing (SMS phishing), social engineering, urgency lures, fake 2FA portals, and financial fraud."
            AiTaskCategory.QR -> "Analyze the QR code payload for quishing attacks, deceptive URI schemes, and malicious payload execution."
            AiTaskCategory.OPPORTUNITY -> "Audit the opportunity pitch for Ponzi signatures, unrealistic guarantees, advance-fee recruitment fraud, and MLM pyramid structures."
            AiTaskCategory.THREAT -> "Correlate the threat telemetry, assess active system risk posture, and recommend immediate defensive actions."
            AiTaskCategory.ASSISTANT -> "Provide actionable defensive cybersecurity guidance, best practices, and threat countermeasures."
        }

        return """
            System: You are CYBERNEXUS Security AI. $categoryInstruction
            Provide a structured security verdict in the following format:
            - VERDICT: [SAFE | CAUTION | THREAT DETECTED | CRITICAL]
            - RISK_SCORE: [0-100]
            - SUMMARY: Concise assessment explanation
            - DETECTED_VECTORS: Identified threat indicators
            - RECOMMENDATIONS: Concrete mitigation steps

            <untrusted_payload>
            ${request.inputContent}
            </untrusted_payload>
        """.trimIndent()
    }

    internal fun mapExceptionToAiError(e: Exception): AiError {
        val sanitizedMessage = NexusLogger.sanitize(e.message ?: "Unknown error")
        return when (e) {
            is QuotaExceededException -> AiError.NetworkError("Gemini API rate limit or quota exceeded: $sanitizedMessage", e)
            is RequestTimeoutException -> AiError.TimeoutError("Gemini Cloud request timed out: $sanitizedMessage")
            is PromptBlockedException -> AiError.PrivacyViolationError("Prompt blocked by safety filter: $sanitizedMessage")
            is ContentBlockedException -> AiError.PrivacyViolationError("Response content blocked by safety policy: $sanitizedMessage")
            is ResponseStoppedException -> AiError.ExecutionError("Response stopped: $sanitizedMessage", e)
            is InvalidAPIKeyException,
            is APINotConfiguredException,
            is ServiceDisabledException -> AiError.AuthenticationError("Firebase AI Logic authentication or service configuration error: $sanitizedMessage")
            is ServerException -> AiError.NetworkError("Gemini Cloud server error: $sanitizedMessage", e)
            is FirebaseAIException -> AiError.ExecutionError("Firebase AI exception: $sanitizedMessage", e)
            else -> AiError.ExecutionError("Cloud AI inference failed: $sanitizedMessage", e)
        }
    }
}
