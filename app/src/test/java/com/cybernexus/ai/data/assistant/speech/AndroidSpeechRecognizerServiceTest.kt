package com.cybernexus.ai.data.assistant.speech

import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Locale

class AndroidSpeechRecognizerServiceTest {

    private class FakeSpeechClient : SpeechClient {
        override var isReady: Boolean = true
        var listenCalled = false
        var stopCalled = false
        var cancelCalled = false
        var cleanupCalled = false

        var onRmsCallback: ((Float) -> Unit)? = null
        var onPartialCallback: ((String) -> Unit)? = null
        var onFinalCallback: ((String) -> Unit)? = null
        var onErrorCallback: ((AssistantSpeechError) -> Unit)? = null

        override fun listen(
            locale: Locale,
            onRms: (Float) -> Unit,
            onPartial: (String) -> Unit,
            onFinal: (String) -> Unit,
            onError: (AssistantSpeechError) -> Unit
        ) {
            listenCalled = true
            onRmsCallback = onRms
            onPartialCallback = onPartial
            onFinalCallback = onFinal
            onErrorCallback = onError
        }

        override fun stop() {
            stopCalled = true
        }

        override fun cancel() {
            cancelCalled = true
        }

        override fun cleanup() {
            cleanupCalled = true
        }
    }

    private lateinit var fakeClient: FakeSpeechClient
    private lateinit var service: AndroidSpeechRecognizerService

    @Before
    fun setUp() {
        fakeClient = FakeSpeechClient()
        service = AndroidSpeechRecognizerService(fakeClient)
    }

    @Test
    fun startListening_successfulCapture_updatesStateAndFinalTranscript() = runBlocking {
        var deliveredTranscript: String? = null
        val result = service.startListening(
            onResult = { deliveredTranscript = it }
        )

        assertTrue(result is AssistantResult.Success)
        assertTrue(service.isListening.value)
        assertTrue(fakeClient.listenCalled)

        // Simulate RMS audio level update
        fakeClient.onRmsCallback?.invoke(4.5f)
        assertEquals(4.5f, service.rmsLevel.value, 0.001f)

        // Simulate partial result
        fakeClient.onPartialCallback?.invoke("Is this link")
        assertEquals("Is this link", service.partialTranscript.value)

        // Simulate final result
        fakeClient.onFinalCallback?.invoke("Is this link safe?")
        assertFalse(service.isListening.value)
        assertEquals("Is this link safe?", service.finalTranscript.value)
        assertEquals("Is this link safe?", deliveredTranscript)
        assertEquals(0f, service.rmsLevel.value, 0.001f)
    }

    @Test
    fun startListening_serviceUnavailable_returnsFailureImmediately() = runBlocking {
        fakeClient.isReady = false
        var errorDelivered: AssistantSpeechError? = null

        val result = service.startListening(
            onResult = {},
            onError = { errorDelivered = it }
        )

        assertTrue(result is AssistantResult.Failure)
        assertEquals(AssistantSpeechError.SpeechServiceUnavailable, (result as AssistantResult.Failure).speechError)
        assertEquals(AssistantSpeechError.SpeechServiceUnavailable, errorDelivered)
        assertFalse(service.isListening.value)
        assertFalse(fakeClient.listenCalled)
    }

    @Test
    fun startListening_duplicateStartWhileListening_preventsDuplicateSession() = runBlocking {
        val firstResult = service.startListening(onResult = {})
        assertTrue(firstResult is AssistantResult.Success)
        assertTrue(service.isListening.value)

        // Attempt second start while still active
        val secondResult = service.startListening(onResult = {})
        assertTrue(secondResult is AssistantResult.Failure)
        assertEquals(AssistantSpeechError.Busy, (secondResult as AssistantResult.Failure).speechError)
    }

    @Test
    fun startListening_recognitionError_updatesErrorStateAndResetsListening() = runBlocking {
        var errorDelivered: AssistantSpeechError? = null
        service.startListening(
            onResult = {},
            onError = { errorDelivered = it }
        )

        assertTrue(service.isListening.value)

        // Simulate error callback
        fakeClient.onErrorCallback?.invoke(AssistantSpeechError.MicrophonePermissionDenied)
        assertFalse(service.isListening.value)
        assertEquals(AssistantSpeechError.MicrophonePermissionDenied, service.lastError.value)
        assertEquals(AssistantSpeechError.MicrophonePermissionDenied, errorDelivered)
        assertEquals(0f, service.rmsLevel.value, 0.001f)
    }

    @Test
    fun stopListening_activeSession_invokesClientStopAndResetsListening() = runBlocking {
        service.startListening(onResult = {})
        assertTrue(service.isListening.value)

        service.stopListening()
        assertTrue(fakeClient.stopCalled)
        assertFalse(service.isListening.value)
    }

    @Test
    fun cancel_activeSession_resetsListeningAndClearsPartialTranscript() = runBlocking {
        service.startListening(onResult = {})
        fakeClient.onPartialCallback?.invoke("Checking URL...")

        service.cancel()
        assertTrue(fakeClient.cancelCalled)
        assertFalse(service.isListening.value)
        assertEquals("", service.partialTranscript.value)
    }

    @Test
    fun destroy_cleansUpClientAndCancelsActiveSession() = runBlocking {
        service.startListening(onResult = {})
        service.destroy()

        assertTrue(fakeClient.cancelCalled)
        assertTrue(fakeClient.cleanupCalled)
        assertFalse(service.isListening.value)
    }
}
