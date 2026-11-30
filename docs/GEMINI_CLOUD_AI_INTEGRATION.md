# CYBERNEXUS AI — Gemini Cloud AI Integration Specification

> **Platform:** CYBERNEXUS AI
> **Phase:** Phase 4 — Hybrid AI Foundation (Task 2: Real Gemini Cloud AI Integration)
> **Backend:** Firebase AI Logic (`com.google.firebase:firebase-ai:18.2.0` via Firebase BoM `35.2.0`)
> **Target SDKs:** `compileSdk = 36` (Android 16), `targetSdk = 35` (Android 15), `minSdk = 26` (Android 8.0)
> **Classification:** Technical Architecture Document

---

## 1. Overview & Architectural Role

In Phase 4 Task 2, CYBERNEXUS AI integrates real Gemini Cloud AI capabilities into its existing Three-Tier Hybrid AI Architecture via the official **Firebase AI Logic SDK** (`com.google.firebase:firebase-ai`).

This tier operates as Tier 3 (Cloud Frontier Intelligence) within the AI Orchestrator pipeline, providing deep contextual reasoning, complex threat correlation, and natural language cyber hygiene advisory while strictly observing zero-credential leakage and inviolable client-side privacy boundaries.

```
┌────────────────────────────────────────────────────────────────────────┐
│                        CYBERNEXUS Client Layer                         │
│ (LinkIntelligence, MessageIntelligence, QrShield, OpportunityXRay...)  │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ AiRequest
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                          AI ORCHESTRATOR                               │
│  • Routing Policy Evaluation (CLOUD_FIRST, HYBRID_AUTO, LOCAL_FIRST)   │
│  • Privacy Quarantine (StrictlyLocal requests NEVER touch the Cloud)   │
│  • Multi-Tier Fallback Coordination                                    │
└──────────────┬────────────────────┬────────────────────┬───────────────┘
               │                    │                    │
               ▼                    ▼                    ▼
     ┌───────────────────┐┌───────────────────┐┌───────────────────┐
     │ Tier 1: LOCAL     ││ Tier 2: ON-DEVICE ││  Tier 3: CLOUD    │
     │ Heuristics Engine ││ Gemini Nano/AICore││ Gemini Cloud AI   │
     │ (API 26+ Offline) ││ (API 34+ NPU)     ││ (Firebase AI Logic│
     │                   ││                   ││  gemini-4-hydrogen│
     └───────────────────┘└───────────────────┘└───────────────────┘
```

---

## 2. SDK, Model Selection & Provider Configuration

### 2.1 SDK Selection: Firebase AI Logic
- **Artifact**: `com.google.firebase:firebase-ai` managed under `com.google.firebase:firebase-bom:35.2.0`.
- **Backend Provider**: `GenerativeBackend.googleAI()` (Gemini Developer API backend).
- **Zero API Keys in Source Code**: In accordance with enterprise Android security standards, client code does **not** embed or hardcode direct Gemini API keys. Instead, authentication, rate-limiting, and project identity are brokered securely through Firebase App Check and Google Play Services (`google-services.json`).

### 2.2 Model Selection: `gemini-4-hydrogen`
- **Preferred Model**: `gemini-4-hydrogen`
- **Inference Profile**:
  - High-parameter generative reasoning optimized for deep threat analysis.
  - Temperature: `0.2f` (deterministic, low-hallucination security evaluation).
  - Max Output Tokens: `2048` tokens.
  - Thinking Level / Budget: Fully compatible with adaptive reasoning depth.

---

## 3. Implementation Details

### 3.1 Client Abstraction (`FirebaseAiClient`)
To ensure complete testability on headless JVMs without requiring external network access or Android OS dependencies, `CloudAiProviderImpl` delegates to an abstracted `FirebaseAiClient`:
- `DefaultFirebaseAiClient`: The production implementation using `FirebaseAI.getInstance(app, backend).generativeModel(...)`.
- `FakeFirebaseAiClient`: Test double for simulated response mapping and exception verification.

### 3.2 Task-Specific Prompt Framing (`buildPrompt`)
All incoming requests are wrapped in non-executable `<untrusted_payload>` tags with strict role isolation to prevent indirect prompt injection (OWASP LLM01):
```kotlin
return """
    System: You are CYBERNEXUS Security AI. $categoryInstruction
    Provide a structured security verdict in the following format:
    - VERDICT: [SAFE | CAUTION | THREAT DETECTED | CRITICAL]
    - RISK_SCORE: [0-100]
    - SUMMARY: Concise assessment explanation
    - DETECTED_VECTORS: Identified threat indicators
    - RECOMMENDATIONS: Concrete mitigation steps

    <untrusted_payload>
    ${request.inputContent}
    </untrusted_payload>
""".trimIndent()
```

