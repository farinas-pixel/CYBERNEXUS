package com.cybernexus.ai.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cybernexus.ai.domain.message.model.MessageAnalysisResult
import com.cybernexus.ai.domain.message.usecase.AnalyzeMessageUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * UI State representation for the Message Intelligence Screen.
 */
sealed interface MessageIntelligenceUiState {
    data object Idle : MessageIntelligenceUiState
    data class Analyzing(val statusMessage: String) : MessageIntelligenceUiState
    data class Success(val result: MessageAnalysisResult) : MessageIntelligenceUiState
    data class Error(val message: String) : MessageIntelligenceUiState
}

/**
 * ViewModel governing Message Intelligence interaction, input processing,
 * Share Intent pre-population, and execution telemetry.
 */
class MessageIntelligenceViewModel(
    private val analyzeMessageUseCase: AnalyzeMessageUseCase,
    coroutineScope: CoroutineScope? = null
) : ViewModel() {

    private val scope: CoroutineScope = coroutineScope ?: try {
        viewModelScope
    } catch (_: Throwable) {
        CoroutineScope(Dispatchers.Default)
    }

    var senderInput by mutableStateOf("")
        private set

    var messageInput by mutableStateOf("")
        private set

    var uiState: MessageIntelligenceUiState by mutableStateOf(MessageIntelligenceUiState.Idle)
        private set

    val isAnalyzing: Boolean
        get() = uiState is MessageIntelligenceUiState.Analyzing

    fun onSenderInputChanged(newSender: String) {
        senderInput = newSender
    }

    fun onMessageInputChanged(newMessage: String) {
        messageInput = newMessage
        if (uiState is MessageIntelligenceUiState.Error) {
            uiState = MessageIntelligenceUiState.Idle
        }
    }

    /**
     * Pre-populates message content (e.g. from Android Share Intent or demo presets).
     */
    fun setMessage(message: String, sender: String? = null) {
        messageInput = message
        if (sender != null) {
            senderInput = sender
        }
        if (uiState is MessageIntelligenceUiState.Error) {
            uiState = MessageIntelligenceUiState.Idle
        }
    }

    fun clear() {
        senderInput = ""
        messageInput = ""
        uiState = MessageIntelligenceUiState.Idle
    }

    fun analyzeMessage() {
        val target = messageInput.trim()
        if (target.isBlank() || isAnalyzing) {
            return
        }

        uiState = MessageIntelligenceUiState.Analyzing("Initializing message inspection engine...")

        scope.launch {
            try {
                uiState = MessageIntelligenceUiState.Analyzing("Evaluating language, links & heuristic threat vectors...")
                val result = analyzeMessageUseCase(
                    message = target,
                    sender = senderInput.trim().ifBlank { null }
                )
                uiState = MessageIntelligenceUiState.Success(result)
            } catch (e: Exception) {
                uiState = MessageIntelligenceUiState.Error("Analysis failed: ${e.message ?: "Unknown error"}")
            }
        }
    }
}
