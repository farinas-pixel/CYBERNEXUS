package com.cybernexus.ai.domain.assistant

import com.cybernexus.ai.domain.assistant.model.AssistantResponseData
import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import com.cybernexus.ai.domain.assistant.model.AssistantTtsError
import com.cybernexus.ai.domain.assistant.model.AssistantUiState
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceIntent
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantModelsTest {

    @Test
    fun voiceStateEnum_containsAllRequiredLifecycleStates() {
        val states = AssistantVoiceState.entries
        assertEquals(5, states.size)
        assertTrue(states.contains(AssistantVoiceState.IDLE))
        assertTrue(states.contains(AssistantVoiceState.LISTENING))
        assertTrue(states.contains(AssistantVoiceState.PROCESSING))
        assertTrue(states.contains(AssistantVoiceState.SPEAKING))
        assertTrue(states.contains(AssistantVoiceState.ERROR))
    }

    @Test
    fun voiceIntentHierarchy_coversAllCybersecurityDomains() {
        val linkIntent = AssistantVoiceIntent.LinkAnalysis("https://phishing.example.com")
        val msgIntent = AssistantVoiceIntent.MessageAnalysis("Urgent: bank account suspended", "+123456789")
        val qrIntent = AssistantVoiceIntent.QrAnalysis("upi://pay?pa=scam@bank")
        val oppIntent = AssistantVoiceIntent.OpportunityAudit("Double your bitcoin", "CryptoFund")
        val generalIntent = AssistantVoiceIntent.GeneralCyberInquiry("Explain passkey security")
        val navIntent = AssistantVoiceIntent.NavigationRequest("dashboard_screen")
        val unknownIntent = AssistantVoiceIntent.Unknown("random noise")

        assertEquals("https://phishing.example.com", linkIntent.url)
        assertEquals("Urgent: bank account suspended", msgIntent.messageText)
        assertEquals("+123456789", msgIntent.sender)
        assertEquals("upi://pay?pa=scam@bank", qrIntent.payload)
        assertEquals("CryptoFund", oppIntent.companyName)
        assertEquals("Explain passkey security", generalIntent.prompt)
        assertEquals("dashboard_screen", navIntent.targetScreen)
        assertEquals("random noise", unknownIntent.rawTranscript)
    }

    @Test
    fun assistantResult_successAndFailureEncapsulation() {
        val success: AssistantResult<String> = AssistantResult.Success("Transcript captured")
        assertTrue(success is AssistantResult.Success)
        assertEquals("Transcript captured", (success as AssistantResult.Success).data)

        val failure: AssistantResult<String> = AssistantResult.Failure(
            error = "Mic denied",
            speechError = AssistantSpeechError.MicrophonePermissionDenied
        )
        assertTrue(failure is AssistantResult.Failure)
        val failCast = failure as AssistantResult.Failure
        assertEquals("Mic denied", failCast.error)
        assertEquals(AssistantSpeechError.MicrophonePermissionDenied, failCast.speechError)
        assertNull(failCast.ttsError)
    }

    @Test
    fun assistantSpeechError_coversCriticalFailures() {
        val permDenied = AssistantSpeechError.MicrophonePermissionDenied
        val unavailable = AssistantSpeechError.SpeechServiceUnavailable
        val timeout = AssistantSpeechError.Timeout
        val noSpeech = AssistantSpeechError.NoSpeechDetected
        val busy = AssistantSpeechError.Busy
        val netErr = AssistantSpeechError.NetworkError
        val other = AssistantSpeechError.Other("Hardware crash", 99)

        assertNotNull(permDenied)
        assertNotNull(unavailable)
        assertNotNull(timeout)
        assertNotNull(noSpeech)
        assertNotNull(busy)
        assertNotNull(netErr)
        assertEquals(99, other.errorCode)
        assertEquals("Hardware crash", other.message)
    }

    @Test
    fun assistantTtsError_coversInitializationAndSynthesisFailures() {
        val initFail = AssistantTtsError.InitializationFailed
        val missingData = AssistantTtsError.LanguageMissingData
        val notSupported = AssistantTtsError.LanguageNotSupported
        val synthError = AssistantTtsError.SynthesisError("Audio track failure", -2)

        assertNotNull(initFail)
        assertNotNull(missingData)
        assertNotNull(notSupported)
        assertEquals(-2, synthError.errorCode)
        assertEquals("Audio track failure", synthError.message)
    }

    @Test
    fun assistantResponseData_immutableModelDefaults() {
        val response = AssistantResponseData(
            id = "resp-101",
            spokenText = "This URL appears suspicious.",
            intent = AssistantVoiceIntent.LinkAnalysis("https://suspicious.site")
        )

        assertEquals("resp-101", response.id)
        assertEquals("This URL appears suspicious.", response.spokenText)
        assertEquals("This URL appears suspicious.", response.displayText)
        assertFalse(response.isLocalOnly)
        assertNull(response.provider)
        assertTrue(response.timestampMs > 0)
    }

    @Test
    fun assistantUiState_defaultInitialValues() {
        val state = AssistantUiState()

        assertEquals(AssistantVoiceState.IDLE, state.voiceState)
        assertEquals("", state.recognizedTranscript)
        assertEquals("", state.partialTranscript)
        assertNull(state.assistantResponse)
        assertEquals(0f, state.rmsDbLevel, 0.001f)
        assertFalse(state.isListening)
        assertFalse(state.isSpeaking)
        assertNull(state.errorMessage)
        assertFalse(state.isMicPermissionGranted)
        assertTrue(state.isSpeechServiceAvailable)
        assertFalse(state.isTtsReady)
    }
}
