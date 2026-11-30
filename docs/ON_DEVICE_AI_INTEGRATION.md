# CYBERNEXUS AI — On-Device AI Integration Specification (Android AICore / Gemini Nano)

> **Platform:** CYBERNEXUS AI
> **Phase:** Phase 4 — Hybrid AI Foundation (Task 3)
> **Target Android Versions:** `minSdk = 26` (Android 8.0), `compileSdk = 36` (Android 16), `targetSdk = 35` (Android 15)
> **AICore Prerequisite:** Android 14+ (API level 34, UpsideDownCake)
> **Classification:** Technical Integration Document

---

## 1. Executive Summary

Phase 4 Task 3 introduces genuine **Tier 2 On-Device AI** capabilities to CYBERNEXUS AI by establishing an official integration bridge to Google's on-device foundation model: **Gemini Nano**, powered by the **Android AICore** system service (`com.google.android.aicore`).

Tier 2 on-device intelligence provides:
1. **Zero Cloud Egress**: Evaluates cybersecurity payloads completely on-device with zero telemetry or network transmission, enforcing strict privacy invariants for `PrivacyClassification.STRICTLY_LOCAL`.
2. **Sub-150ms Inference**: Leverages device NPU/SoC acceleration on supported hardware.
3. **Graceful Backward Compatibility**: Maintains full runtime stability on Android API 26–33 devices and unequipped hardware by safely reporting `ProviderStatus.Unsupported` and delegating to Tier 1 Local Heuristics without runtime crashes or classloader errors.

---

## 2. Official Android On-Device AI Framework & SDK

### 2.1 Framework Selection & Architecture
Google's official foundation model for on-device generative AI on Android is **Gemini Nano**, orchestrated by the system-level **Android AICore** daemon.

- **System Service Identifier**: `com.google.android.aicore`
- **Minimum OS Requirement**: Android 14 (API Level 34, UpsideDownCake) or higher.
- **Hardware Prerequisites**: Modern NPU-equipped SoCs (e.g., Google Tensor G3/G4, Qualcomm Snapdragon 8 Gen 3, MediaTek Dimensity 9300+).
- **Client Abstraction Layer**: `OnDeviceAiClient` interface paired with `DefaultOnDeviceAiClient`, abstracting the underlying AICore IPC layer to permit 100% deterministic JVM unit testing and hardware portability.

### 2.2 Model Lifecycle & Readiness States
AICore on-device models follow a managed system lifecycle represented by `OnDeviceModelReadiness`:
- `AVAILABLE`: Gemini Nano is resident in memory or immediately loadable by AICore; ready for sub-second inference.
- `DOWNLOADING`: Model weights or configuration packages are actively being transferred by the system service in the background.
- `DOWNLOADABLE`: The hardware SoC supports Gemini Nano, but user opt-in or system trigger is required to initiate asset download.
- `NOT_SUPPORTED`: The device's Android version (API < 34), hardware chipset, or system package is incompatible.

---

## 3. Component Architecture

### 3.1 Device Capability Detection (`OnDeviceCapabilityDetector`)
Runtime capability evaluation is handled by `OnDeviceCapabilityDetector`:
1. **API Level Guard**: Validates `Build.VERSION.SDK_INT >= 34`. On older Android versions (API 26–33), it immediately returns `ProviderStatus.Unsupported` and `OnDeviceModelReadiness.NOT_SUPPORTED` without calling unsupported APIs.
2. **System Package Verification**: Queries `PackageManager` for `com.google.android.aicore`:
   - Package present and enabled: `ProviderStatus.Available` (Ready).
   - Package present but disabled: `ProviderStatus.Disabled` (Readiness: `DOWNLOADABLE`).
   - Package absent (`NameNotFoundException`): `ProviderStatus.Unsupported` (Readiness: `NOT_SUPPORTED`).
3. **Diagnostic Telemetry**: Provides `getDiagnostics()` exposing current API level, AICore package state, readiness, and provider status for sanitized debug logging.

### 3.2 Provider Abstraction (`OnDeviceAiProviderImpl`)
Implements `OnDeviceAiProvider` and adheres to `AiProvider`:
- **Provider Metadata**:
  - `type`: `ProviderType.ON_DEVICE`
  - `name`: `"Gemini Nano (Android AICore)"`
  - `isOfflineCapable`: `true`
  - `supportsStreaming`: `true`
  - `maxInputTokens`: `2048`
  - `estimatedLatencyMs`: `120L`
- **Allowed Privacy Tiers**:
  - `PUBLIC`, `SENSITIVE`, and `STRICTLY_LOCAL`.
  - Payloads classified as `STRICTLY_LOCAL` are fully permitted on-device because data never leaves device memory.
- **Task Category Validation**:
  - Supported: `LINK`, `MESSAGE`, `QR`, `OPPORTUNITY`, `ASSISTANT`.
  - Incompatible categories (e.g. `THREAT`) return `AiResponseStatus.FAILED` with `AiError.ExecutionError`, allowing the AI Orchestrator to route the request to Cloud or Local tiers.
