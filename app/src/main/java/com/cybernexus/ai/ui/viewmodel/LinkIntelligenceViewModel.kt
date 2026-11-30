package com.cybernexus.ai.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.usecase.AnalyzeLinkUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * UI State representation for the Link Intelligence Screen.
 */
sealed interface LinkIntelligenceUiState {
    data object Idle : LinkIntelligenceUiState
    data class Analyzing(val statusMessage: String) : LinkIntelligenceUiState
    data class Success(val result: LinkAnalysisResult) : LinkIntelligenceUiState
    data class Error(val message: String) : LinkIntelligenceUiState
}

/**
 * ViewModel governing Link Intelligence interaction, parameter configuration,
 * duplicate submission protection, and execution telemetry.
 */
class LinkIntelligenceViewModel(
    private val analyzeLinkUseCase: AnalyzeLinkUseCase,
    coroutineScope: CoroutineScope? = null
) : ViewModel() {

    private val scope: CoroutineScope = coroutineScope ?: try {
        viewModelScope
    } catch (_: Throwable) {
        CoroutineScope(Dispatchers.Default)
    }

    var urlInput by mutableStateOf("")
        private set

    var deepScanEnabled by mutableStateOf(true)
        private set

    var sslValidationEnabled by mutableStateOf(true)
        private set

    var redirectUnpackingEnabled by mutableStateOf(true)
        private set

    var uiState: LinkIntelligenceUiState by mutableStateOf(LinkIntelligenceUiState.Idle)
        private set

    val isAnalyzing: Boolean
        get() = uiState is LinkIntelligenceUiState.Analyzing

    fun onUrlInputChanged(newInput: String) {
        urlInput = newInput
        if (uiState is LinkIntelligenceUiState.Error) {
            uiState = LinkIntelligenceUiState.Idle
        }
    }

    fun toggleDeepScan() {
        deepScanEnabled = !deepScanEnabled
    }

    fun toggleSslValidation() {
        sslValidationEnabled = !sslValidationEnabled
    }

    fun toggleRedirectUnpacking() {
        redirectUnpackingEnabled = !redirectUnpackingEnabled
    }

    fun analyzeUrl() {
        val target = urlInput.trim()
        if (target.isBlank() || isAnalyzing) {
            return
        }

        uiState = LinkIntelligenceUiState.Analyzing("Initializing defensive link analysis...")

        scope.launch {
            try {
                uiState = LinkIntelligenceUiState.Analyzing("Parsing URL structure & evaluating threat signatures...")
                val result = analyzeLinkUseCase(
                    rawUrl = target,
                    deepScanEnabled = deepScanEnabled,
                    sslValidationEnabled = sslValidationEnabled,
                    redirectUnpackingEnabled = redirectUnpackingEnabled
                )
                uiState = LinkIntelligenceUiState.Success(result)
            } catch (e: IllegalArgumentException) {
                uiState = LinkIntelligenceUiState.Error(e.message ?: "Invalid URL format.")
            } catch (e: Exception) {
                uiState = LinkIntelligenceUiState.Error("Analysis failed: ${e.message ?: "Unknown error"}")
            }
        }
    }

    fun reset() {
        uiState = LinkIntelligenceUiState.Idle
        urlInput = ""
    }
}
