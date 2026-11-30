package com.cybernexus.ai.data.assistant.tts

import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantTtsError
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

/**
 * Service contract governing speech synthesis, audio focus, and utterance tracking.
 */
interface TextToSpeechService {

    /**
     * True when the on-device synthesis engine is successfully initialized.
     */
    val isReady: StateFlow<Boolean>

    /**
     * True while the speaker is outputting synthesized voice audio.
     */
    val isSpeaking: StateFlow<Boolean>

    /**
     * Most recent synthesis or engine error, if any.
     */
    val lastError: StateFlow<AssistantTtsError?>

    /**
     * Synthesizes and plays the provided guidance text.
     */
    suspend fun speak(
        text: String,
        utteranceId: String = UUID.randomUUID().toString(),
        onDone: () -> Unit = {}
    ): AssistantResult<Unit>

    /**
     * Synthesizes and plays the provided guidance text with explicit error notification.
     */
    suspend fun speak(
        text: String,
        utteranceId: String = UUID.randomUUID().toString(),
        onDone: () -> Unit = {},
        onError: ((AssistantTtsError) -> Unit)? = null
    ): AssistantResult<Unit> = speak(text, utteranceId, onDone)

    /**
     * Immediately halts active audio output.
     */
    fun stop()

    /**
     * Releases system TTS resources and unbinds audio focus.
     */
    fun shutdown()
}
