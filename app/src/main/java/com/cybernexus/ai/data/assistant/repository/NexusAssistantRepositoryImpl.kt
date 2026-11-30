package com.cybernexus.ai.data.assistant.repository

import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.data.assistant.speech.SpeechRecognitionService
import com.cybernexus.ai.data.assistant.tts.TextToSpeechService
import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import com.cybernexus.ai.domain.assistant.model.AssistantTtsError
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceState
import com.cybernexus.ai.domain.assistant.repository.NexusAssistantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Production implementation of [NexusAssistantRepository].
 * Coordinates native Android speech recognition and Text-to-Speech synthesis
 * with mutually exclusive audio execution to prevent feedback loops.
 */
class NexusAssistantRepositoryImpl(
    private val speechService: SpeechRecognitionService,
    private val ttsService: TextToSpeechService
) : NexusAssistantRepository {

    companion object {
        private const val TAG = "AssistantRepository"
    }

    private val _voiceState = MutableStateFlow(AssistantVoiceState.IDLE)
    override val voiceState: StateFlow<AssistantVoiceState> = _voiceState.asStateFlow()

    @Volatile
    private var activeListeningSessionId: Long = 0L

    @Volatile
    private var activeSpeechSessionId: Long = 0L

    override val rmsLevel: StateFlow<Float> = speechService.rmsLevel
    override val partialTranscript: StateFlow<String> = speechService.partialTranscript
    override val isTtsReady: StateFlow<Boolean> = ttsService.isReady
    override val isSpeaking: StateFlow<Boolean> = ttsService.isSpeaking
    override val lastSpeechError: StateFlow<AssistantSpeechError?> = speechService.lastError
    override val lastTtsError: StateFlow<AssistantTtsError?> = ttsService.lastError

    override fun isSpeechRecognitionAvailable(): Boolean = speechService.isAvailable

    override suspend fun startListening(
        onFinalTranscript: (String) -> Unit,
        onError: (AssistantSpeechError) -> Unit
    ): AssistantResult<Unit> {
        // Enforce mutual exclusivity: halt TTS output before opening microphone
        if (ttsService.isSpeaking.value) {
            NexusLogger.i(TAG, "Halting active speech playback prior to opening microphone.")
            ttsService.stop()
        }

        val sessionId = ++activeListeningSessionId
        _voiceState.value = AssistantVoiceState.LISTENING

        val result = speechService.startListening(
            onResult = { transcript ->
                if (activeListeningSessionId == sessionId) {
                    _voiceState.value = AssistantVoiceState.PROCESSING
                    NexusLogger.i(TAG, "Speech captured successfully (${transcript.length} chars).")
                    onFinalTranscript(transcript)
                } else {
                    NexusLogger.d(TAG, "Discarded stale onResult speech callback for cancelled session $sessionId")
                }
            },
            onError = { error ->
                if (activeListeningSessionId == sessionId) {
                    _voiceState.value = AssistantVoiceState.ERROR
                    NexusLogger.w(TAG, "Speech listening error: $error")
                    onError(error)
                } else {
                    NexusLogger.d(TAG, "Discarded stale onError speech callback for cancelled session $sessionId")
                }
            }
        )

        if (result is AssistantResult.Failure) {
            if (activeListeningSessionId == sessionId) {
                _voiceState.value = AssistantVoiceState.ERROR
            }
        }

        return result
    }

    override fun stopListening() {
        speechService.stopListening()
        if (_voiceState.value == AssistantVoiceState.LISTENING) {
            _voiceState.value = AssistantVoiceState.PROCESSING
        }
    }

    override fun cancelListening() {
        activeListeningSessionId++
        speechService.cancel()
        _voiceState.value = AssistantVoiceState.IDLE
    }

    override suspend fun speak(
        text: String,
        utteranceId: String,
        onDone: () -> Unit
    ): AssistantResult<Unit> = speak(text, utteranceId, onDone, null)

    override suspend fun speak(
        text: String,
        utteranceId: String,
        onDone: () -> Unit,
        onError: ((AssistantTtsError) -> Unit)?
    ): AssistantResult<Unit> {
        // Enforce mutual exclusivity: cancel listening before starting speech output
        if (speechService.isListening.value) {
            speechService.cancel()
        }

        val speechId = ++activeSpeechSessionId
        _voiceState.value = AssistantVoiceState.SPEAKING

        val result = ttsService.speak(
            text = text,
            utteranceId = utteranceId,
            onDone = {
                if (activeSpeechSessionId == speechId) {
                    _voiceState.value = AssistantVoiceState.IDLE
                    onDone()
                } else {
                    NexusLogger.d(TAG, "Discarded stale TTS onDone callback for cancelled speech session $speechId")
                }
            },
            onError = { err ->
                if (activeSpeechSessionId == speechId) {
                    _voiceState.value = AssistantVoiceState.ERROR
                    onError?.invoke(err)
                } else {
                    NexusLogger.d(TAG, "Discarded stale TTS onError callback for cancelled speech session $speechId")
                }
            }
        )

        if (result is AssistantResult.Failure) {
            if (activeSpeechSessionId == speechId) {
                _voiceState.value = AssistantVoiceState.ERROR
            }
        }

        return result
    }

    override fun stopSpeaking() {
        activeSpeechSessionId++
        ttsService.stop()
        if (_voiceState.value == AssistantVoiceState.SPEAKING) {
            _voiceState.value = AssistantVoiceState.IDLE
        }
    }

    override fun release() {
        activeListeningSessionId++
        activeSpeechSessionId++
        speechService.destroy()
        ttsService.shutdown()
        _voiceState.value = AssistantVoiceState.IDLE
    }
}