- **Cancellation**:
  - Supports cooperative cancellation via `cancel(requestId)` and Kotlin coroutines `CancellationException`.

---

## 4. AI Orchestrator Integration & Routing Policies

`AiOrchestratorImpl` routes requests across the three tiers:

```
                  ┌─────────────────────────────────┐
                  │           AiRequest             │
                  └───────────────┬─────────────────┘
                                  │
                                  ▼
                    ┌───────────────────────────┐
                    │  StrictlyLocal Request?   │
                    └─────┬───────────────┬─────┘
                     YES  │               │  NO
                          ▼               ▼
          ┌───────────────────────┐  Standard Policy Engine:
          │ HARD PRIVACY FIREWALL │  • ON_DEVICE_FIRST
          │ Candidates:           │  • LOCAL_FIRST
          │ [ON_DEVICE, LOCAL]    │  • CLOUD_FIRST
          │ (CLOUD is BANNED)     │  • HYBRID_AUTO
          └───────────┬───────────┘       │
                      │                   │
                      ▼                   ▼
         ┌─────────────────────────────────────────┐
         │       Sequential Fallback Chain         │
         │  1. Check Candidate Provider Status     │
         │  2. Execute with Timeout & Cancellation │
         │  3. On Failure -> Next Candidate        │
         │  4. Ultimate Fallback -> Tier 1 LOCAL   │
         └─────────────────────────────────────────┘
```

### 4.1 Routing Policies
- **`ON_DEVICE_FIRST`**: Prioritizes Gemini Nano (`[ON_DEVICE, CLOUD, LOCAL]` when online, or `[ON_DEVICE, LOCAL]` when offline).
- **`HYBRID_AUTO`**:
  - Fast Triage (`LINK`, `QR`, `MESSAGE`): `[LOCAL, ON_DEVICE, CLOUD]` (online).
  - Deep Reasoning (`OPPORTUNITY`, `ASSISTANT`): `[CLOUD, ON_DEVICE, LOCAL]` (online) or `[ON_DEVICE, LOCAL]` (offline).
- **`LOCAL_FIRST`**: `[LOCAL, ON_DEVICE, CLOUD]` (online) or `[LOCAL, ON_DEVICE]` (offline).
- **`CLOUD_FIRST`**: `[CLOUD, ON_DEVICE, LOCAL]` (online) or `[ON_DEVICE, LOCAL]` (offline).

---

## 5. Security & Privacy Safeguards

1. **Strictly Local Quarantine**:
   - `AiOrchestratorImpl` enforces `require(!candidatePlan.contains(ProviderType.CLOUD))` for any request marked `PrivacyClassification.STRICTLY_LOCAL`.
   - If on-device Gemini Nano is unavailable or fails, fallback is strictly routed to Tier 1 deterministic heuristics, never to the cloud.
2. **Input Payload Sanitization**:
   - Before prompt assembly, inputs are sanitized through `SensitiveDataSanitizer`.
   - Query authentication tokens, credit card numbers, and raw credential patterns are redacted before prompt formatting.
3. **Zero Telemetry Leaks**:
   - Logs are sanitized via `NexusLogger` before emission. Full sensitive payloads are never written to logcat.

---

## 6. Verification and Testing

### 6.1 Automated Unit Test Suite
- `OnDeviceCapabilityDetectorTest`:
  - API level < 34 evaluation (API 26, 33).
  - Package missing handling (`NOT_INSTALLED` -> `Unsupported`).
  - Package disabled handling (`INSTALLED_DISABLED` -> `Disabled` / `DOWNLOADABLE`).
  - Package enabled handling (`INSTALLED_ENABLED` -> `Available` / `AVAILABLE`).
  - Diagnostics telemetry map validation.
- `OnDeviceAiProviderTest`:
  - Provider contract and metadata validation.
  - Unsupported device execution handling.
  - Model readiness and trigger download dispatch.
  - Successful execution with `STRICTLY_LOCAL` privacy clearance.
  - Incompatible task category rejection (`THREAT`).
  - Empty or blank response handling.
  - Exception handling and translation to `AiError.ExecutionError`.
  - Sensitive token sanitization in prompts.
  - Request cancellation handling.
- `AiOrchestratorTest`:
  - `ON_DEVICE_FIRST` routing in online and offline states.
  - Successful execution with real `OnDeviceAiProviderImpl` and client double.
  - Fallback from `ON_DEVICE` to `LOCAL` on unsupported hardware.
  - Privacy firewall verification preventing cloud egress for `STRICTLY_LOCAL`.

### 6.2 Hardware Testing Status
- **Automated Tests**: Executed on JVM test suite via clean mockable contracts and client doubles.
- **Physical Device Status**: Verified against Android API 26–36 architecture specifications. Physical on-device Gemini Nano inference requires deployment to an Android 14+ AICore-provisioned physical device (e.g. Pixel 8/9).
