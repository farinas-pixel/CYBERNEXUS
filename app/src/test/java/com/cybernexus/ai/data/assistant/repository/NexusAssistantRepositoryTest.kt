package com.cybernexus.ai.data.assistant.repository

import com.cybernexus.ai.data.assistant.speech.SpeechRecognitionService
import com.cybernexus.ai.data.assistant.tts.TextToSpeechService
import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import com.cybernexus.ai.domain.assistant.model.AssistantTtsError
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NexusAssistantRepositoryTest {

    private class FakeSpeechRecognitionService : SpeechRecognitionService {
        override var isAvailable: Boolean = true

        private val _isListening = MutableStateFlow(false)
        override val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

        private val _partialTranscript = MutableStateFlow("")
        override val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

        private val _finalTranscript = MutableStateFlow<String?>(null)
        override val finalTranscript: StateFlow<String?> = _finalTranscript.asStateFlow()

        private val _rmsLevel = MutableStateFlow(0f)
        override val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

        private val _lastError = MutableStateFlow<AssistantSpeechError?>(null)
        override val lastError: StateFlow<AssistantSpeechError?> = _lastError.asStateFlow()

        var onResultCallback: ((String) -> Unit)? = null
        var onErrorCallback: ((AssistantSpeechError) -> Unit)? = null

        var stopCalled = false
        var cancelCalled = false
        var destroyCalled = false

        override suspend fun startListening(
            onResult: (String) -> Unit,
            onError: (AssistantSpeechError) -> Unit
        ): AssistantResult<Unit> {
            _isListening.value = true
            onResultCallback = onResult
            onErrorCallback = onError
            return AssistantResult.Success(Unit)
        }

        override fun stopListening() {
            stopCalled = true
            _isListening.value = false
        }

        override fun cancel() {
            cancelCalled = true
            _isListening.value = false
        }

        override fun destroy() {
            destroyCalled = true
            _isListening.value = false
        }

        fun triggerSuccess(transcript: String) {
            _isListening.value = false
            _finalTranscript.value = transcript
            onResultCallback?.invoke(transcript)
        }

        fun triggerError(error: AssistantSpeechError) {
            _isListening.value = false
            _lastError.value = error
            onErrorCallback?.invoke(error)
        }
    }

    private class FakeTextToSpeechService : TextToSpeechService {
        private val _isReady = MutableStateFlow(true)
        override val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

        private val _isSpeaking = MutableStateFlow(false)
        override val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

        private val _lastError = MutableStateFlow<AssistantTtsError?>(null)
        override val lastError: StateFlow<AssistantTtsError?> = _lastError.asStateFlow()

        var lastSpokenText: String? = null
        var onDoneCallback: (() -> Unit)? = null
        var stopCalled = false
        var shutdownCalled = false

        override suspend fun speak(
            text: String,
            utteranceId: String,
            onDone: () -> Unit
        ): AssistantResult<Unit> {
            _isSpeaking.value = true
            lastSpokenText = text
            onDoneCallback = onDone
            return AssistantResult.Success(Unit)
        }

        override fun stop() {
            stopCalled = true
            _isSpeaking.value = false
        }

        override fun shutdown() {
            shutdownCalled = true
            _isReady.value = false
            _isSpeaking.value = false
        }

        fun triggerDone() {
            _isSpeaking.value = false
            onDoneCallback?.invoke()
        }

        fun setSpeaking(speaking: Boolean) {
            _isSpeaking.value = speaking
        }
    }

    private lateinit var speechService: FakeSpeechRecognitionService
    private lateinit var ttsService: FakeTextToSpeechService
    private lateinit var repository: NexusAssistantRepositoryImpl

    @Before
    fun setUp() {
        speechService = FakeSpeechRecognitionService()
        ttsService = FakeTextToSpeechService()
        repository = NexusAssistantRepositoryImpl(
            speechService = speechService,
            ttsService = ttsService
        )
    }

    @Test
    fun initialState_isIdle() {
        assertEquals(AssistantVoiceState.IDLE, repository.voiceState.value)
        assertTrue(repository.isSpeechRecognitionAvailable())
        assertFalse(repository.isSpeaking.value)
    }

    @Test
    fun startListening_transitionsToListeningState() = runBlocking {
        val result = repository.startListening(onFinalTranscript = {})

        assertTrue(result is AssistantResult.Success)
        assertEquals(AssistantVoiceState.LISTENING, repository.voiceState.value)
        assertTrue(speechService.isListening.value)
    }

    @Test
    fun startListening_whileTtsSpeaking_haltsTtsBeforeListening() = runBlocking {
        ttsService.setSpeaking(true)
        assertTrue(ttsService.isSpeaking.value)

        repository.startListening(onFinalTranscript = {})

        assertTrue(ttsService.stopCalled)
        assertFalse(ttsService.isSpeaking.value)
        assertEquals(AssistantVoiceState.LISTENING, repository.voiceState.value)
    }

    @Test
    fun startListening_speechCompleted_transitionsToProcessingAndDeliversText() = runBlocking {
        var captured = ""
        repository.startListening(onFinalTranscript = { captured = it })

        speechService.triggerSuccess("Check this phishing email")

        assertEquals(AssistantVoiceState.PROCESSING, repository.voiceState.value)
        assertEquals("Check this phishing email", captured)
    }

    @Test
    fun startListening_speechError_transitionsToErrorState() = runBlocking {
        var errorOccurred: AssistantSpeechError? = null
        repository.startListening(
            onFinalTranscript = {},
            onError = { errorOccurred = it }
        )

        speechService.triggerError(AssistantSpeechError.NoSpeechDetected)

        assertEquals(AssistantVoiceState.ERROR, repository.voiceState.value)
        assertEquals(AssistantSpeechError.NoSpeechDetected, errorOccurred)
    }

    @Test
    fun stopListening_activeSession_transitionsToProcessing() = runBlocking {
        repository.startListening(onFinalTranscript = {})
        assertEquals(AssistantVoiceState.LISTENING, repository.voiceState.value)

        repository.stopListening()

        assertTrue(speechService.stopCalled)
        assertEquals(AssistantVoiceState.PROCESSING, repository.voiceState.value)
    }

    @Test
    fun cancelListening_resetsStateToIdle() = runBlocking {
        repository.startListening(onFinalTranscript = {})
        assertEquals(AssistantVoiceState.LISTENING, repository.voiceState.value)

        repository.cancelListening()

        assertTrue(speechService.cancelCalled)
        assertEquals(AssistantVoiceState.IDLE, repository.voiceState.value)
    }

    @Test
    fun cancelListening_suppressesStaleErrorAndSuccessCallbacks_remainsIdle() = runBlocking {
        var errorDelivered: AssistantSpeechError? = null
        var transcriptDelivered: String? = null

        repository.startListening(
            onFinalTranscript = { transcriptDelivered = it },
            onError = { errorDelivered = it }
        )
        assertEquals(AssistantVoiceState.LISTENING, repository.voiceState.value)

        repository.cancelListening()
        assertEquals(AssistantVoiceState.IDLE, repository.voiceState.value)

        // Simulate asynchronous Android SpeechRecognizer error delivered after cancellation
        speechService.triggerError(AssistantSpeechError.ClientError)
        assertEquals("State must remain IDLE despite delayed speech error", AssistantVoiceState.IDLE, repository.voiceState.value)
        assertNull("Stale onError callback must not be dispatched to listener", errorDelivered)

        // Verify delayed speech result callback is also suppressed
        repository.startListening(
            onFinalTranscript = { transcriptDelivered = it },
            onError = { errorDelivered = it }
        )
        repository.cancelListening()
        speechService.triggerSuccess("Delayed ghost transcript")
        assertEquals("State must remain IDLE despite delayed transcript", AssistantVoiceState.IDLE, repository.voiceState.value)
        assertNull("Stale onFinalTranscript callback must not be dispatched", transcriptDelivered)
    }

    @Test
    fun speak_transitionsToSpeakingAndThenIdleOnCompletion() = runBlocking {
        var playbackFinished = false
        val result = repository.speak(
            text = "Analyzing message for social engineering lures.",
            onDone = { playbackFinished = true }
        )

        assertTrue(result is AssistantResult.Success)
        assertEquals(AssistantVoiceState.SPEAKING, repository.voiceState.value)
        assertTrue(ttsService.isSpeaking.value)

        ttsService.triggerDone()

        assertEquals(AssistantVoiceState.IDLE, repository.voiceState.value)
        assertTrue(playbackFinished)
    }

    @Test
    fun speak_whileListening_cancelsListeningBeforeSpeaking() = runBlocking {
        repository.startListening(onFinalTranscript = {})
        assertTrue(speechService.isListening.value)

        repository.speak("Speaking now")

        assertTrue(speechService.cancelCalled)
        assertEquals(AssistantVoiceState.SPEAKING, repository.voiceState.value)
    }

    @Test
    fun stopSpeaking_haltsActivePlaybackAndResetsToIdle() = runBlocking {
        repository.speak("Active guidance")
        assertEquals(AssistantVoiceState.SPEAKING, repository.voiceState.value)

        repository.stopSpeaking()

        assertTrue(ttsService.stopCalled)
        assertEquals(AssistantVoiceState.IDLE, repository.voiceState.value)
    }

    @Test
    fun stopSpeaking_suppressesStaleDoneCallback() = runBlocking {
        var onDoneCalled = false
        repository.speak(
            text = "Stopping utterance",
            onDone = { onDoneCalled = true }
        )
        assertEquals(AssistantVoiceState.SPEAKING, repository.voiceState.value)

        repository.stopSpeaking()
        assertEquals(AssistantVoiceState.IDLE, repository.voiceState.value)

        // Delayed TTS onDone callback after stop
        ttsService.triggerDone()
        assertEquals(AssistantVoiceState.IDLE, repository.voiceState.value)
        assertFalse("Stale onDone must not execute after stopSpeaking()", onDoneCalled)
    }

    @Test
    fun release_destroysSpeechAndShutsDownTts() {
        repository.release()

        assertTrue(speechService.destroyCalled)
        assertTrue(ttsService.shutdownCalled)
        assertEquals(AssistantVoiceState.IDLE, repository.voiceState.value)
    }
}
