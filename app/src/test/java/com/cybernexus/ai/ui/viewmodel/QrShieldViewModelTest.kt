package com.cybernexus.ai.ui.viewmodel

import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.qr.model.ParsedQrPayload
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import com.cybernexus.ai.domain.qr.model.QrRiskAssessment
import com.cybernexus.ai.domain.qr.model.QrRiskLevel
import com.cybernexus.ai.domain.qr.repository.QrShieldRepository
import com.cybernexus.ai.domain.qr.usecase.AnalyzeQrPayloadUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class QrShieldViewModelTest {

    private class FakeQrRepository(
        var shouldThrow: Boolean = false
    ) : QrShieldRepository {
        var callCount = 0
        var lastPayload: String? = null

        override suspend fun analyzeQrPayload(
            payload: String,
            processingPreference: ProcessingPreference
        ): QrAnalysisResult {
            callCount++
            lastPayload = payload

            if (shouldThrow) {
                throw RuntimeException("Engine error in test")
            }

            val parsed = ParsedQrPayload(
                rawPayload = payload,
                payloadType = QrPayloadType.PLAIN_TEXT,
                normalizedContent = payload
            )

            val assessment = QrRiskAssessment(
                score = 0,
                level = QrRiskLevel.LOW,
                summary = "Safe payload",
                recommendedAction = "Safe to view",
                findings = emptyList(),
                positiveIndicators = listOf("Benign text"),
                threatCategoriesDetected = emptySet()
            )

            return QrAnalysisResult(
                id = "qr-res-1",
                parsedPayload = parsed,
                urlAnalyses = emptyList(),
                findings = emptyList(),
                riskAssessment = assessment,
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }
    }

    private lateinit var fakeRepository: FakeQrRepository
    private lateinit var useCase: AnalyzeQrPayloadUseCase
    private lateinit var viewModel: QrShieldViewModel

    @Before
    fun setUp() {
        fakeRepository = FakeQrRepository()
        useCase = AnalyzeQrPayloadUseCase(fakeRepository)
        viewModel = QrShieldViewModel(
            analyzeQrPayloadUseCase = useCase,
            coroutineScope = CoroutineScope(Dispatchers.Unconfined)
        )
    }

    @Test
    fun `initial state is Idle and raw input is empty`() {
        assertEquals("", viewModel.rawInput)
        assertEquals(QrInputMode.MANUAL, viewModel.activeInputMode)
        assertFalse(viewModel.isCameraActive)
        assertEquals(QrShieldUiState.Idle, viewModel.uiState)
    }

    @Test
    fun `onInputChanged updates raw input`() {
        viewModel.onInputChanged("https://cybernexus.ai")
        assertEquals("https://cybernexus.ai", viewModel.rawInput)
    }

    @Test
    fun `analyzePayload transitions to Success`() {
        viewModel.onInputChanged("https://test.corp")
        viewModel.analyzePayload()

        assertEquals(1, fakeRepository.callCount)
        assertEquals("https://test.corp", fakeRepository.lastPayload)
        assertTrue(viewModel.uiState is QrShieldUiState.Success)
    }

    @Test
    fun `setInputMode updates active input mode and camera state`() {
        viewModel.setInputMode(QrInputMode.CAMERA)
        assertEquals(QrInputMode.CAMERA, viewModel.activeInputMode)
        assertTrue(viewModel.isCameraActive)

        viewModel.setInputMode(QrInputMode.GALLERY)
        assertEquals(QrInputMode.GALLERY, viewModel.activeInputMode)
        assertFalse(viewModel.isCameraActive)
    }

    @Test
    fun `onBarcodeDetected debounces duplicate barcodes`() {
        viewModel.onBarcodeDetected("https://first-scan.com")
        assertEquals(1, fakeRepository.callCount)

        // Same barcode in subsequent frame MUST be ignored
        viewModel.onBarcodeDetected("https://first-scan.com")
        assertEquals(1, fakeRepository.callCount)

        // Different barcode MUST be analyzed
        viewModel.onBarcodeDetected("https://second-scan.com")
        assertEquals(2, fakeRepository.callCount)
    }

    @Test
    fun `clear resets state, input, and lastScannedPayload`() {
        viewModel.onBarcodeDetected("https://scanned.com")

        viewModel.clear()

        assertEquals("", viewModel.rawInput)
        assertNull(viewModel.lastScannedPayload)
        assertEquals(QrShieldUiState.Idle, viewModel.uiState)
    }

    @Test
    fun `failure in use case sets Error state`() {
        fakeRepository.shouldThrow = true
        viewModel.analyzePayload("WIFI:S:Faulty;;")

        assertTrue(viewModel.uiState is QrShieldUiState.Error)
        val errorState = viewModel.uiState as QrShieldUiState.Error
        assertTrue(errorState.message.contains("Engine error in test"))
    }
}
