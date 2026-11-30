package com.cybernexus.ai.ui.viewmodel

import com.cybernexus.ai.core.security.SensitiveDataSanitizerImpl
import com.cybernexus.ai.domain.ai.model.AiRequest
import com.cybernexus.ai.domain.ai.model.AiResponse
import com.cybernexus.ai.domain.ai.model.AiResponseStatus
import com.cybernexus.ai.domain.ai.model.ProcessingPreference
import com.cybernexus.ai.domain.ai.model.ProviderType
import com.cybernexus.ai.domain.ai.orchestrator.AiOrchestrator
import com.cybernexus.ai.domain.ai.provider.AiProvider
import com.cybernexus.ai.domain.assistant.model.AssistantResult
import com.cybernexus.ai.domain.assistant.model.AssistantSpeechError
import com.cybernexus.ai.domain.assistant.model.AssistantTtsError
import com.cybernexus.ai.domain.assistant.model.AssistantVoiceState
import com.cybernexus.ai.domain.assistant.repository.NexusAssistantRepository
import com.cybernexus.ai.domain.assistant.usecase.ProcessVoiceCommandUseCase
import com.cybernexus.ai.domain.link.model.LinkAnalysisResult
import com.cybernexus.ai.domain.link.model.LinkRiskAssessment
import com.cybernexus.ai.domain.link.model.LinkRiskLevel
import com.cybernexus.ai.domain.link.model.NormalizedUrl
import com.cybernexus.ai.domain.link.repository.LinkIntelligenceRepository
import com.cybernexus.ai.domain.link.usecase.AnalyzeLinkUseCase
import com.cybernexus.ai.domain.message.model.DetectedLanguage
import com.cybernexus.ai.domain.message.model.MessageAnalysisResult
import com.cybernexus.ai.domain.message.model.MessageRiskAssessment
import com.cybernexus.ai.domain.message.model.MessageRiskLevel
import com.cybernexus.ai.domain.message.repository.MessageIntelligenceRepository
import com.cybernexus.ai.domain.message.usecase.AnalyzeMessageUseCase
import com.cybernexus.ai.domain.opportunity.model.ExtractedOpportunityData
import com.cybernexus.ai.domain.opportunity.model.OpportunityAnalysisResult
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskAssessment
import com.cybernexus.ai.domain.opportunity.model.OpportunityRiskLevel
import com.cybernexus.ai.domain.opportunity.repository.OpportunityXRayRepository
import com.cybernexus.ai.domain.opportunity.usecase.AnalyzeOpportunityUseCase
import com.cybernexus.ai.domain.qr.model.ParsedQrPayload
import com.cybernexus.ai.domain.qr.model.QrAnalysisResult
import com.cybernexus.ai.domain.qr.model.QrPayloadType
import com.cybernexus.ai.domain.qr.model.QrRiskAssessment
import com.cybernexus.ai.domain.qr.model.QrRiskLevel
import com.cybernexus.ai.domain.qr.repository.QrShieldRepository
import com.cybernexus.ai.domain.qr.usecase.AnalyzeQrPayloadUseCase
import com.cybernexus.ai.navigation.NavDestination
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NexusAssistantViewModelTest {

    private class FakeAssistantRepository : NexusAssistantRepository {
        val _voiceState = MutableStateFlow(AssistantVoiceState.IDLE)
        override val voiceState: StateFlow<AssistantVoiceState> = _voiceState.asStateFlow()

        val _rmsLevel = MutableStateFlow(0f)
        override val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

        val _partialTranscript = MutableStateFlow("")
        override val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

        val _isTtsReady = MutableStateFlow(true)
        override val isTtsReady: StateFlow<Boolean> = _isTtsReady.asStateFlow()

        val _isSpeaking = MutableStateFlow(false)
        override val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

        override val lastSpeechError = MutableStateFlow<AssistantSpeechError?>(null)
        override val lastTtsError = MutableStateFlow<AssistantTtsError?>(null)

        var isAvailable = true
        var startListeningCalled = false
        var stopListeningCalled = false
        var cancelListeningCalled = false
        var cancelListeningCallCount = 0
        var speakCalled = false
        var stopSpeakingCalled = false
        var stopSpeakingCallCount = 0
        var releaseCalled = false

        var lastSpokenText: String? = null
        var onFinalCallback: ((String) -> Unit)? = null
        var onErrorCallback: ((AssistantSpeechError) -> Unit)? = null
        var onDoneCallback: (() -> Unit)? = null
        var onSpeakErrorCallback: ((AssistantTtsError) -> Unit)? = null
        var shouldFailSpeak = false

        override fun isSpeechRecognitionAvailable(): Boolean = isAvailable

        override suspend fun startListening(
            onFinalTranscript: (String) -> Unit,
            onError: (AssistantSpeechError) -> Unit
        ): AssistantResult<Unit> {
            startListeningCalled = true
            _voiceState.value = AssistantVoiceState.LISTENING
            onFinalCallback = onFinalTranscript
            onErrorCallback = onError
            return AssistantResult.Success(Unit)
        }

        override fun stopListening() {
            stopListeningCalled = true
            _voiceState.value = AssistantVoiceState.PROCESSING
        }

        override fun cancelListening() {
            cancelListeningCalled = true
            cancelListeningCallCount++
            _voiceState.value = AssistantVoiceState.IDLE
        }

        override suspend fun speak(
            text: String,
            utteranceId: String,
            onDone: () -> Unit
        ): AssistantResult<Unit> = speak(text, utteranceId, onDone, null)

        override suspend fun speak(
            text: String,
            utteranceId: String,
            onDone: () -> Unit,
            onError: ((AssistantTtsError) -> Unit)?
        ): AssistantResult<Unit> {
            speakCalled = true
            lastSpokenText = text
            onDoneCallback = onDone
            onSpeakErrorCallback = onError
            if (shouldFailSpeak) {
                return AssistantResult.Failure("TTS engine failure", ttsError = AssistantTtsError.InitializationFailed)
            }
            _isSpeaking.value = true
            _voiceState.value = AssistantVoiceState.SPEAKING
            return AssistantResult.Success(Unit)
        }

        override fun stopSpeaking() {
            stopSpeakingCalled = true
            stopSpeakingCallCount++
            _isSpeaking.value = false
            _voiceState.value = AssistantVoiceState.IDLE
        }

        override fun release() {
            releaseCalled = true
            _voiceState.value = AssistantVoiceState.IDLE
        }
    }

    private class FakeOrchestrator : AiOrchestrator {
        var lastRequest: AiRequest? = null
        override fun getProvider(type: ProviderType): AiProvider? = null
        override fun getAllProviders(): List<AiProvider> = emptyList()
        override suspend fun checkProviderStatuses() = emptyMap<ProviderType, com.cybernexus.ai.domain.ai.model.ProviderStatus>()
        override fun cancelRequest(requestId: String) {}

        override suspend fun process(request: AiRequest): AiResponse {
            lastRequest = request
            return AiResponse(
                requestId = request.id,
                provider = ProviderType.LOCAL,
                status = AiResponseStatus.SUCCESS,
                resultContent = "Always verify the sender before entering passkeys.",
                confidenceScore = 0.95f,
                executionLatencyMs = 15L
            )
        }
    }

    private lateinit var fakeRepo: FakeAssistantRepository
    private lateinit var fakeOrchestrator: FakeOrchestrator
    private lateinit var useCase: ProcessVoiceCommandUseCase
    private lateinit var viewModel: NexusAssistantViewModel

    @Before
    fun setUp() {
        fakeRepo = FakeAssistantRepository()
        fakeOrchestrator = FakeOrchestrator()

        val linkRepo = object : LinkIntelligenceRepository {
            override suspend fun analyzeLink(
                rawUrl: String,
                deepScanEnabled: Boolean,
                sslValidationEnabled: Boolean,
                redirectUnpackingEnabled: Boolean,
                processingPreference: ProcessingPreference
            ) = LinkAnalysisResult(
                id = "1",
                targetUrl = rawUrl,
                normalizedUrl = NormalizedUrl(rawInput = rawUrl, scheme = "https", host = "safe.com", port = 443, path = "", query = null, fragment = null, isIpAddress = false, isIpv6 = false, isPrivateOrLoopback = false, isUnusualPort = false, hasUserInfo = false, userInfoText = null, hasPunycode = false, punycodeDecodedHost = null, subdomainCount = 1, fullUrl = rawUrl),
                structureFindings = emptyList(),
                redirectAnalysis = null,
                domainIntelligence = null,
                riskAssessment = LinkRiskAssessment(10, LinkRiskLevel.LOW, "Safe", "Allow", emptyList(), emptyList(), emptyList()),
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }

        val msgRepo = object : MessageIntelligenceRepository {
            override suspend fun analyzeMessage(message: String, sender: String?, processingPreference: ProcessingPreference) = MessageAnalysisResult(
                id = "1",
                rawMessage = message,
                sender = sender,
                detectedLanguage = DetectedLanguage.ENGLISH,
                languageConfidence = 1.0f,
                extractedUrls = emptyList(),
                urlAnalyses = emptyList(),
                findings = emptyList(),
                riskAssessment = MessageRiskAssessment(10, MessageRiskLevel.LOW, "Safe message", "None", emptyList(), emptyList(), emptySet()),
                aiAssessment = null,
                analyzedAtMs = System.currentTimeMillis()
            )
        }

        val qrRepo = object : QrShieldRepository {
            override suspend fun analyzeQrPayload(payload: String, processingPreference: ProcessingPreference) = QrAnalysisResult(
                id = "1", parsedPayload = ParsedQrPayload(payload, QrPayloadType.PLAIN_TEXT, payload),
                urlAnalyses = emptyList(), findings = emptyList(),
                riskAssessment = QrRiskAssessment(10, QrRiskLevel.LOW, "Safe QR", "None", emptyList(), emptyList(), emptySet()),
                aiAssessment = null, analyzedAtMs = System.currentTimeMillis()
            )
        }

        val oppRepo = object : OpportunityXRayRepository {
            override suspend fun analyzeOpportunity(content: String, companyName: String?, processingPreference: ProcessingPreference) = OpportunityAnalysisResult(
                id = "1", companyInput = companyName, rawContent = content, extractedData = ExtractedOpportunityData(),
                riskAssessment = OpportunityRiskAssessment(10, OpportunityRiskLevel.LOW, "Legit job", "None", emptyList(), emptyList(), emptySet()),
                findings = emptyList(), urlAnalyses = emptyList(), qrAnalyses = emptyList(), aiAssessment = null, analyzedAtMs = System.currentTimeMillis()
            )
        }

        useCase = ProcessVoiceCommandUseCase(
            orchestrator = fakeOrchestrator,
            linkUseCase = AnalyzeLinkUseCase(linkRepo),
            messageUseCase = AnalyzeMessageUseCase(msgRepo),
            qrUseCase = AnalyzeQrPayloadUseCase(qrRepo),
            opportunityUseCase = AnalyzeOpportunityUseCase(oppRepo),
            sanitizer = SensitiveDataSanitizerImpl()
        )

        viewModel = NexusAssistantViewModel(
            repository = fakeRepo,
            processVoiceCommandUseCase = useCase,
            coroutineScope = CoroutineScope(Dispatchers.Unconfined)
        )
    }

    @Test
    fun initialState_reflectsRepositoryAndDefaultValues() {
        val state = viewModel.uiState.value
        assertEquals(AssistantVoiceState.IDLE, state.voiceState)
        assertFalse(state.isListening)
        assertFalse(state.isSpeaking)
        assertTrue(state.isSpeechServiceAvailable)
        assertTrue(state.isTtsReady)
        assertFalse(state.isMicPermissionGranted)
        assertNull(state.errorMessage)
    }

    @Test
    fun onMicClick_withoutPermission_setsPermissionErrorMessage() {
        viewModel.onMicClick()

        val state = viewModel.uiState.value
        assertFalse(fakeRepo.startListeningCalled)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage?.contains("permission") ?: false)
    }

    @Test
    fun setMicPermission_updatesPermissionStateAndClearsErrorWhenGranted() {
        viewModel.setMicPermission(true)

        val state = viewModel.uiState.value
        assertTrue(state.isMicPermissionGranted)
        assertNull(state.errorMessage)
    }

    @Test
    fun onMicClick_withPermission_startsListeningSession() {
        viewModel.setMicPermission(true)
        viewModel.onMicClick()

        assertTrue(fakeRepo.startListeningCalled)
        assertEquals(AssistantVoiceState.LISTENING, viewModel.uiState.value.voiceState)
        assertTrue(viewModel.uiState.value.isListening)
    }

    @Test
    fun onMicClick_whileListening_stopsListening() {
        viewModel.setMicPermission(true)
        viewModel.onMicClick()
        assertTrue(viewModel.uiState.value.isListening)

        viewModel.onMicClick()

        assertTrue(fakeRepo.stopListeningCalled)
    }

    @Test
    fun onMicClick_whileSpeaking_stopsSpeaking() {
        viewModel.setMicPermission(true)
        fakeRepo._isSpeaking.value = true
        fakeRepo._voiceState.value = AssistantVoiceState.SPEAKING

        viewModel.onMicClick()

        assertTrue(fakeRepo.stopSpeakingCalled)
    }

    @Test
    fun onMicClick_whileProcessing_ignoresDuplicateStart() {
        viewModel.setMicPermission(true)
        fakeRepo._voiceState.value = AssistantVoiceState.PROCESSING

        viewModel.onMicClick()

        assertFalse(fakeRepo.startListeningCalled)
    }

    @Test
    fun startListening_recognitionSuccess_processesCommandAndSpeaks() {
        viewModel.setMicPermission(true)
        viewModel.onMicClick()

        fakeRepo.onFinalCallback?.invoke("How do hardware passkeys work?")

        val state = viewModel.uiState.value
        assertEquals("How do hardware passkeys work?", state.recognizedTranscript)
        assertNotNull(state.assistantResponse)
        assertTrue(fakeRepo.speakCalled)
        assertTrue(fakeRepo.lastSpokenText?.contains("passkeys") ?: false)
    }

    @Test
    fun startListening_recognitionError_updatesErrorState() {
        viewModel.setMicPermission(true)
        viewModel.onMicClick()

        fakeRepo.onErrorCallback?.invoke(AssistantSpeechError.NoSpeechDetected)

        val state = viewModel.uiState.value
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage?.contains("No speech detected") ?: false)
    }

    @Test
    fun submitManualText_processesQueryAndSpeaks() {
        viewModel.submitManualText("Check link https://safe.com")

        val state = viewModel.uiState.value
        assertEquals("Check link https://safe.com", state.recognizedTranscript)
        assertNotNull(state.assistantResponse)
        assertTrue(fakeRepo.speakCalled)
    }

    @Test
    fun submitManualText_blankText_ignored() {
        viewModel.submitManualText("   ")

        val state = viewModel.uiState.value
        assertEquals("", state.recognizedTranscript)
        assertNull(state.assistantResponse)
        assertFalse(fakeRepo.speakCalled)
    }

    @Test
    fun clearError_resetsErrorMessage() {
        viewModel.setMicPermission(false)
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.clearError()

        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun onCleared_releasesRepositoryResources() {
        viewModel.onMicClick()
        viewModel.onCleared()

        assertTrue(fakeRepo.releaseCalled)
    }

    @Test
    fun onScreenExit_whileSpeaking_stopsSpeakingAndRestoresIdle() {
        viewModel.setMicPermission(true)
        fakeRepo._isSpeaking.value = true
        fakeRepo._voiceState.value = AssistantVoiceState.SPEAKING

        viewModel.onScreenExit()

        assertTrue("TTS playback must be halted on screen exit", fakeRepo.stopSpeakingCalled)
        assertEquals(AssistantVoiceState.IDLE, viewModel.uiState.value.voiceState)
        assertFalse(viewModel.uiState.value.isSpeaking)
        assertFalse("Activity-scoped ViewModel repository must NOT be destroyed on screen exit", fakeRepo.releaseCalled)
    }

    @Test
    fun onScreenExit_whileListening_cancelsListeningAndRestoresIdle() {
        viewModel.setMicPermission(true)
        viewModel.onMicClick()
        assertTrue(viewModel.uiState.value.isListening)

        viewModel.onScreenExit()

        assertTrue("Microphone listening must be cancelled on screen exit", fakeRepo.cancelListeningCalled)
        assertEquals(AssistantVoiceState.IDLE, viewModel.uiState.value.voiceState)
        assertFalse(viewModel.uiState.value.isListening)
        assertFalse("Activity-scoped ViewModel repository must NOT be destroyed on screen exit", fakeRepo.releaseCalled)
    }

    @Test
    fun onScreenExit_clearsPartialTranscript_preservesRecognizedTranscriptAndResponse() {
        viewModel.setMicPermission(true)
        viewModel.submitManualText("Check link https://safe.com")
        fakeRepo._partialTranscript.value = "listening part..."

        viewModel.onScreenExit()

        val state = viewModel.uiState.value
        assertEquals("", state.partialTranscript)
        assertEquals("Check link https://safe.com", state.recognizedTranscript)
        assertNotNull(state.assistantResponse)
        assertEquals(AssistantVoiceState.IDLE, state.voiceState)
    }

    @Test
    fun onScreenExit_suppressesSpeechSynthesisWhenScreenInactive() {
        viewModel.setMicPermission(true)
        viewModel.onScreenExit() // Screen leaves composition

        // Process a query while screen is inactive
        viewModel.processTranscript("Analyze threat query")

        // Response is saved in state but speech synthesis must be suppressed
        assertNotNull(viewModel.uiState.value.assistantResponse)
        assertFalse("Audio playback must not occur after leaving screen", fakeRepo.speakCalled)
    }

    @Test
    fun onScreenEnter_restoresUsableIdleStateAndPermitsSpeechPlayback() {
        viewModel.setMicPermission(true)
        fakeRepo._voiceState.value = AssistantVoiceState.ERROR

        viewModel.onScreenEnter()

        assertEquals(AssistantVoiceState.IDLE, viewModel.uiState.value.voiceState)

        // Commands after re-entering screen play speech normally
        viewModel.processTranscript("Analyze threat query")
        assertTrue(fakeRepo.speakCalled)
    }

    @Test
    fun onScreenExit_duplicateCall_avoidsDuplicateCleanupCalls() {
        viewModel.setMicPermission(true)
        viewModel.onMicClick()
        assertTrue(viewModel.uiState.value.isListening)

        viewModel.onScreenExit()
        val cancelCountFirst = fakeRepo.cancelListeningCallCount
        val stopSpeakingCountFirst = fakeRepo.stopSpeakingCallCount

        assertEquals(1, cancelCountFirst)
        assertEquals(1, stopSpeakingCountFirst)

        // Duplicate screen exit invocation (e.g., ON_STOP + Compose onDispose)
        viewModel.onScreenExit()

        assertEquals("Duplicate onScreenExit must not re-invoke cancelListening()", cancelCountFirst, fakeRepo.cancelListeningCallCount)
        assertEquals("Duplicate onScreenExit must not re-invoke stopSpeaking()", stopSpeakingCountFirst, fakeRepo.stopSpeakingCallCount)
    }

    @Test
    fun onScreenExit_whileInactive_suppressesStaleAudioAndDecibelUpdates() {
        viewModel.setMicPermission(true)
        viewModel.onScreenExit()

        // Attempt starting a listening session while screen is inactive
        viewModel.startListeningSession()
        assertFalse("Listening must not start when screen is inactive", fakeRepo.startListeningCalled)

        // Stale decibel updates from background audio must be clamped to 0
        fakeRepo._rmsLevel.value = 8.5f
        assertEquals(0f, viewModel.uiState.value.rmsDbLevel, 0.001f)

        // Stale partial transcript updates must be ignored
        fakeRepo._partialTranscript.value = "ignored background audio"
        assertEquals("", viewModel.uiState.value.partialTranscript)

        // Stale repository voiceState changes while inactive must not pollute UI voiceState
        fakeRepo._voiceState.value = AssistantVoiceState.LISTENING
        assertEquals(AssistantVoiceState.IDLE, viewModel.uiState.value.voiceState)
    }

    // ==========================================
    // STEP 3: SEQUENTIAL VOICE NAVIGATION TESTS
    // ==========================================

    @Test
    fun sequentialNavigation_speechStartsBeforeNavigation_andNoNavigationBeforeCompletion() {
        val navEvents = mutableListOf<NavDestination>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            viewModel.navigationEvents.collect { navEvents.add(it) }
        }

        viewModel.processTranscript("Open Message Intelligence")

        assertTrue("Confirmation speech must start", fakeRepo.speakCalled)
        assertEquals("Opening Message Intelligence.", fakeRepo.lastSpokenText)
        assertTrue("Navigation MUST NOT execute before TTS speech completes", navEvents.isEmpty())
        job.cancel()
    }

    @Test
    fun sequentialNavigation_successfulSpeechCompletion_emitsExactlyOneNavigationEvent() {
        val navEvents = mutableListOf<NavDestination>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            viewModel.navigationEvents.collect { navEvents.add(it) }
        }

        viewModel.processTranscript("Open Message Intelligence")
        assertTrue(navEvents.isEmpty())

        // Simulate successful onDone speech completion callback
        fakeRepo.onDoneCallback?.invoke()

        assertEquals("Exactly one navigation event must be emitted upon TTS completion", 1, navEvents.size)
        assertEquals(NavDestination.MessageIntelligence, navEvents[0])
        job.cancel()
    }

    @Test
    fun sequentialNavigation_ttsSynthesisError_preventsNavigationAndDisplaysError() {
        val navEvents = mutableListOf<NavDestination>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            viewModel.navigationEvents.collect { navEvents.add(it) }
        }

        viewModel.processTranscript("Open Link Scanner")
        assertTrue(navEvents.isEmpty())

        // Simulate TTS synthesis failure
        fakeRepo.onSpeakErrorCallback?.invoke(AssistantTtsError.SynthesisError("Audio hardware synthesis error", -1))

        assertTrue("Navigation must NOT occur on TTS synthesis failure", navEvents.isEmpty())
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.errorMessage?.contains("failed") ?: false)
        job.cancel()
    }

    @Test
    fun sequentialNavigation_ttsDispatchFailure_preventsNavigation() {
        val navEvents = mutableListOf<NavDestination>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            viewModel.navigationEvents.collect { navEvents.add(it) }
        }

        fakeRepo.shouldFailSpeak = true
        viewModel.processTranscript("Open QR Shield")

        assertTrue("Navigation must NOT occur if speak dispatch fails immediately", navEvents.isEmpty())
        assertNotNull(viewModel.uiState.value.errorMessage)
        job.cancel()
    }

    @Test
    fun sequentialNavigation_ttsInterruption_preventsNavigation() {
        val navEvents = mutableListOf<NavDestination>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            viewModel.navigationEvents.collect { navEvents.add(it) }
        }

        viewModel.processTranscript("Open Opportunity X-Ray")
        assertTrue(navEvents.isEmpty())

        // User or system interrupts active speech
        viewModel.stopSpeaking()

        // Platform callback arrives late after interruption
        fakeRepo.onDoneCallback?.invoke()

        assertTrue("Interrupted speech must cancel pending navigation", navEvents.isEmpty())
        job.cancel()
    }

    @Test
    fun sequentialNavigation_screenExitDuringSpeech_preventsNavigation() {
        val navEvents = mutableListOf<NavDestination>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            viewModel.navigationEvents.collect { navEvents.add(it) }
        }

        viewModel.processTranscript("Open App Security")
        val pendingCallback = fakeRepo.onDoneCallback
        assertTrue(navEvents.isEmpty())

        // User navigates away / screen exits composition mid-speech
        viewModel.onScreenExit()

        // Stale platform callback fires after screen exit
        pendingCallback?.invoke()

        assertTrue("Exiting the screen during speech must permanently cancel navigation", navEvents.isEmpty())
        job.cancel()
    }

    @Test
    fun sequentialNavigation_duplicateRequest_executesNavigationOnceForNewestRequest() {
        val navEvents = mutableListOf<NavDestination>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            viewModel.navigationEvents.collect { navEvents.add(it) }
        }

        // First command dispatched
        viewModel.processTranscript("Open Message Intelligence")
        val firstCallback = fakeRepo.onDoneCallback

        // Second command dispatched before first finishes
        viewModel.processTranscript("Go to Dashboard")
        val secondCallback = fakeRepo.onDoneCallback

        // Stale first callback fires
        firstCallback?.invoke()
        assertTrue("Stale first command callback must not trigger navigation", navEvents.isEmpty())

        // Newest command callback fires
        secondCallback?.invoke()
        assertEquals("Newest command must execute navigation exactly once", 1, navEvents.size)
        assertEquals(NavDestination.Dashboard, navEvents[0])
        job.cancel()
    }

    @Test
    fun sequentialNavigation_reEnteringScreen_doesNotTriggerStaleNavigation() {
        val navEvents = mutableListOf<NavDestination>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            viewModel.navigationEvents.collect { navEvents.add(it) }
        }

        viewModel.processTranscript("Open Threat Connection")
        val staleCallback = fakeRepo.onDoneCallback

        viewModel.onScreenExit()
        viewModel.onScreenEnter()

        // Stale callback from prior session fires after re-entering
        staleCallback?.invoke()

        assertTrue("Re-entering the screen must not trigger stale navigation", navEvents.isEmpty())
        job.cancel()
    }

    @Test
    fun sequentialNavigation_ttsTimeout_preventsNavigationAndDisplaysError() = runBlocking {
        val testScope = CoroutineScope(Dispatchers.Unconfined + Job())
        val testVm = NexusAssistantViewModel(
            repository = fakeRepo,
            processVoiceCommandUseCase = useCase,
            coroutineScope = testScope,
            navigationTimeoutMs = 100L
        )
        val navEvents = mutableListOf<NavDestination>()
        val job = testScope.launch {
            testVm.navigationEvents.collect { navEvents.add(it) }
        }

        testVm.processTranscript("Open Message Intelligence")
        // Do not invoke onDoneCallback (simulating audio engine hang)
        kotlinx.coroutines.delay(200L)

        assertTrue("Navigation must NOT occur upon timeout", navEvents.isEmpty())
        assertNotNull(testVm.uiState.value.errorMessage)
        assertTrue(testVm.uiState.value.errorMessage?.contains("timed out") ?: false)
        job.cancel()
        testScope.cancel()
    }

    @Test
    fun sequentialNavigation_unsupportedDestination_doesNotTriggerNavigation() {
        val navEvents = mutableListOf<NavDestination>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            viewModel.navigationEvents.collect { navEvents.add(it) }
        }

        viewModel.processTranscript("Open Settings")

        fakeRepo.onDoneCallback?.invoke()
        assertTrue("Unsupported destinations must never emit navigation events", navEvents.isEmpty())
        job.cancel()
    }
}
