# CYBERNEXUS AI — Hybrid AI Architectural Specification

> **Platform:** CYBERNEXUS AI
> **Phase:** Phase 4 — Hybrid AI Foundation (Task 1, Task 2 & Task 3)
> **Target SDKs:** `compileSdk = 36` (Android 16), `targetSdk = 35` (Android 15), `minSdk = 26` (Android 8.0)
> **Classification:** Technical Architecture Document

---

## 1. Overview & Vision

CYBERNEXUS AI utilizes a **Three-Tier Hybrid AI Architecture** combining deterministic on-device heuristics, edge AI (Gemini Nano on supported hardware), and frontier cloud intelligence (Gemini Cloud models). The objective is to provide real-time, privacy-preserving cybersecurity auditing for URLs, messages, QR codes, financial opportunities, and system posture without leaking sensitive credentials or suffering from network latency bottlenecks.

```
┌────────────────────────────────────────────────────────────────────────┐
│                        CYBERNEXUS Client Layer                         │
│  (LinkIntelligence, MessageIntelligence, QrShield, OpportunityXRay...) │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ AiRequest
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                          AI ORCHESTRATOR                               │
│  • Privacy Firewall (StrictlyLocal requests NEVER touch the Cloud)     │
│  • Routing Policy Engine (Local-First, Cloud-First, Hybrid-Auto)       │
│  • Multi-Tier Fallback Chain & Execution Telemetry                     │
└──────────────┬────────────────────┬────────────────────┬───────────────┘
               │                    │                    │
               ▼                    ▼                    ▼
     ┌───────────────────┐┌───────────────────┐┌───────────────────┐
     │  Tier 1: LOCAL    ││ Tier 2: ON-DEVICE ││  Tier 3: CLOUD    │
     │  Heuristics Engine││ Gemini Nano/AICore││ Gemini Cloud API  │
     ├───────────────────┤├───────────────────┤├───────────────────┤
     │ • 100% Offline    ││ • Android 14+     ││ • Deep Reasoning  │
     │ • API 26+ Compat  ││ • Zero Net Egress ││ • Complex Graphs  │
     │ • < 20ms Latency  ││ • NPU Accelerated ││ • App Check Gated │
     └───────────────────┘└───────────────────┘└───────────────────┘
```

---

## 2. Architecture Tiers & Provider Boundaries

### 2.1 Tier 1: Local Intelligence Engine (`LocalIntelligenceProviderImpl`)
- **Compatibility**: Android API 26+ (100% of supported devices).
- **Network Requirements**: Zero. Operates fully offline, in airplane mode, or during signal loss.
- **Latency**: 5–20 milliseconds.
- **Capabilities**:
  - `LINK`: Punycode/homograph detection (`xn--`), raw IP addresses, high-risk TLDs (`.zip`, `.mov`, `.kim`, `.top`), and brand subdomain impersonation.
  - `MESSAGE`: Urgency and coercion lures, unsolicited financial demands, credential and 2FA harvesting patterns.
  - `QR`: Direct telephony (`smsto:`, `tel:`), sideloading package intents (`intent:`, `market:`), Wi-Fi configuration harvesting.
  - `OPPORTUNITY`: Guaranteed return Ponzi signatures, advance-fee employment fraud, multi-level recruitment schemes.
  - `THREAT`: Multi-node anomaly correlation.
  - `ASSISTANT`: Offline cyber hygiene guidance.

### 2.2 Tier 2: On-Device AI Provider (`OnDeviceAiProviderImpl`)
- **Compatibility**: Android 14+ (API 34+) devices with Android AICore (`com.google.android.aicore`).
- **Capability Detection**: Managed by `OnDeviceCapabilityDetector`. Gracefully returns `ProviderStatus.Unsupported` and `OnDeviceModelReadiness.NOT_SUPPORTED` on API 26–33 devices without runtime crashes or classloader errors.
- **Client Abstraction**: `OnDeviceAiClient` decouples the Android AICore IPC engine from the business logic, enabling testability via mockable doubles.
- **Model Readiness States**: `AVAILABLE`, `DOWNLOADING`, `DOWNLOADABLE`, `NOT_SUPPORTED`.
- **Supported Task Categories**: `LINK`, `MESSAGE`, `QR`, `OPPORTUNITY`, `ASSISTANT` (safely rejects `THREAT` to route to Cloud or Local tiers).
- **Token Budget**: 2,048 input tokens optimized for on-device NPU cache limits.
- **Privacy Profile**: Local execution only. Zero network transmission. Completely verified for `STRICTLY_LOCAL` payloads.