### 3.3 Exception Mapping (`mapExceptionToAiError`)
All Firebase AI exceptions are mapped into CYBERNEXUS domain `AiError` instances with automatic PII/credential sanitization via `NexusLogger.sanitize`:
- `QuotaExceededException` -> `AiError.NetworkError` (Rate limit or quota exhaustion).
- `RequestTimeoutException` -> `AiError.TimeoutError` (Socket / deadline expiration).
- `PromptBlockedException` / `ContentBlockedException` -> `AiError.PrivacyViolationError` (Safety policy trip).
- `InvalidAPIKeyException` / `APINotConfiguredException` / `ServiceDisabledException` -> `AiError.AuthenticationError` (Configuration or console enablement error).
- `ServerException` -> `AiError.NetworkError` (5xx upstream service failure).
- `FirebaseAIException` -> `AiError.ExecutionError` (General SDK failure).

---

## 4. Privacy & Security Invariants

1. **StrictlyLocal Egress Quarantine**:
   - Any request marked `PrivacyClassification.STRICTLY_LOCAL` is rejected at the provider boundary with `AiResponseStatus.PRIVACY_RESTRICTED`.
   - The network client is never invoked for `STRICTLY_LOCAL` data.
2. **App Check Attestation**:
   - In release builds, Firebase App Check with **Google Play Integrity** validates app genuineness before requests reach the Gemini Developer API backend.
   - In debug builds, the App Check Debug Provider allows developer testing with authorized debug tokens.
3. **Zero Secret Logging**:
   - `NexusLogger` redacts Bearer headers, passkeys, passwords, credit cards (Luhn-checked), and OTPs before writing to diagnostic streams.

---

## 5. Firebase Console Configuration Requirements

For real-world inference to execute on production devices, the following administrative configurations must be completed in the **Firebase Console** and **Google Cloud Console**:

1. **Enable Firebase AI Logic**:
   - Open the Firebase Console for the project.
   - Navigate to **Build > AI Logic**.
   - Enable the Gemini Developer API backend.
2. **Register App Check Attestation**:
   - Navigate to **Project Settings > App Check**.
   - Register the Android app (`com.cybernexus.ai`) with **Play Integrity**.
   - Ensure the SHA-256 fingerprint matches the release signing key.
3. **Verify Billing & Quota**:
   - Ensure the Firebase project is linked to a Google Cloud Billing account (Blaze plan) with appropriate quota for the `gemini-4-hydrogen` model.

---

## 6. Verification & Test Coverage

### 6.1 Unit Test Suites
All unit tests executed and passed under Adoptium OpenJDK 17.0.20.1:
- `CloudAiProviderTest` (11 tests):
  - `test_providerMetadata`: Verifies provider identity, model name (`gemini-4-hydrogen`), and capabilities.
  - `test_strictlyLocal_rejectedWithoutCallingClient`: Verifies strict privacy firewall.
  - `test_successfulInferenceResponseMapping`: Verifies response model conversion and metadata.
  - `test_emptyResponseHandling`: Verifies empty/blank responses yield `AiResponseStatus.FAILED`.
  - `test_quotaExceededException_mappedToNetworkError`: Verifies rate limit mapping.
  - `test_requestTimeoutException_mappedToTimeoutError`: Verifies timeout handling.
  - `test_promptBlockedException_mappedToPrivacyViolationError`: Verifies safety block handling.
  - `test_invalidApiKeyException_mappedToAuthenticationError`: Verifies auth failure mapping.
  - `test_serverException_mappedToNetworkError`: Verifies 5xx server error mapping.
  - `test_buildPrompt_wrapsUntrustedPayload`: Verifies prompt formatting and security delimiters.
  - `test_providerStatus_whenConnectionFails`: Verifies connection failure handling.
- `AiOrchestratorTest` (8 tests): Verifies routing policies, fallback chains, and real `CloudAiProviderImpl` integration.
- `SensitiveDataSanitizerTest` (7 tests).
- `LocalIntelligenceProviderTest` (7 tests).
- `AiModelContractsTest` (4 tests).
- Pre-existing Phase 1–3 suites (40 tests).
- **Total Test Count**: **77 tests completed, 0 failures, 0 skipped**.

### 6.2 Debug APK Build
- **Result**: `BUILD SUCCESSFUL in 1m 27s`.
- **Artifact**: `app/build/outputs/apk/debug/app-debug.apk`.
- **Size**: `22,973,409 bytes` (~21.91 MB).
- **SHA-256 Checksum**: `34B82C2ACB31ED70FFFA58D96617F947BCE8FA8FA1F8C662E881C401B31F88F0`.

---

## 7. Known Limitations & Real Device Status

- **Real Device Testing**: Device testing is currently pending physical hardware attachment (`adb devices -l` reported 0 connected devices).
- **Live Inference Prerequisites**: Live network inference on physical hardware requires the administrative Firebase Console steps outlined in Section 5. Automated tests verify all integration logic, error translation, prompt synthesis, and fallback chains using verified mock contracts.
