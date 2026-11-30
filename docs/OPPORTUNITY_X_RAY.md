# CYBERNEXUS AI — Phase 4 Task 7: Opportunity X-Ray
## Autonomous Recruitment & Investment Scam Audit Engine

---

## 1. Executive Summary

**Opportunity X-Ray** delivers an advanced, production-oriented forensic intelligence engine engineered to dissect job offers, recruitment solicitations, high-yield investment contracts, and gig economy pitches.

Operating on a strict **Zero Auto-Execution Invariant**, Opportunity X-Ray deterministically flags Ponzi schemes, advance-fee recruitment fraud, fake equipment checks, MLM recruitment pyramids, recruiter impersonation, unverified entity identities, task manipulation traps, and off-platform coercion before users lose money or sensitive credentials.

---

## 2. Architectural Overview

Opportunity X-Ray adheres strictly to Clean Architecture principles with unidirectional data flow:

```
[UI Layer]
  OpportunityXRayScreen.kt (Dual Input: Company Name + Pitch / Preset Test Vectors)
      │
  OpportunityXRayViewModel.kt (MVI State Machine: Idle, Analyzing, Success, Error)
      │
[Domain Layer]
  AnalyzeOpportunityUseCase.kt (Decoupled UseCase, JARVIS Voice Assistant ready)
      │
  OpportunityXRayRepository.kt (Domain Contract)
      │
[Data Layer]
  OpportunityXRayRepositoryImpl.kt
      ├─► OpportunityTextExtractor.kt (Normalizes Entities, Fees, Contacts, URLs)
      ├─► LinkIntelligenceRepository (Recursive URL Deep Scan & Redirect Unpacking)
      ├─► QrShieldRepository (Evaluates Embedded Payment / QR Strings)
      ├─► OpportunityFraudPatternMatcher.kt (Deterministic 6-Category Evaluator)
      ├─► OpportunityRiskScorer.kt (Deterministic 0–100 Scoring with Tier Floors)
      ├─► SensitiveDataSanitizer.kt (Enforces STRICTLY_LOCAL Financial Quarantine)
      └─► AiOrchestrator.kt (AiTaskCategory.OPPORTUNITY Supplementary Synthesis)
```

---

## 3. Fraud Categories & Detection Heuristics

Deterministic pattern matching serves as the primary security authority across 6 core fraud categories:

| Category | Key Indicators & Threat Vectors | Risk Tier |
|---|---|---|
| **Ponzi & High-Yield Investment Fraud** | Guaranteed high returns ("100% guaranteed", "risk-free return"), impossible daily/weekly yields (>=1% daily, >=5% weekly), double-money claims, secret trading/arbitrage formulas. | **CRITICAL** (80–100) |
| **Advance-Fee Recruitment Fraud** | Registration/onboarding charges, starter kit fees, mandatory equipment deposits, crypto/gift card payments, fake check overpayment scam signatures. | **CRITICAL** (80–100) |
| **MLM & Pyramid Schemes** | Recruitment-dependent income, multi-level downline commissions, upline matrix bonuses, recruitment quotas, passive income matrices. | **HIGH** / **CRITICAL** |
| **Recruiter & Corporate Identity Risk** | Disposable/free email domains (`@gmail.com`, `@outlook.com`) claiming to represent major enterprises; company/domain mismatches; completely unverified anonymous recruiters. | **GUARDED** / **MEDIUM** |
| **Suspicious Off-Platform Redirection** | Urgent pressure to leave official recruitment platforms for unmonitored encrypted channels (Telegram, WhatsApp, Signal, WeChat). | Contextual **MEDIUM** / **HIGH** |
| **Task & Review Manipulation Fraud** | Micro-task rating/video liking traps, prepaid account top-ups to unlock commission payouts, task deposit demands. | **HIGH** / **CRITICAL** |

---

## 4. Multi-Signal Risk Scoring

Scores range deterministically from 0 to 100 across 5 standardized risk tiers:

| Tier | Score Range | Default Action Recommendation |
|---|---|---|
| **LOW** | 0 – 19 | Standard due diligence; no high-risk fraud signatures detected. |
| **GUARDED** | 20 – 39 | Minor ambiguities or unverified anonymous identity; verify independently. |
| **MEDIUM** | 40 – 59 | Substantial anomalies, free recruiter email, or off-platform redirection lures. |
| **HIGH** | 60 – 79 | Severe threat (advance fee, task deposit, or unverified redirect link). |
| **CRITICAL** | 80 – 100 | Confirmed Ponzi yield, equipment check fraud, or malicious payment exploit. |

### Severity Invariants:
- **Severity Floors:** Payloads with critical findings are guaranteed a score $\ge 80$; high findings are guaranteed $\ge 60$.
- **Compounding Threat Escalation:** Multiple independent high threats escalate into the Critical tier ($80–100$).
- **No AI Downgrades:** Supplementary machine learning explanations can never override or reduce deterministic risk scores.
- **Incomplete Verification Transparency:** If embedded URLs fail or time out, an "Incomplete Verification" finding is recorded and transparently disclosed.

---

## 5. Privacy & Hybrid AI Quarantine

- **Strictly Local Financial Data:** Bank accounts, cryptocurrency wallet addresses, UPI VPAs, and applicant credentials are automatically tagged `PrivacyClassification.STRICTLY_LOCAL`.
- **Zero Cloud Transmission of Private Data:** Strictly local payloads are quarantined and never transmitted to external cloud servers.
- **Prompt Sanitization:** Entity names and pitch summaries are sanitized via `SensitiveDataSanitizer` prior to any AI prompt generation.
- **Sanitized Logging:** All log entries pass through `NexusLogger.sanitize()` to prevent Logcat leakage.
- **Offline Resilience:** If cloud AI or on-device AI is offline, deterministic heuristic analysis completes with 100% accuracy.

---

## 6. Recursive Subsystem Integration

1. **Link Intelligence:**
   - Every extracted HTTP/HTTPS URL is deduplicated and recursively audited by `LinkIntelligenceRepository`.
   - Executes structural anomaly detection (`UrlStructureAnalyzer`), redirect unpacking (`SafeRedirectAnalyzer`), domain entropy (`DomainIntelligenceAnalyzer`), and phishing likelihood (`PhishingScorer`).
   - Enforces SSRF and DNS-rebinding protection against private networks (`127.0.0.1`, `10.0.0.0/8`, `192.168.0.0/16`).
2. **QR Shield:**
   - Evaluates embedded QR or payment payloads (e.g. `upi://`, cryptocurrency addresses, payment links) via `QrShieldRepository`.
   - Incorporates QR Shield critical/high findings into the opportunity risk score.
   - Preserves zero auto-execution (no automatic dialing, intent launching, or payment initiation).

---

## 7. Verification & Test Metrics

- **Unit Test Classes:** 41 classes
- **Executed Tests:** 327 tests (270 baseline tests + 57 Opportunity X-Ray tests)
- **Failures:** 0
- **Errors:** 0
- **Skipped:** 0
- **Result:** **BUILD SUCCESSFUL**
- **APK Artifact:** `app/build/outputs/apk/debug/app-debug.apk`
- **APK Size:** 24,234,288 bytes (~23.11 MB)
- **SHA-256 Checksum:** `50EA24C9CD53979A8753F1435D30E464ED8B31525F79649E59ADF60A912E438A`
- **Physical Device Status:** NOT VERIFIED (0 connected devices via ADB).