### 2.3 Tier 3: Cloud AI Provider (`CloudAiProviderImpl`)
- **Compatibility**: Network-connected devices with valid security configuration.
- **Security & Attestation**: Gated by Firebase App Check with Google Play Integrity.
- **Privacy Firewall**: Strictly rejects any payload tagged `PrivacyClassification.STRICTLY_LOCAL` with `AiResponseStatus.PRIVACY_RESTRICTED`.

---

## 3. Request & Response Contracts

### 3.1 `AiRequest`
- `id`: Unique UUID tracking the execution lifetime.
- `taskCategory`: `LINK`, `MESSAGE`, `QR`, `OPPORTUNITY`, `THREAT`, `ASSISTANT`.
- `inputContent`: Raw payload to be evaluated.
- `processingPreference`: `LOCAL_FIRST`, `CLOUD_FIRST`, `ON_DEVICE_FIRST`, `HYBRID_AUTO`.
- `privacyClassification`: `PUBLIC`, `SENSITIVE`, `STRICTLY_LOCAL`.
- `context`: Additional key-value metadata (e.g. anomaly counts, sender personas).
- `timeoutMs`: Execution deadline.

### 3.2 `AiResponse`
- `requestId`: Matching request UUID.
- `provider`: `LOCAL`, `ON_DEVICE`, or `CLOUD`.
- `status`: `SUCCESS`, `UNAVAILABLE`, `PRIVACY_RESTRICTED`, `FAILED`, `CANCELLED`.
- `resultContent`: Human-readable analysis verdict and risk scoring.
- `confidenceScore`: Float value (0.0 to 1.0).
- `executionLatencyMs`: End-to-end execution duration in milliseconds.
- `fallbackOccurred`: Boolean flag indicating if fallback tiers were invoked.
- `fallbackChain`: List of candidate providers attempted before resolution.
- `error`: Structured `AiError` if processing encountered failures.

---

## 4. Orchestrator Responsibilities & Routing Policies

The `AiOrchestrator` implements policy-driven routing:

1. **Local-First (`LOCAL_FIRST`)**:
   - Executes deterministic local heuristics first.
   - Falls back to On-Device AI, then Cloud AI (if network and privacy allow).
2. **Cloud-First (`CLOUD_FIRST`)**:
   - When online, dispatches directly to Cloud Gemini for deep semantic reasoning.
   - Falls back to On-Device Gemini Nano, then Local Heuristics if offline or rate-limited.
3. **On-Device-First (`ON_DEVICE_FIRST`)**:
   - Prioritizes on-device Gemini Nano when supported.
   - Falls back to Cloud (if privacy allows), then Local Heuristics.
4. **Hybrid-Auto (`HYBRID_AUTO`)**:
   - Fast triage tasks (`LINK`, `QR`, `MESSAGE`) start with Local Heuristics for instantaneous response.
   - Complex reasoning tasks (`OPPORTUNITY`, `ASSISTANT`, `THREAT`) prioritize Cloud Gemini with graceful fallback to local tiers.

---

## 5. Security & Privacy Guarantees

1. **Inviolable Privacy Invariant**:
   - Any request tagged `PrivacyClassification.STRICTLY_LOCAL` is permanently excluded from the Cloud candidate chain.
   - Under no circumstances (failure, timeout, model crash) will `STRICTLY_LOCAL` data ever be dispatched to external servers.
2. **Client-Side Data Sanitization (`SensitiveDataSanitizer`)**:
   - URL query tokens (`token`, `auth`, `api_key`, `jwt`, `session`) are redacted prior to any external routing.
   - RFC 1918 private IPv4 (`10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`) and loopback (`127.0.0.1`, `localhost`) targets are automatically classified as `STRICTLY_LOCAL`.
   - Credit card numbers validated via the Luhn algorithm automatically trigger `STRICTLY_LOCAL` classification.
3. **Zero Credential Logging (`NexusLogger`)**:
   - Logcat outputs automatically redact OTPs, passkeys, Bearer headers, and API keys.

---

## 6. Future Integration Points

- **Phase 4 Task 2**: Google Generative AI SDK client integration.
- **Phase 4 Task 3**: Android AICore / Gemini Nano model binding.
- **Phase 5 & 6**: Screen integration for Link Intelligence, Message Intelligence, and QR Shield.
