package com.cybernexus.ai.domain.assistant.model

import com.cybernexus.ai.navigation.NavDestination

/**
 * State machine representing the voice-first lifecycle of Nexus AI Assistant.
 */
enum class AssistantVoiceState {
    /**
     * Inactive state, awaiting explicit user activation. Microphone is off.
     */
    IDLE,

    /**
     * User has activated listening. SpeechRecognizer is active and audio levels stream.
     */
    LISTENING,

    /**
     * Speech ended; intent classification, entity extraction, or analysis is underway.
     */
    PROCESSING,

    /**
     * Assistant is actively synthesizing and speaking the response via Text-To-Speech.
     */
    SPEAKING,

    /**
     * An unrecoverable speech recognition, TTS, or processing error occurred.
     */
    ERROR
}

/**
 * Structured voice command intent extracted from the user's spoken utterance.
 */
sealed interface AssistantVoiceIntent {
    data class GeneralCyberInquiry(val prompt: String) : AssistantVoiceIntent
    data class LinkAnalysis(val url: String) : AssistantVoiceIntent
    data class MessageAnalysis(val messageText: String, val sender: String? = null) : AssistantVoiceIntent
    data class QrAnalysis(val payload: String) : AssistantVoiceIntent
    data class OpportunityAudit(val content: String, val companyName: String? = null) : AssistantVoiceIntent
    data class NavigationRequest(
        val targetScreen: String,
        val destination: NavDestination? = null
    ) : AssistantVoiceIntent
    data class Unknown(val rawTranscript: String) : AssistantVoiceIntent
}

/**
 * Encapsulates speech recognition error classifications.
 */
sealed interface AssistantSpeechError {
    data object MicrophonePermissionDenied : AssistantSpeechError
    data object SpeechServiceUnavailable : AssistantSpeechError
    data object NetworkError : AssistantSpeechError
    data object Timeout : AssistantSpeechError
    data object NoSpeechDetected : AssistantSpeechError
    data object ClientError : AssistantSpeechError
    data object Busy : AssistantSpeechError
    data class Other(val message: String, val errorCode: Int? = null) : AssistantSpeechError
}

/**
 * Encapsulates Text-to-Speech synthesis and engine errors.
 */
sealed interface AssistantTtsError {
    data object InitializationFailed : AssistantTtsError
    data object LanguageNotSupported : AssistantTtsError
    data object LanguageMissingData : AssistantTtsError
    data class SynthesisError(val message: String, val errorCode: Int? = null) : AssistantTtsError
}

/**
 * Generic domain result wrapper for assistant operations.
 */
sealed interface AssistantResult<out T> {
    data class Success<T>(val data: T) : AssistantResult<T>
    data class Failure(
        val error: String,
        val speechError: AssistantSpeechError? = null,
        val ttsError: AssistantTtsError? = null
    ) : AssistantResult<Nothing>
}

/**
 * Synthesized defensive intelligence response ready for speech output and UI display.
 */
data class AssistantResponseData(
    val id: String,
    val spokenText: String,
    val displayText: String = spokenText,
    val intent: AssistantVoiceIntent,
    val provider: String? = null,
    val isLocalOnly: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

/**
 * Immutable UI state model for the voice assistant interface.
 */
data class AssistantUiState(
    val voiceState: AssistantVoiceState = AssistantVoiceState.IDLE,
    val recognizedTranscript: String = "",
    val partialTranscript: String = "",
    val assistantResponse: AssistantResponseData? = null,
    val rmsDbLevel: Float = 0f,
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val errorMessage: String? = null,
    val isMicPermissionGranted: Boolean = false,
    val isSpeechServiceAvailable: Boolean = true,
    val isTtsReady: Boolean = false
)
