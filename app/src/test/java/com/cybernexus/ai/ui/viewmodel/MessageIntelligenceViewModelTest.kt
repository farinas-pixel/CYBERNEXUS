package com.cybernexus.ai.ui.viewmodel

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.message.model.DetectedLanguage
import com.cybernexus.ai.domain.message.model.MessageAnalysisResult
import com.cybernexus.ai.domain.message.model.MessageRiskAssessment
import com.cybernexus.ai.domain.message.model.MessageRiskLevel
import com.cybernexus.ai.domain.message.repository.MessageIntelligenceRepository
import com.cybernexus.ai.domain.message.usecase.AnalyzeMessageUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageIntelligenceViewModelTest {

    private class FakeMessageRepository : MessageIntelligenceRepository {
        var callCount = 0
        var shouldThrow: Exception? = null

        override suspend fun analyzeMessage(
            message: String,
            sender: String?,
            processingPreference: ProcessingPreference
        ): MessageAnalysisResult {
            callCount++
            shouldThrow?.let { throw it }

            val risk = MessageRiskAssessment(
                score = 85,
                level = MessageRiskLevel.CRITICAL,
                summary = "Critical Smishing Risk",
                recommendedAction = "Do not share OTP",
                findings = emptyList(),
                positiveIndicators = emptyList(),
                threatCategoriesDetected = emptySet()
            )

            return MessageAnalysisResult(
                id = "msg-123",
                rawMessage = message,
                sender = sender,
                detectedLanguage = DetectedLanguage.ENGLISH,
                languageConfidence = 0.95f,
                extractedUrls = emptyList(),
                urlAnalyses = emptyList(),
                findings = emptyList(),
                riskAssessment = risk,
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    @Test
    fun test_initialStateIsIdle() {
        val fakeRepo = FakeMessageRepository()
        val useCase = AnalyzeMessageUseCase(fakeRepo)
        val viewModel = MessageIntelligenceViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        assertEquals("", viewModel.messageInput)
        assertEquals("", viewModel.senderInput)
        assertTrue(viewModel.uiState is MessageIntelligenceUiState.Idle)
        assertFalse(viewModel.isAnalyzing)
    }

    @Test
    fun test_inputUpdates() {
        val fakeRepo = FakeMessageRepository()
        val useCase = AnalyzeMessageUseCase(fakeRepo)
        val viewModel = MessageIntelligenceViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.onSenderInputChanged("+919876543210")
        assertEquals("+919876543210", viewModel.senderInput)

        viewModel.onMessageInputChanged("Your account is locked")
        assertEquals("Your account is locked", viewModel.messageInput)
    }

    @Test
    fun test_setMessage_prepopulatesContent() {
        val fakeRepo = FakeMessageRepository()
        val useCase = AnalyzeMessageUseCase(fakeRepo)
        val viewModel = MessageIntelligenceViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.setMessage("Shared message from WhatsApp", "WA-SENDER")
        assertEquals("Shared message from WhatsApp", viewModel.messageInput)
        assertEquals("WA-SENDER", viewModel.senderInput)
    }

    @Test
    fun test_clear_resetsInputsAndState() {
        val fakeRepo = FakeMessageRepository()
        val useCase = AnalyzeMessageUseCase(fakeRepo)
        val viewModel = MessageIntelligenceViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.setMessage("Some suspicious message", "SENDER")
        viewModel.clear()

        assertEquals("", viewModel.messageInput)
        assertEquals("", viewModel.senderInput)
        assertTrue(viewModel.uiState is MessageIntelligenceUiState.Idle)
    }

    @Test
    fun test_analyzeMessage_successFlow() {
        val fakeRepo = FakeMessageRepository()
        val useCase = AnalyzeMessageUseCase(fakeRepo)
        val viewModel = MessageIntelligenceViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.onMessageInputChanged("Suspicious scam text")
        viewModel.onSenderInputChanged("SENDER-1")
        viewModel.analyzeMessage()

        assertEquals(1, fakeRepo.callCount)
        assertTrue(viewModel.uiState is MessageIntelligenceUiState.Success)
        val success = viewModel.uiState as MessageIntelligenceUiState.Success
        assertEquals(85, success.result.riskAssessment.score)
        assertEquals(MessageRiskLevel.CRITICAL, success.result.riskAssessment.level)
    }

    @Test
    fun test_analyzeMessage_errorFlow() {
        val fakeRepo = FakeMessageRepository().apply {
            shouldThrow = RuntimeException("Heuristic processing failed")
        }
        val useCase = AnalyzeMessageUseCase(fakeRepo)
        val viewModel = MessageIntelligenceViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.onMessageInputChanged("Suspicious text")
        viewModel.analyzeMessage()

        assertEquals(1, fakeRepo.callCount)
        assertTrue(viewModel.uiState is MessageIntelligenceUiState.Error)
        val error = viewModel.uiState as MessageIntelligenceUiState.Error
        assertTrue(error.message.contains("Heuristic processing failed"))
    }

    @Test
    fun test_blankMessage_doesNotTriggerAnalysis() {
        val fakeRepo = FakeMessageRepository()
        val useCase = AnalyzeMessageUseCase(fakeRepo)
        val viewModel = MessageIntelligenceViewModel(useCase, CoroutineScope(Dispatchers.Unconfined))

        viewModel.onMessageInputChanged("    ")
        viewModel.analyzeMessage()

        assertEquals(0, fakeRepo.callCount)
        assertTrue(viewModel.uiState is MessageIntelligenceUiState.Idle)
    }
}
