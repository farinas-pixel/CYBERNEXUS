package com.cybernexus.ai.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.opportunity.model.OpportunityAnalysisResult
import com.cybernexus.ai.domain.opportunity.usecase.AnalyzeOpportunityUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * UI State representation for the Opportunity X-Ray Screen.
 */
sealed interface OpportunityXRayUiState {
    data object Idle : OpportunityXRayUiState
    data class Analyzing(val statusMessage: String) : OpportunityXRayUiState
    data class Success(val result: OpportunityAnalysisResult) : OpportunityXRayUiState
    data class Error(val message: String) : OpportunityXRayUiState
}

/**
 * Audit preset scenario for rapid verification and regression testing.
 */
data class OpportunityPreset(
    val title: String,
    val company: String,
    val pitch: String,
    val description: String
)

/**
 * ViewModel governing Opportunity X-Ray interactions, forensic audit executions,
 * demonstration presets, and state management.
 */
class OpportunityXRayViewModel(
    private val analyzeOpportunityUseCase: AnalyzeOpportunityUseCase,
    coroutineScope: CoroutineScope? = null
) : ViewModel() {

    private val scope: CoroutineScope = coroutineScope ?: try {
        viewModelScope
    } catch (_: Throwable) {
        CoroutineScope(Dispatchers.Default)
    }

    var organizationInput by mutableStateOf("")
        private set

    var pitchInput by mutableStateOf("")
        private set

    var uiState: OpportunityXRayUiState by mutableStateOf(OpportunityXRayUiState.Idle)
        private set

    val isAnalyzing: Boolean
        get() = uiState is OpportunityXRayUiState.Analyzing

    val presets: List<OpportunityPreset> = listOf(
        OpportunityPreset(
            title = "Ponzi Scheme",
            company = "Apex Yield Fund",
            pitch = "Double your money in 24 hours! 100% guaranteed risk-free return of 50% daily profit. Our secret arbitrage trading algorithm guarantees returns. Earn 20% on every investor you bring. Contact trader on Telegram @ApexYieldBot.",
            description = "High-yield investment fraud with guaranteed profit claims."
        ),
        OpportunityPreset(
            title = "Fake Check Scam",
            company = "Apex Global Logistics",
            pitch = "Congratulations! You are hired as an Administrative Assistant at $40/hr. We will mail you a cashier's check to purchase equipment from our approved vendor. Send remaining balance to our supplier via UPI.",
            description = "Advance-fee recruitment scam using counterfeit checks."
        ),
        OpportunityPreset(
            title = "Task Manipulation",
            company = "Media Promo Corp",
            pitch = "Work from home! Like YouTube videos and rate 5-star apps to earn $300 daily task salary. Top up your account with $50 to unlock next VIP mission and withdraw your earnings.",
            description = "Micro-task manipulation trap demanding account recharges."
        ),
        OpportunityPreset(
            title = "Legitimate Job Offer",
            company = "Google LLC",
            pitch = "We are pleased to offer you the position of Senior Software Engineer at Google LLC with an annual salary of $160,000, 401(k) matching, health insurance, and 20 days paid time off. Your offer is contingent upon completing our technical interview rounds and standard background check. No fees will ever be requested. Contact: recruiting@google.com.",
            description = "Authentic enterprise hiring package with standard benefits."
        )
    )

    fun onOrganizationChanged(newOrg: String) {
        organizationInput = newOrg
        if (uiState is OpportunityXRayUiState.Error) {
            uiState = OpportunityXRayUiState.Idle
        }
    }

    fun onPitchChanged(newPitch: String) {
        pitchInput = newPitch
        if (uiState is OpportunityXRayUiState.Error) {
            uiState = OpportunityXRayUiState.Idle
        }
    }

    fun loadPreset(preset: OpportunityPreset) {
        organizationInput = preset.company
        pitchInput = preset.pitch
        if (uiState is OpportunityXRayUiState.Error) {
            uiState = OpportunityXRayUiState.Idle
        }
    }

    fun clear() {
        organizationInput = ""
        pitchInput = ""
        uiState = OpportunityXRayUiState.Idle
    }

    fun analyzeOpportunity(processingPreference: ProcessingPreference = ProcessingPreference.HYBRID_AUTO) {
        val trimmedPitch = pitchInput.trim()
        val trimmedOrg = organizationInput.trim()

        if (trimmedPitch.isBlank() && trimmedOrg.isBlank()) {
            uiState = OpportunityXRayUiState.Error("Please enter opportunity pitch text or an organization name.")
            return
        }

        uiState = OpportunityXRayUiState.Analyzing("Deconstructing opportunity artifacts and evaluating fraud signatures...")

        scope.launch {
            try {
                val result = analyzeOpportunityUseCase(
                    content = trimmedPitch,
                    companyName = trimmedOrg.ifBlank { null },
                    processingPreference = processingPreference
                )
                uiState = OpportunityXRayUiState.Success(result)
            } catch (e: Exception) {
                uiState = OpportunityXRayUiState.Error(
                    e.message ?: "An unexpected error occurred during Opportunity X-Ray analysis."
                )
            }
        }
    }
}
