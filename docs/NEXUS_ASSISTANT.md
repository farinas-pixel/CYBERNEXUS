# CYBERNEXUS AI — Phase 4 Task 8: Nexus AI Assistant
## Voice-First Cybersecurity Intelligence & Defensive Command Engine

---

## 1. Executive Summary

**Nexus AI Assistant** is the voice-first cybersecurity interaction layer of CYBERNEXUS AI. It provides hands-free, low-latency, and privacy-quarantined threat analysis, cybersecurity advisory, and sequential voice navigation across the application's defensive modules.

Operating on a strict **Zero Raw-Audio Persistence** invariant and **STRICTLY_LOCAL Privacy Quarantine**, the assistant processes user voice input entirely in volatile memory, classifies cybersecurity intents, delegates forensic analysis to existing domain engines (Link Intelligence, Message Intelligence, QR Shield, Opportunity X-Ray, and AiOrchestrator), and synthesizes spoken guidance through on-device Text-to-Speech (TTS) before sequentially executing voice navigation.

---

## 2. Clean Architecture Structure

The assistant engine strictly adheres to Clean Architecture separation across UI, Presentation, Domain, and Data layers:

```
[UI Layer - Jetpack Compose]
  NexusAssistantScreen.kt (Voice Orb Visualizer, RMS Decibels, Spoken Transcripts, Navigation Effects)
      │
[Presentation Layer - MVI ViewModel]
  NexusAssistantViewModel.kt (State Machine, Navigation Events SharedFlow, Session Invalidation)
      │
[Domain Layer - Pure Kotlin]
  ├─► ProcessVoiceCommandUseCase.kt (Intent Classification, Navigation Routing, Privacy Enforcement)
  ├─► NexusAssistantRepository.kt (Clean Architecture Domain Contract)
  └─► AssistantModels.kt (Voice States, Voice Intents, Error Classifications, UI State)
      │
[Data Layer - Platform Services & Integration]
  NexusAssistantRepositoryImpl.kt (Audio Mutual Exclusion, Session Token Guarding)
      ├─► SpeechRecognitionService.kt / AndroidSpeechRecognizerService.kt
      │       └─► SystemSpeechClient.kt (Android SpeechRecognizer & RecognitionListener)
      ├─► TextToSpeechService.kt / AndroidTextToSpeechService.kt
      │       └─► SystemTtsClient.kt (Android TextToSpeech & AudioManager Audio Focus)
      ├─► SensitiveDataSanitizer.kt (Privacy Quarantine & Redaction)
      ├─► AiOrchestrator.kt (Three-Tier Hybrid AI Orchestrator)
      ├─► LinkIntelligenceRepository.kt (Phishing & Domain Forensic Engine)
      ├─► MessageIntelligenceRepository.kt (Smishing & Social Engineering Engine)
      ├─► QrShieldRepository.kt (Quishing & Weaponized QR Engine)
      └─► OpportunityXRayRepository.kt (Employment & Financial Fraud Engine)
```

---

## 3. Domain Models and Repository Contracts

### 3.1 Five Lifecycle Voice States

The voice assistant state machine is governed by `AssistantVoiceState`:

| State | Description | Audio Hardware State |
|---|---|---|
| `IDLE` | Standby awaiting explicit user interaction. Default entry and post-cleanup state. | Microphone: OFF, TTS: OFF |
| `LISTENING` | Active listening session capturing spoken audio and RMS decibel levels. | Microphone: ON, TTS: OFF |
| `PROCESSING` | Intent classification, forensic analysis delegation, or inference in progress. | Microphone: OFF, TTS: OFF |
| `SPEAKING` | Synthesizing and outputting spoken defensive intelligence via TTS. | Microphone: OFF, TTS: ON |
| `ERROR` | Unrecoverable speech recognition, synthesis, or domain failure encountered. | Microphone: OFF, TTS: OFF |

### 3.2 Voice Intent Hierarchy

User spoken queries are classified into structured domain intents (`AssistantVoiceIntent`):

- `GeneralCyberInquiry(val prompt: String)`: General defensive questions routed to the `AiOrchestrator`.
- `LinkAnalysis(val url: String)`: Malicious URL, domain, or website audits routed to `AnalyzeLinkUseCase`.
- `MessageAnalysis(val messageText: String, val sender: String?)`: SMS/chat smishing analysis routed to `AnalyzeMessageUseCase`.
- `QrAnalysis(val payload: String)`: QR/barcode threat evaluations routed to `AnalyzeQrPayloadUseCase`.
- `OpportunityAudit(val content: String, val companyName: String?)`: Job or investment fraud audits routed to `AnalyzeOpportunityUseCase`.
- `NavigationRequest(val targetScreen: String, val destination: NavDestination?)`: Voice navigation request targeting a verified destination.
- `Unknown(val rawTranscript: String)`: Ambiguous or unparseable queries requiring clarification.

### 3.3 Domain Repository Contract

