package com.cybernexus.ai.ui.viewmodel

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.opportunity.model.ExtractedOpportunityData
import com.cybernexus.ai.domain.opportunity.model.OpportunityAnalysisResult
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskAssessment
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskLevel
import com.cybernexus.ai.domain.opportunity.repository.OpportunityXRayRepository
import com.cybernexus.ai.domain.opportunity.usecase.AnalyzeOpportunityUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpportunityXRayViewModelTest {

    private class FakeOpportunityRepository : OpportunityXRayRepository {
        var callCount = 0
        var shouldThrow: Exception? = null

        override suspend fun analyzeOpportunity(
            content: String,
            companyName: String?,
            processingPreference: ProcessingPreference
        ): OpportunityAnalysisResult {
            callCount++
            shouldThrow?.let { throw it }

            val risk = OpportunityRiskAssessment(
                score = 85,
                level = OpportunityRiskLevel.CRITICAL,
                summary = "Critical Ponzi Yield Risk",
                recommendedAction = "Do not invest funds",
                findings = emptyList(),
                positiveIndicators = emptyList(),
                detectedCategories = emptySet()
            )

            return OpportunityAnalysisResult(
                id = "opp-123",
                companyInput = companyName,
                rawContent = content,
                extractedData = ExtractedOpportunityData(),
                urlAnalyses = emptyList(),
                qrAnalyses = emptyList(),
                findings = emptyList(),
                riskAssessment = risk,
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    @Test
    fun test_initialStateIsIdle() {
        val fakeRepo = FakeOpportunityRepository()
        val useCase = AnalyzeOpportunityUseCase(fakeRepo)
        val viewModel = OpportunityXRayViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        assertEquals(OpportunityXRayUiState.Idle, viewModel.uiState)
        assertEquals("", viewModel.organizationInput)
        assertEquals("", viewModel.pitchInput)
        assertFalse(viewModel.isAnalyzing)
    }

    @Test
    fun test_inputMutations() {
        val fakeRepo = FakeOpportunityRepository()
        val useCase = AnalyzeOpportunityUseCase(fakeRepo)
        val viewModel = OpportunityXRayViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.onOrganizationChanged("Acme Corp")
        viewModel.onPitchChanged("We are hiring developers.")

        assertEquals("Acme Corp", viewModel.organizationInput)
        assertEquals("We are hiring developers.", viewModel.pitchInput)
    }

    @Test
    fun test_loadPreset() {
        val fakeRepo = FakeOpportunityRepository()
        val useCase = AnalyzeOpportunityUseCase(fakeRepo)
        val viewModel = OpportunityXRayViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        val preset = viewModel.presets.first()
        viewModel.loadPreset(preset)

        assertEquals(preset.company, viewModel.organizationInput)
        assertEquals(preset.pitch, viewModel.pitchInput)
    }

    @Test
    fun test_clearResetsState() {
        val fakeRepo = FakeOpportunityRepository()
        val useCase = AnalyzeOpportunityUseCase(fakeRepo)
        val viewModel = OpportunityXRayViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.onOrganizationChanged("Some Org")
        viewModel.onPitchChanged("Some pitch")
        viewModel.clear()

        assertEquals("", viewModel.organizationInput)
        assertEquals("", viewModel.pitchInput)
        assertEquals(OpportunityXRayUiState.Idle, viewModel.uiState)
    }

    @Test
    fun test_blankInputsProduceError() {
        val fakeRepo = FakeOpportunityRepository()
        val useCase = AnalyzeOpportunityUseCase(fakeRepo)
        val viewModel = OpportunityXRayViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.analyzeOpportunity()

        assertTrue(viewModel.uiState is OpportunityXRayUiState.Error)
        assertEquals(0, fakeRepo.callCount)
    }

    @Test
    fun test_successfulAnalysisTransitionsToSuccess() {
        val fakeRepo = FakeOpportunityRepository()
        val useCase = AnalyzeOpportunityUseCase(fakeRepo)
        val viewModel = OpportunityXRayViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.onPitchChanged("100% guaranteed profit in 24 hours.")
        viewModel.analyzeOpportunity()

        assertEquals(1, fakeRepo.callCount)
        assertTrue(viewModel.uiState is OpportunityXRayUiState.Success)
        val success = viewModel.uiState as OpportunityXRayUiState.Success
        assertEquals(OpportunityRiskLevel.CRITICAL, success.result.riskAssessment.level)
    }

    @Test
    fun test_repositoryFailureTransitionsToError() {
        val fakeRepo = FakeOpportunityRepository()
        fakeRepo.shouldThrow = RuntimeException("Offline database IO error")
        val useCase = AnalyzeOpportunityUseCase(fakeRepo)
        val viewModel = OpportunityXRayViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.onPitchChanged("Some pitch text")
        viewModel.analyzeOpportunity()

        assertTrue(viewModel.uiState is OpportunityXRayUiState.Error)
        val error = viewModel.uiState as OpportunityXRayUiState.Error
        assertTrue(error.message.contains("Offline database IO error"))
    }
}
