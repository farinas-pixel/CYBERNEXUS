package com.cybernexus.ai.domain.assistant.repository

import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import com.cybernexus.ai.domain.assistant.model.AssistantTtsError
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceState
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

/**
 * Clean Architecture repository contract governing Nexus AI Assistant voice input,
 * speech synthesis output, audio-level monitoring, and lifecycle management.
 *
 * Implements strict security and privacy boundaries:
 * - Zero unauthorized or background microphone recording.
 * - Explicit user-controlled activation.
 * - Zero raw audio storage.
 * - Pure Kotlin abstractions decoupled from Android UI or framework internals.
 */
interface NexusAssistantRepository {

    /**
     * Active state of the voice assistant lifecycle (IDLE, LISTENING, PROCESSING, SPEAKING, ERROR).
     */
    val voiceState: StateFlow<AssistantVoiceState>

    /**
     * Normalized audio input decibel level (RMS) for driving reactive UI visualizers.
     */
    val rmsLevel: StateFlow<Float>

    /**
     * Real-time partial transcript streaming while the user is actively speaking.
     */
    val partialTranscript: StateFlow<String>

    /**
     * Indicates whether the on-device Text-to-Speech engine is initialized and ready.
     */
    val isTtsReady: StateFlow<Boolean>

    /**
     * Indicates whether the assistant is actively speaking an audio response.
     */
    val isSpeaking: StateFlow<Boolean>

    /**
     * Last encountered speech recognition error, if any.
     */
    val lastSpeechError: StateFlow<AssistantSpeechError?>

    /**
     * Last encountered TTS synthesis error, if any.
     */
    val lastTtsError: StateFlow<AssistantTtsError?>

    /**
     * Verifies if native speech recognition services are installed and available on this device.
     */
    fun isSpeechRecognitionAvailable(): Boolean

    /**
     * Initiates voice listening session.
     * Starts ONLY after explicit user activation.
     * Automatically stops active TTS playback prior to opening the microphone to prevent self-pickup.
     */
    suspend fun startListening(
        onFinalTranscript: (String) -> Unit,
        onError: (AssistantSpeechError) -> Unit = {}
    ): AssistantResult<Unit>

    /**
     * Gracefully finishes speech listening and requests final transcription.
     */
    fun stopListening()

    /**
     * Aborts active speech listening immediately, discarding partial results.
     */
    fun cancelListening()

    /**
     * Synthesizes and plays the provided defensive guidance text via Text-to-Speech.
     * Automatically stops any active speech recognition prior to speaking.
     */
    suspend fun speak(
        text: String,
        utteranceId: String = UUID.randomUUID().toString(),
        onDone: () -> Unit = {}
    ): AssistantResult<Unit>

    /**
     * Synthesizes and plays defensive guidance text with explicit error notification.
     */
    suspend fun speak(
        text: String,
        utteranceId: String = UUID.randomUUID().toString(),
        onDone: () -> Unit = {},
        onError: ((AssistantTtsError) -> Unit)? = null
    ): AssistantResult<Unit> = speak(text, utteranceId, onDone)

    /**
     * Immediately interrupts and halts active speech playback.
     */
    fun stopSpeaking()

    /**
     * Releases audio focus, shuts down TTS, and destroys speech recognizer resources.
     */
    fun release()
}