`NexusAssistantRepository` exposes pure Kotlin reactive flows and operations without framework leakage:

```kotlin
interface NexusAssistantRepository {
    val voiceState: StateFlow<AssistantVoiceState>
    val rmsLevel: StateFlow<Float>
    val partialTranscript: StateFlow<String>
    val isTtsReady: StateFlow<Boolean>
    val isSpeaking: StateFlow<Boolean>
    val lastSpeechError: StateFlow<AssistantSpeechError?>
    val lastTtsError: StateFlow<AssistantTtsError?>

    fun isSpeechRecognitionAvailable(): Boolean
    suspend fun startListening(
        onFinalTranscript: (String) -> Unit,
        onError: (AssistantSpeechError) -> Unit = {}
    ): AssistantResult<Unit>
    fun stopListening()
    fun cancelListening()
    suspend fun speak(
        text: String,
        utteranceId: String = UUID.randomUUID().toString(),
        onDone: () -> Unit = {}
    ): AssistantResult<Unit>
    fun stopSpeaking()
    fun release()
}
```

---

## 4. Speech Recognition & Text-To-Speech Integration

### 4.1 Android SpeechRecognizer Integration

Speech recognition is decoupled through `SpeechClient` and implemented by `SystemSpeechClient`:
- Wraps Android's native `android.speech.SpeechRecognizer`.
- Listens via `RecognitionListener` for `onRmsChanged`, `onPartialResults`, `onResults`, and `onError`.
- Streams normalized decibel telemetry (`rmsDbLevel`) in real time to drive the interactive UI Voice Orb.
- Maps Android speech error codes (`ERROR_AUDIO`, `ERROR_CLIENT`, `ERROR_INSUFFICIENT_PERMISSIONS`, `ERROR_NETWORK`, `ERROR_NO_MATCH`, `ERROR_RECOGNIZER_BUSY`, `ERROR_SPEECH_TIMEOUT`) into strongly-typed `AssistantSpeechError` domain models.

### 4.2 Android TextToSpeech & Audio Focus Interruption Hardening

Speech synthesis is managed by `AndroidTextToSpeechService` backed by `SystemTtsClient`:
- Initializes `android.speech.tts.TextToSpeech` with fallback locale negotiation (Default Locale -> English US).
- Manages audio focus requests using `AudioFocusRequest` (API 26+) with `USAGE_ASSISTANCE_NAVIGATION_GUIDANCE` and `CONTENT_TYPE_SPEECH`.
- **Audio Focus Loss Hardening**: Implements explicit `AudioManager.OnAudioFocusChangeListener` handling:
  - `AUDIOFOCUS_LOSS`: Permanent focus loss (e.g., third-party media player started).
  - `AUDIOFOCUS_LOSS_TRANSIENT`: Transient focus loss (e.g., incoming phone call, alarm).
  - `AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK`: Transient duck loss.
- **Immediate Halt Invariant**: Because CYBERNEXUS AI delivers critical security advice, ducking or quiet playback is prohibited. All three focus loss events immediately halt speech playback, abandon audio focus, and reset `isSpeaking` to `false`.
- **Idempotency & Late Callback Protection**: Repeated focus-loss callbacks are idempotent. Session tokens ensure stale completion callbacks cannot falsely restore `isSpeaking` or advance navigation.

---

## 5. Security, Privacy, and Mutual Exclusion Invariants

### 5.1 Microphone/TTS Mutual Exclusion
To prevent acoustic feedback loops where the assistant transcribes its own spoken output:
1. `startListening()` explicitly stops active TTS playback prior to engaging the microphone.
2. `speak()` immediately cancels any active speech recognition session prior to audio output.

### 5.2 Session-Token Invalidation and Stale Callback Protection
Asynchronous callbacks from background audio engines can arrive after the user has navigated away or cancelled an operation.
- `activeListeningSessionId`: Incremented on each new listening session, cancellation, or release. Stale `onResult` or `onError` callbacks with outdated session tokens are safely discarded.
- `activeSpeechSessionId`: Incremented on every speech dispatch, interruption, or stop. Stale `onDone` callbacks are discarded.
- `activeNavSessionId`: Incremented on navigation cancellation, screen exit, or new requests. Stale navigation executions are blocked.

### 5.3 Screen Lifecycle Cleanup
`NexusAssistantScreen` binds to Android lifecycle events via `DisposableEffect`:
- `ON_STOP`: Invokes `viewModel.onScreenExit()`, immediately halting TTS playback, cancelling microphone capture, clearing volatile transcripts, and resetting the state machine to `IDLE`.
- `ON_START`: Invokes `viewModel.onScreenEnter()`, restoring active UI state and IDLE readiness.
- Screen Disposure: Unregisters lifecycle observers and triggers `onScreenExit()`.
- ViewModel Cleanup (`onCleared()`): Invokes `repository.release()`, destroying native speech recognizer instances and shutting down the TTS engine.

