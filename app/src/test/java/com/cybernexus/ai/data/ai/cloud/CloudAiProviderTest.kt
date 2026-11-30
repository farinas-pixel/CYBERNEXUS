package com.cybernexus.ai.data.ai.cloud

import com.cybernexus.ai.domain.ai.model.AiError
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.AiTaskCategory
import com.cybernexus.ai.domain.ai.model.PrivacyClassification
import com.cybernexus.ai.domain.ai.model.ProviderStatus
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.google.firebase.ai.type.InvalidAPIKeyException
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CloudAiProviderTest {

    private class FakeFirebaseAiClient(
        var responseContent: String? = "VERDICT: SAFE\nRISK_SCORE: 10\nSUMMARY: Verified authentic destination.",
        var connectionHealthy: Boolean = true,
        var exceptionToThrow: Exception? = null
    ) : FirebaseAiClient {

        var generateContentCalledCount: Int = 0
        var lastPromptReceived: String? = null

        override suspend fun generateContent(prompt: String): String? {
            generateContentCalledCount++
            lastPromptReceived = prompt
            exceptionToThrow?.let { throw it }
            return responseContent
        }

        override suspend fun testConnection(): Boolean = connectionHealthy
    }

    @Test
    fun test_providerMetadata() {
        val client = FakeFirebaseAiClient()
        val provider = CloudAiProviderImpl(modelName = "gemini-4-hydrogen", client = client)

        assertEquals(ProviderType.CLOUD, provider.type)
        assertEquals("gemini-4-hydrogen", provider.modelName)
        assertEquals("Firebase AI Logic (gemini-4-hydrogen)", provider.name)
        assertTrue(provider.isAppCheckVerified)
        assertFalse(provider.capabilities.isOfflineCapable)
        assertTrue(provider.capabilities.supportedTaskCategories.contains(AiTaskCategory.LINK))
    }

    @Test
    fun test_strictlyLocal_rejectedWithoutCallingClient() = runBlocking {
        val client = FakeFirebaseAiClient()
        val provider = CloudAiProviderImpl(client = client)

        val request = AiRequest(
            taskCategory = AiTaskCategory.MESSAGE,
            inputContent = "Password is superSecret123!",
            privacyClassification = PrivacyClassification.STRICTLY_LOCAL
        )

        val response = provider.execute(request)

        assertEquals(AiResponseStatus.PRIVACY_RESTRICTED, response.status)
        assertTrue(response.error is AiError.PrivacyViolationError)
        assertEquals(0, client.generateContentCalledCount)
    }

    @Test
    fun test_successfulInferenceResponseMapping() = runBlocking {
        val client = FakeFirebaseAiClient(responseContent = "VERDICT: CRITICAL\nRISK_SCORE: 95\nSUMMARY: Credential Harvester.")
        val provider = CloudAiProviderImpl(modelName = "gemini-4-hydrogen", client = client)

        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://paypal-security-verification.badsite.com",
            privacyClassification = PrivacyClassification.SENSITIVE
        )

        val response = provider.execute(request)

        assertEquals(AiResponseStatus.SUCCESS, response.status)
        assertEquals(ProviderType.CLOUD, response.provider)
        assertEquals("VERDICT: CRITICAL\nRISK_SCORE: 95\nSUMMARY: Credential Harvester.", response.resultContent)
        assertEquals(0.98f, response.confidenceScore, 0.001f)
        assertEquals("gemini-4-hydrogen", response.metadata["model"])
        assertEquals("GeminiDeveloperAPI", response.metadata["backend"])
        assertEquals("FirebaseAILogic", response.metadata["provider"])
        assertEquals(1, client.generateContentCalledCount)
    }

    @Test
    fun test_emptyResponseHandling() = runBlocking {
        val client = FakeFirebaseAiClient(responseContent = "")
        val provider = CloudAiProviderImpl(client = client)

        val request = AiRequest(
            taskCategory = AiTaskCategory.LINK,
            inputContent = "https://test.com"
        )

        val response = provider.execute(request)

        assertEquals(AiResponseStatus.FAILED, response.status)
        assertTrue(response.error is AiError.ExecutionError)
        assertTrue(response.error!!.message.contains("empty or blank"))
    }

    private inline fun <reified T : Exception> createFirebaseException(message: String): T {
        for (constructor in T::class.java.declaredConstructors) {
            try {
                constructor.isAccessible = true
                val params = constructor.parameterTypes.map { paramType ->
                    when {
                        paramType == String::class.java -> message
                        paramType == java.lang.Integer.TYPE -> 0
                        paramType == java.lang.Long.TYPE -> 0L
                        paramType == java.lang.Boolean.TYPE -> false
                        List::class.java.isAssignableFrom(paramType) -> emptyList<Any>()
                        Throwable::class.java.isAssignableFrom(paramType) -> null
                        else -> null
                    }
                }.toTypedArray()
                val instance = constructor.newInstance(*params)
                if (instance is T) return instance
            } catch (_: Exception) {
                // Try next constructor
            }
        }
        throw IllegalStateException("Could not instantiate ${T::class.java.name}")
    }

    @Test
    fun test_quotaExceededException_mappedToNetworkError() = runBlocking {
        val client = FakeFirebaseAiClient(exceptionToThrow = createFirebaseException<QuotaExceededException>("Resource has been exhausted (e.g. check quota)."))
        val provider = CloudAiProviderImpl(client = client)

        val request = AiRequest(taskCategory = AiTaskCategory.LINK, inputContent = "https://test.com")
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.FAILED, response.status)
        assertTrue(response.error is AiError.NetworkError)
        assertTrue(response.error!!.message.contains("rate limit or quota exceeded"))
    }

    @Test
    fun test_requestTimeoutException_mappedToTimeoutError() = runBlocking {
        val client = FakeFirebaseAiClient(exceptionToThrow = createFirebaseException<RequestTimeoutException>("The socket timed out."))
        val provider = CloudAiProviderImpl(client = client)

        val request = AiRequest(taskCategory = AiTaskCategory.LINK, inputContent = "https://test.com")
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.FAILED, response.status)
        assertTrue(response.error is AiError.TimeoutError)
    }

    @Test
    fun test_promptBlockedException_mappedToPrivacyViolationError() = runBlocking {
        val client = FakeFirebaseAiClient(exceptionToThrow = createFirebaseException<PromptBlockedException>("Blocked by safety policy."))
        val provider = CloudAiProviderImpl(client = client)

        val request = AiRequest(taskCategory = AiTaskCategory.MESSAGE, inputContent = "bad text")
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.FAILED, response.status)
        assertTrue(response.error is AiError.PrivacyViolationError)
    }

    @Test
    fun test_invalidApiKeyException_mappedToAuthenticationError() = runBlocking {
        val client = FakeFirebaseAiClient(exceptionToThrow = createFirebaseException<InvalidAPIKeyException>("API Key not valid."))
        val provider = CloudAiProviderImpl(client = client)

        val request = AiRequest(taskCategory = AiTaskCategory.LINK, inputContent = "https://test.com")
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.FAILED, response.status)
        assertTrue(response.error is AiError.AuthenticationError)
    }

    @Test
    fun test_serverException_mappedToNetworkError() = runBlocking {
        val client = FakeFirebaseAiClient(exceptionToThrow = createFirebaseException<ServerException>("Internal server error 500."))
        val provider = CloudAiProviderImpl(client = client)

        val request = AiRequest(taskCategory = AiTaskCategory.LINK, inputContent = "https://test.com")
        val response = provider.execute(request)

        assertEquals(AiResponseStatus.FAILED, response.status)
        assertTrue(response.error is AiError.NetworkError)
    }

    @Test
    fun test_buildPrompt_wrapsUntrustedPayload() {
        val client = FakeFirebaseAiClient()
        val provider = CloudAiProviderImpl(client = client)

        val request = AiRequest(
            taskCategory = AiTaskCategory.OPPORTUNITY,
            inputContent = "Guaranteed 500% profit daily"
        )

        val prompt = provider.buildPrompt(request)

        assertTrue(prompt.contains("Audit the opportunity pitch"))
        assertTrue(prompt.contains("<untrusted_payload>"))
        assertTrue(prompt.contains("Guaranteed 500% profit daily"))
        assertTrue(prompt.contains("</untrusted_payload>"))
    }

    @Test
    fun test_providerStatus_whenConnectionFails() = runBlocking {
        val client = FakeFirebaseAiClient(connectionHealthy = false)
        val provider = CloudAiProviderImpl(client = client)

        val status = provider.getStatus()

        assertFalse(status.isReady)
        assertTrue(status is ProviderStatus.Unavailable)
    }

    @Test
    fun test_verifyLiveInference_success() = runBlocking {
        val client = FakeFirebaseAiClient(responseContent = "PONG")
        val provider = CloudAiProviderImpl(client = client)

        val result = provider.verifyLiveInference("Ping")

        assertTrue(result.isSuccess)
        assertEquals("PONG", result.getOrNull())
        assertEquals(1, client.generateContentCalledCount)
        assertEquals("Ping", client.lastPromptReceived)
    }

    @Test
    fun test_verifyLiveInference_emptyResponse_returnsFailure() = runBlocking {
        val client = FakeFirebaseAiClient(responseContent = "   ")
        val provider = CloudAiProviderImpl(client = client)

        val result = provider.verifyLiveInference("Ping")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalStateException)
    }

    @Test
    fun test_verifyLiveInference_exception_returnsFailure() = runBlocking {
        val client = FakeFirebaseAiClient(exceptionToThrow = RuntimeException("Network timeout"))
        val provider = CloudAiProviderImpl(client = client)

        val result = provider.verifyLiveInference("Ping")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is RuntimeException)
    }
}
