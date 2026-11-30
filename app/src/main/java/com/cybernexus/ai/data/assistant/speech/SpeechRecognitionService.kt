package com.cybernexus.ai.data.assistant.speech

import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import kotlinx.coroutines.flow.StateFlow

/**
 * Service contract abstracting speech-to-text recognition and audio decibel telemetry.
 */
interface SpeechRecognitionService {

    /**
     * True if the underlying device supports speech recognition services.
     */
    val isAvailable: Boolean

    /**
     * True if the microphone is actively capturing speech input.
     */
    val isListening: StateFlow<Boolean>

    /**
     * Real-time stream of partial recognized text during active speech.
     */
    val partialTranscript: StateFlow<String>

    /**
     * Final recognized speech transcript from the most recent session.
     */
    val finalTranscript: StateFlow<String?>

    /**
     * Real-time audio root-mean-square (RMS) decibel level for driving UI visualizers.
     */
    val rmsLevel: StateFlow<Float>

    /**
     * The most recent speech recognition error, if any.
     */
    val lastError: StateFlow<AssistantSpeechError?>

    /**
     * Initiates speech recognition session.
     * Must be invoked ONLY after explicit user activation.
     */
    suspend fun startListening(
        onResult: (String) -> Unit,
        onError: (AssistantSpeechError) -> Unit = {}
    ): AssistantResult<Unit>

    /**
     * Gracefully signals the end of speech, awaiting final transcription results.
     */
    fun stopListening()

    /**
     * Cancels active recognition immediately and discards partial data.
     */
    fun cancel()

    /**
     * Releases speech recognition resources and unbinds system listeners.
     */
    fun destroy()
}
