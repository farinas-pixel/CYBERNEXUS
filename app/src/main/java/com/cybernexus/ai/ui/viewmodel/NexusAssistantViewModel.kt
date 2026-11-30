package com.cybernexus.ai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cybernexus.ai.core.security.NexusLogger
import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import com.cybernexus.ai.domain.assistant.model.AssistantUiState
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceIntent
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceState
import com.cybernexus.ai.domain.assistant.repository.NexusAssistantRepository
import com.cybernexus.ai.domain.assistant.usecase.ProcessVoiceCommandUseCase
import com.cybernexus.ai.navigation.NavDestination
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Presentation ViewModel driving the voice-first Nexus AI Assistant experience.
 * Manages voice state transitions, decibel telemetry, asynchronous command execution,
 * microphone permissions, and clean resource destruction.
 */
class NexusAssistantViewModel(
    private val repository: NexusAssistantRepository,
    private val processVoiceCommandUseCase: ProcessVoiceCommandUseCase,
    coroutineScope: CoroutineScope? = null,
    private val navigationTimeoutMs: Long = 8000L
) : ViewModel() {

    companion object {
        private const val TAG = "NexusAssistantVM"
    }

    @Volatile
    private var isScreenActive: Boolean = true

    @Volatile
    private var activeNavSessionId: Long = 0L

    private var pendingNavJob: Job? = null

    private val _navigationEvents = MutableSharedFlow<NavDestination>(extraBufferCapacity = 1)
    val navigationEvents: SharedFlow<NavDestination> = _navigationEvents.asSharedFlow()

    private val scope: CoroutineScope = coroutineScope ?: try {
        viewModelScope
    } catch (_: Throwable) {
        CoroutineScope(Dispatchers.Default)
    }

    private val _uiState = MutableStateFlow(
        AssistantUiState(
            isSpeechServiceAvailable = repository.isSpeechRecognitionAvailable()
        )
    )
    val uiState: StateFlow<AssistantUiState> = _uiState.asStateFlow()

    init {
        // Observe repository voice state transitions
        scope.launch {
            repository.voiceState.collect { state ->
                _uiState.update { current ->
                    val effectiveState = if (!isScreenActive) AssistantVoiceState.IDLE else state
                    current.copy(
                        voiceState = effectiveState,
                        isListening = effectiveState == AssistantVoiceState.LISTENING,
                        isSpeaking = effectiveState == AssistantVoiceState.SPEAKING
                    )
                }
            }
        }

        // Observe real-time RMS decibel levels for reactive visualizer
        scope.launch {
            repository.rmsLevel.collect { rms ->
                _uiState.update { it.copy(rmsDbLevel = if (isScreenActive) rms else 0f) }
            }
        }

        // Observe real-time partial speech recognition transcript
        scope.launch {
            repository.partialTranscript.collect { partial ->
                _uiState.update { it.copy(partialTranscript = if (isScreenActive) partial else "") }
            }
        }

        // Observe Text-to-Speech engine readiness
        scope.launch {
            repository.isTtsReady.collect { ready ->
                _uiState.update { it.copy(isTtsReady = ready) }
            }
        }
    }

    /**
     * Updates the microphone permission status.
     */
    fun setMicPermission(granted: Boolean) {
        _uiState.update { current ->
            current.copy(
                isMicPermissionGranted = granted,
                errorMessage = if (!granted) "Microphone permission is required for voice interaction." else null
            )
        }
    }

    /**
     * User toggles voice listening / interaction via central action button.
     */
    fun onMicClick() {
        val current = _uiState.value

        if (current.isSpeaking) {
            NexusLogger.i(TAG, "User interrupted active speech output.")
            repository.stopSpeaking()
            return
        }

        if (current.isListening) {
            NexusLogger.i(TAG, "User explicitly stopped listening.")
            repository.stopListening()
            return
        }

        if (current.voiceState == AssistantVoiceState.PROCESSING) {
            NexusLogger.w(TAG, "Command processing already in progress; ignoring duplicate start.")
            return
        }

        if (!current.isMicPermissionGranted) {
            _uiState.update { it.copy(errorMessage = "Please grant microphone permission to speak with Nexus.") }
            return
        }

        startListeningSession()
    }

    /**
     * Initiates voice listening session.
     */
    fun startListeningSession() {
        if (!isScreenActive) {
            NexusLogger.w(TAG, "Cannot start listening session: screen is inactive.")
            return
        }

        _uiState.update {
            it.copy(
                errorMessage = null,
                partialTranscript = ""
            )
        }

        scope.launch {
            val result = repository.startListening(
                onFinalTranscript = { transcript ->
                    if (isScreenActive) {
                        onTranscriptCaptured(transcript)
                    } else {
                        NexusLogger.d(TAG, "Discarded speech transcript because screen is inactive.")
                    }
                },
                onError = { error ->
                    if (isScreenActive) {
                        onRecognitionError(error)
                    } else {
                        NexusLogger.d(TAG, "Discarded speech error because screen is inactive.")
                    }
                }
            )

            if (result is AssistantResult.Failure) {
                if (isScreenActive) {
                    _uiState.update { it.copy(errorMessage = result.error) }
                }
            }
        }
    }

    private fun onTranscriptCaptured(transcript: String) {
        if (!isScreenActive) {
            NexusLogger.d(TAG, "Ignored onTranscriptCaptured: screen inactive.")
            return
        }
        _uiState.update {
            it.copy(
                recognizedTranscript = transcript,
                partialTranscript = ""
            )
        }
        processTranscript(transcript)
    }

    private fun onRecognitionError(error: AssistantSpeechError) {
        if (!isScreenActive) {
            NexusLogger.d(TAG, "Ignored onRecognitionError: screen inactive.")
            return
        }
        val errorText = when (error) {
            AssistantSpeechError.MicrophonePermissionDenied -> "Microphone permission was denied."
            AssistantSpeechError.SpeechServiceUnavailable -> "Speech recognition service is unavailable on this device."
            AssistantSpeechError.NoSpeechDetected -> "No speech detected. Please tap and speak again."
            AssistantSpeechError.Timeout -> "Listening timed out. Please try again."
            AssistantSpeechError.Busy -> "Speech recognition engine is currently busy."
            AssistantSpeechError.NetworkError -> "Network connection issue during speech recognition."
            AssistantSpeechError.ClientError -> "Client speech recognition failure."
            is AssistantSpeechError.Other -> error.message
        }

        _uiState.update {
            it.copy(
                errorMessage = errorText,
                partialTranscript = ""
            )
        }
    }

    /**
     * Evaluates a transcript, routes to domain UseCases, and synthesizes audio response.
     * Sequentially coordinates voice navigation after successful speech synthesis.
     */
    fun processTranscript(transcript: String) {
        if (transcript.isBlank()) return

        scope.launch {
            val result = processVoiceCommandUseCase(transcript)

            when (result) {
                is AssistantResult.Success -> {
                    val response = result.data
                    _uiState.update {
                        it.copy(
                            assistantResponse = response,
                            errorMessage = null
                        )
                    }

                    val navIntent = response.intent as? AssistantVoiceIntent.NavigationRequest
                    val targetDestination = navIntent?.destination

                    if (targetDestination != null) {
                        // Sequential navigation: Spoken confirmation MUST complete before navigation occurs
                        executeSequentialNavigation(targetDestination, response.spokenText)
                    } else {
                        // Standard security analysis response: speak naturally if screen is active
                        if (isScreenActive) {
                            repository.speak(response.spokenText)
                        } else {
                            NexusLogger.i(TAG, "Screen inactive; suppressed audio response synthesis.")
                        }
                    }
                }

                is AssistantResult.Failure -> {
                    _uiState.update {
                        it.copy(errorMessage = result.error)
                    }
                }
            }
        }
    }

    /**
     * Manages sequential voice navigation lifecycle:
     * 1. Speaks concise confirmation ("Opening Message Intelligence.")
     * 2. Waits for confirmed native TTS onDone callback.
     * 3. Validates that screen is active and session is not superseded.
     * 4. Enforces timeout (8000ms), interruption, and error guards.
     * 5. Emits exactly one navigation event to SharedFlow.
     */
    private fun executeSequentialNavigation(destination: NavDestination, spokenConfirmation: String) {
        if (!isScreenActive) {
            NexusLogger.w(TAG, "Cannot execute navigation: screen is inactive.")
            return
        }

        val navSessionId = ++activeNavSessionId
        pendingNavJob?.cancel()

        pendingNavJob = scope.launch {
            var navigationExecuted = false
            val ttsTimeoutMs = navigationTimeoutMs

            val timeoutWatcher = launch {
                delay(ttsTimeoutMs)
                if (!navigationExecuted && activeNavSessionId == navSessionId) {
                    NexusLogger.w(TAG, "Sequential navigation TTS timed out after ${ttsTimeoutMs}ms. Aborting navigation.")
                    activeNavSessionId++
                    repository.stopSpeaking()
                    _uiState.update { it.copy(errorMessage = "Speech confirmation timed out. Navigation cancelled.") }
                }
            }

            val speakResult = repository.speak(
                text = spokenConfirmation,
                onDone = {
                    timeoutWatcher.cancel()
                    if (isScreenActive && activeNavSessionId == navSessionId && !navigationExecuted) {
                        navigationExecuted = true
                        NexusLogger.i(TAG, "Sequential navigation speech complete. Emitting navigation to: ${destination.route}")
                        _navigationEvents.tryEmit(destination)
                    } else {
                        NexusLogger.d(TAG, "Navigation aborted: screenActive=$isScreenActive, match=${activeNavSessionId == navSessionId}, alreadyExecuted=$navigationExecuted")
                    }
                },
                onError = { ttsErr ->
                    timeoutWatcher.cancel()
                    activeNavSessionId++
                    NexusLogger.w(TAG, "TTS synthesis error during navigation confirmation: $ttsErr")
                    _uiState.update { it.copy(errorMessage = "Speech synthesis failed. Navigation cancelled.") }
                }
            )

            if (speakResult is AssistantResult.Failure) {
                timeoutWatcher.cancel()
                activeNavSessionId++
                NexusLogger.w(TAG, "Speech dispatch failed for navigation: ${speakResult.error}")
                _uiState.update { it.copy(errorMessage = speakResult.error) }
            }
        }
    }

    /**
     * Accessible text fallback query processing for quiet environments.
     */
    fun submitManualText(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return

        _uiState.update {
            it.copy(
                recognizedTranscript = trimmed,
                errorMessage = null
            )
        }
        processTranscript(trimmed)
    }

    /**
     * Halts speech playback immediately and cancels pending navigation.
     */
    fun stopSpeaking() {
        activeNavSessionId++
        pendingNavJob?.cancel()
        repository.stopSpeaking()
    }

    /**
     * Halts speech recognition listening session immediately.
     */
    fun stopListening() {
        repository.stopListening()
    }

    /**
     * Clears error banner.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * Invoked when [com.cybernexus.ai.ui.screens.NexusAssistantScreen] leaves composition.
     * Immediately halts active TTS speech output, cancels active microphone listening sessions,
     * aborts any pending sequential navigation, and restores a clean IDLE state.
     * Note: Does NOT call repository.release() to ensure an Activity-scoped ViewModel remains functional.
     */
    fun onScreenExit() {
        if (!isScreenActive) {
            NexusLogger.d(TAG, "Assistant screen already exited; ignoring duplicate cleanup call.")
            return
        }
        NexusLogger.i(TAG, "Assistant screen exited: terminating audio capture, playback, and pending navigation.")
        isScreenActive = false
        activeNavSessionId++
        pendingNavJob?.cancel()
        repository.stopSpeaking()
        repository.cancelListening()

        _uiState.update { current ->
            current.copy(
                voiceState = AssistantVoiceState.IDLE,
                isListening = false,
                isSpeaking = false,
                partialTranscript = ""
            )
        }
    }

    /**
     * Invoked when [com.cybernexus.ai.ui.screens.NexusAssistantScreen] enters composition.
     * Restores screen active state and ensures voiceState starts in a usable IDLE state.
     */
    fun onScreenEnter() {
        NexusLogger.i(TAG, "Assistant screen entered: restoring active state.")
        isScreenActive = true
        _uiState.update { current ->
            if (current.voiceState != AssistantVoiceState.IDLE || current.isListening || current.isSpeaking || current.partialTranscript.isNotEmpty()) {
                current.copy(
                    voiceState = AssistantVoiceState.IDLE,
                    isListening = false,
                    isSpeaking = false,
                    partialTranscript = ""
                )
            } else {
                current
            }
        }
    }

    public override fun onCleared() {
        super.onCleared()
        NexusLogger.i(TAG, "NexusAssistantViewModel onCleared: releasing assistant resources.")
        activeNavSessionId++
        pendingNavJob?.cancel()
        repository.release()
    }
}