### 5.4 STRICTLY_LOCAL Privacy Quarantine
When users speak transcripts containing sensitive artifacts (API keys, passwords, private SSH keys, OTPs, auth tokens):
1. `SensitiveDataSanitizer` classifies the input as `PrivacyClassification.STRICTLY_LOCAL`.
2. Credentials and secrets are automatically redacted from prompts prior to inference.
3. The request is quarantined exclusively to on-device/local inference providers (`LocalIntelligenceProviderImpl`).
4. External cloud AI providers (Gemini Cloud) are guaranteed zero invocations (`executeCallCount == 0`).

### 5.5 Zero Raw-Audio Persistence
- Raw microphone PCM audio is streamed directly to Android's memory-bounded speech recognizer.
- No audio buffers, WAV files, or temporary recordings are ever written to disk, internal storage, cache, or external media.

---

## 6. Sequential Voice Navigation Architecture

### 6.1 Supported Destinations
Voice navigation commands map strictly to verified, existing `NavDestination` targets:

| Voice Command Triggers | Target `NavDestination` | Spoken Confirmation |
|---|---|---|
| "Open Message Intelligence", "Open SMS Scanner", "Go to Message Intelligence" | `NavDestination.MessageIntelligence` | "Opening Message Intelligence." |
| "Open Link Scanner", "Open Link Intelligence", "Go to Link Scanner" | `NavDestination.LinkIntelligence` | "Opening Link Scanner." |
| "Scan QR Code", "Scan QR", "Open QR Shield", "Go to QR Shield" | `NavDestination.QrShield` | "Opening QR Shield." |
| "Open Opportunity X-Ray", "Go to Opportunity X-Ray", "Open Job Scam Scanner" | `NavDestination.OpportunityXRay` | "Opening Opportunity X-Ray." |
| "Go to Dashboard", "Open Dashboard", "Command Centre" | `NavDestination.Dashboard` | "Opening Dashboard." |
| "Open Privacy Guardian", "Go to Privacy Guardian" | `NavDestination.PrivacyGuardian` | "Opening Privacy Guardian." |
| "Open App Security", "Go to App Security", "Open App Security Review" | `NavDestination.AppSecurity` | "Opening App Security." |
| "Open Threat Connection", "Go to Threat Connection" | `NavDestination.ThreatConnection` | "Opening Threat Connection." |
| "Open Activity History", "Go to Activity History", "Open Security Alerts" | `NavDestination.ActivityHistory` | "Opening Activity History." |

### 6.2 Mandatory Sequential Execution Order
Navigation strictly follows this sequential progression:
1. Intent Recognition: `ProcessVoiceCommandUseCase` parses the voice transcript.
2. Destination Resolution: Verified against real `NavDestination` instances.
3. Spoken Confirmation: Spoken feedback (e.g., "Opening Message Intelligence.") is synthesized.
4. TTS Playback: TTS begins speaking. **Zero navigation occurs before playback completes.**
5. Confirmed TTS `onDone`: The native TTS engine signals successful audio completion.
6. Screen Active Verification: Confirms that `isScreenActive` remains `true`.
7. Request Validity Verification: Confirms that `activeNavSessionId` matches and has not already executed.
8. Event Emission: Emits exactly one event to `_navigationEvents: SharedFlow<NavDestination>`.
9. Compose Navigation: `NexusAssistantScreen` observes the event via `LaunchedEffect` and triggers `navigator.navigate(destination)`.

### 6.3 Navigation Safety Invariants
- **TTS Error**: If synthesis fails, navigation is aborted and an error response is displayed.
- **TTS Interruption**: Audio focus loss or user interruption cancels pending navigation.
- **TTS Timeout**: If speech does not complete within 8000ms, the request is cancelled and an error is logged.
- **Screen Exit**: Navigating away or backgrounding the app during speech cancels pending navigation; no delayed events are emitted.
- **Duplicate Prevention**: Atomic execution checks ensure each navigation command fires at most once.
- **Unsupported Destinations**: Commands targeting nonexistent screens (e.g., "Open Settings") are rejected with spoken guidance of available modules.
- **Ambiguous Commands**: Commands matching multiple modules (e.g., "Open Scanner") elicit a spoken clarification prompt without navigating.

---

## 7. Known Limitations and Physical-Device Verification Requirements

1. **JVM Test Environment vs. Physical Hardware**:
   - JVM unit tests run against Robolectric or test doubles (`FakeSpeechClient`, `FakeTtsClient`).
   - Physical microphone sensitivity, hardware DSP noise cancellation, native Android speech recognition services (Google Speech Services / On-Device Speech Recognition APK), and real audio focus contention from telephony and third-party apps cannot be verified in JVM tests.
   - Physical device verification on an actual Android handset is mandatory before final release.

2. **Offline Speech Recognition Availability**:
   - Availability of offline speech-to-text depends on whether the physical device has offline speech recognition packs downloaded in Android system settings.
   - When offline packs are absent and network connectivity is unavailable, speech recognition falls back gracefully to secondary text input.
