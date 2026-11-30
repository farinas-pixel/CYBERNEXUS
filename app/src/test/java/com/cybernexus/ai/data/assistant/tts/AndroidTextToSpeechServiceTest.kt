package com.cybernexus.ai.data.assistant.tts

import android.media.AudioManager
import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantTtsError
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AndroidTextToSpeechServiceTest {

    private class FakeTtsClient : TtsClient {
        var shouldFailInit = false
        var initCalled = false
        var speakCalled = false
        var stopCalled = false
        var releaseCalled = false

        var lastSpokenText: String? = null
        var lastUtteranceId: String? = null

        var onReadyCallback: (() -> Unit)? = null
        var onInitErrorCallback: ((AssistantTtsError) -> Unit)? = null

        var onStartCallback: (() -> Unit)? = null
        var onDoneCallback: (() -> Unit)? = null
        var onSpeakErrorCallback: ((AssistantTtsError) -> Unit)? = null
        private var audioFocusLossCallback: ((Int) -> Unit)? = null

        override fun setOnAudioFocusLossListener(listener: (Int) -> Unit) {
            audioFocusLossCallback = listener
        }

        fun simulateAudioFocusLoss(focusChange: Int) {
            stopCalled = true
            audioFocusLossCallback?.invoke(focusChange)
        }

        override fun init(onReady: () -> Unit, onError: (AssistantTtsError) -> Unit) {
            initCalled = true
            onReadyCallback = onReady
            onInitErrorCallback = onError
            if (shouldFailInit) {
                onError(AssistantTtsError.InitializationFailed)
            } else {
                onReady()
            }
        }

        override fun speak(
            text: String,
            utteranceId: String,
            onStart: () -> Unit,
            onDone: () -> Unit,
            onError: (AssistantTtsError) -> Unit
        ) {
            speakCalled = true
            lastSpokenText = text
            lastUtteranceId = utteranceId
            onStartCallback = onStart
            onDoneCallback = onDone
            onSpeakErrorCallback = onError
        }

        override fun stop() {
            stopCalled = true
        }

        override fun release() {
            releaseCalled = true
        }
    }

    private lateinit var fakeClient: FakeTtsClient
    private lateinit var service: AndroidTextToSpeechService

    @Before
    fun setUp() {
        fakeClient = FakeTtsClient()
        service = AndroidTextToSpeechService(fakeClient)
    }

    @Test
    fun init_successfulEngineStart_setsIsReadyTrue() {
        assertTrue(fakeClient.initCalled)
        assertTrue(service.isReady.value)
        assertNull(service.lastError.value)
    }

    @Test
    fun init_engineFailure_setsIsReadyFalseAndRecordsError() {
        val failingClient = FakeTtsClient().apply { shouldFailInit = true }
        val failingService = AndroidTextToSpeechService(failingClient)

        assertFalse(failingService.isReady.value)
        assertEquals(AssistantTtsError.InitializationFailed, failingService.lastError.value)
    }

    @Test
    fun speak_validText_dispatchesToClientAndTransitionsSpeakingState() = runBlocking {
        var speechFinished = false
        val result = service.speak(
            text = "Phishing threat detected. Do not click.",
            utteranceId = "utt-1",
            onDone = { speechFinished = true }
        )

        assertTrue(result is AssistantResult.Success)
        assertTrue(fakeClient.speakCalled)
        assertEquals("Phishing threat detected. Do not click.", fakeClient.lastSpokenText)
        assertEquals("utt-1", fakeClient.lastUtteranceId)
        assertTrue(service.isSpeaking.value)

        // Simulate playback completion
        fakeClient.onDoneCallback?.invoke()
        assertFalse(service.isSpeaking.value)
        assertTrue(speechFinished)
    }

    @Test
    fun speak_blankText_completesImmediatelyWithoutDispatch() = runBlocking {
        var speechFinished = false
        val result = service.speak(
            text = "   ",
            onDone = { speechFinished = true }
        )

        assertTrue(result is AssistantResult.Success)
        assertFalse(fakeClient.speakCalled)
        assertFalse(service.isSpeaking.value)
        assertTrue(speechFinished)
    }

    @Test
    fun speak_whenNotReady_returnsFailure() = runBlocking {
        val unreadyClient = FakeTtsClient().apply { shouldFailInit = true }
        val unreadyService = AndroidTextToSpeechService(unreadyClient)

        val result = unreadyService.speak("Test text")
        assertTrue(result is AssistantResult.Failure)
        assertEquals(AssistantTtsError.InitializationFailed, (result as AssistantResult.Failure).ttsError)
    }

    @Test
    fun speak_synthesisError_resetsSpeakingAndRecordsError() = runBlocking {
        service.speak("Analyzing link security")
        assertTrue(service.isSpeaking.value)

        // Simulate synthesis error
        fakeClient.onSpeakErrorCallback?.invoke(AssistantTtsError.SynthesisError("Track error", -1))
        assertFalse(service.isSpeaking.value)
        assertTrue(service.lastError.value is AssistantTtsError.SynthesisError)
    }

    @Test
    fun stop_activeSpeaking_invokesClientStopAndResetsSpeaking() = runBlocking {
        service.speak("Long guidance speech")
        assertTrue(service.isSpeaking.value)

        service.stop()
        assertTrue(fakeClient.stopCalled)
        assertFalse(service.isSpeaking.value)
    }

    @Test
    fun shutdown_releasesClientAndClearsState() = runBlocking {
        service.speak("Active speech")
        service.shutdown()

        assertTrue(fakeClient.stopCalled)
        assertTrue(fakeClient.releaseCalled)
        assertFalse(service.isReady.value)
        assertFalse(service.isSpeaking.value)
    }

    @Test
    fun handleAudioFocusLoss_permanentLoss_stopsSpeechAndResetsSpeakingState() = runBlocking {
        service.speak("Critical alert: ransomware activity detected.")
        assertTrue(service.isSpeaking.value)

        fakeClient.simulateAudioFocusLoss(AudioManager.AUDIOFOCUS_LOSS)

        assertTrue("Client stop must be invoked upon permanent audio focus loss", fakeClient.stopCalled)
        assertFalse("isSpeaking must reset to false immediately upon focus loss", service.isSpeaking.value)
    }

    @Test
    fun handleAudioFocusLoss_transientLoss_stopsSpeechAndResetsSpeakingState() = runBlocking {
        service.speak("Phishing link assessment in progress.")
        assertTrue(service.isSpeaking.value)

        fakeClient.simulateAudioFocusLoss(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)

        assertTrue("Client stop must be invoked upon transient audio focus loss", fakeClient.stopCalled)
        assertFalse("isSpeaking must reset to false immediately upon transient focus loss", service.isSpeaking.value)
    }

    @Test
    fun handleAudioFocusLoss_transientCanDuck_stopsSpeechRatherThanDucking() = runBlocking {
        service.speak("Zero-day vulnerability explanation.")
        assertTrue(service.isSpeaking.value)

        // Cybersecurity guidance must never duck or become inaudible; it must safely stop
        fakeClient.simulateAudioFocusLoss(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK)

        assertTrue("Client stop must be invoked upon transient can duck focus loss", fakeClient.stopCalled)
        assertFalse("isSpeaking must reset to false rather than continuing inaudibly", service.isSpeaking.value)
    }

    @Test
    fun handleAudioFocusLoss_whenNoSpeechActive_safelyRemainsIdle() {
        assertFalse(service.isSpeaking.value)

        fakeClient.simulateAudioFocusLoss(AudioManager.AUDIOFOCUS_LOSS)

        assertFalse(service.isSpeaking.value)
        assertTrue(fakeClient.stopCalled)
    }

    @Test
    fun handleAudioFocusLoss_repeatedLossCallbacks_isIdempotent() = runBlocking {
        service.speak("Simultaneous security query guidance.")
        assertTrue(service.isSpeaking.value)

        fakeClient.simulateAudioFocusLoss(AudioManager.AUDIOFOCUS_LOSS)
        assertFalse(service.isSpeaking.value)

        // Repeated loss event must be completely safe and idempotent
        fakeClient.simulateAudioFocusLoss(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        assertFalse(service.isSpeaking.value)

        fakeClient.simulateAudioFocusLoss(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK)
        assertFalse(service.isSpeaking.value)
    }

    @Test
    fun handleAudioFocusLoss_staleCompletionCallbackAfterInterruption_isDiscarded() = runBlocking {
        var speechCompletionInvoked = false
        service.speak(
            text = "Guaranteed profit Ponzi scheme audit.",
            onDone = { speechCompletionInvoked = true }
        )
        assertTrue(service.isSpeaking.value)

        // Focus loss occurs mid-speech
        fakeClient.simulateAudioFocusLoss(AudioManager.AUDIOFOCUS_LOSS)
        assertFalse(service.isSpeaking.value)

        // Late completion callback arrives from interrupted platform TTS engine
        fakeClient.onDoneCallback?.invoke()

        assertFalse("Stale onDone callback must NOT execute client completion callback", speechCompletionInvoked)
        assertFalse("Stale onDone callback must NOT restore speaking state", service.isSpeaking.value)
    }

    @Test
    fun handleAudioFocusLoss_staleStartCallbackAfterInterruption_isDiscarded() = runBlocking {
        service.speak("Delayed startup synthesis speech.")
        assertTrue(service.isSpeaking.value)

        fakeClient.simulateAudioFocusLoss(AudioManager.AUDIOFOCUS_LOSS)
        assertFalse(service.isSpeaking.value)

        // Late onStart callback arrives after focus loss
        fakeClient.onStartCallback?.invoke()

        assertFalse("Stale onStart callback must NOT restore speaking state after focus loss", service.isSpeaking.value)
    }
}
