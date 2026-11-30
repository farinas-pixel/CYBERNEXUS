# CYBERNEXUS AI — MESSAGE INTELLIGENCE
## Smishing, Fraud & Social Engineering Defense Engine

**Architecture Tier:** Hybrid AI Foundation (Phase 4 Task 5)
**Package:** `com.cybernexus.ai.domain.message`, `com.cybernexus.ai.data.message`, `com.cybernexus.ai.ui`
**Security Standard:** Strict Client-Side Privacy, Zero SMS Permissions, Deterministic Safety Invariance

---

## 1. Executive Summary

CYBERNEXUS Message Intelligence is a multi-signal threat detection engine designed to detect, analyze, and neutralize fraudulent, deceptive, manipulative, and malicious communications. Operating across SMS, instant messages, and email excerpts, it combines deterministic pattern recognition with recursive Link Intelligence and supplementary Hybrid AI synthesis (Gemini Nano on-device and Gemini Cloud).

The engine enforces a strict zero-trust model:
- **Zero SMS Permissions:** CYBERNEXUS does **not** request `READ_SMS`, `RECEIVE_SMS`, or `SEND_SMS`. All inspections operate strictly on user-provided inputs via secure manual entry or explicit Android Share Intents (`ACTION_SEND`).
- **Hard Privacy Boundary:** Any message containing sensitive credentials, OTPs, or financial identifiers is automatically quarantined under `PrivacyClassification.STRICTLY_LOCAL`, prohibiting transmission to external cloud services.
- **Deterministic Priority:** Machine learning and AI inferences can **never** override, suppress, or downgrade deterministic critical security findings.

---

## 2. Architecture & Clean Architecture Separation

The Message Intelligence engine adheres to CYBERNEXUS Clean Architecture principles:

```
┌────────────────────────────────────────────────────────────────────────┐
│                          PRESENTATION LAYER                            │
│  - MessageIntelligenceScreen (Jetpack Compose Cyberpunk UI)            │
│  - MessageIntelligenceViewModel (State management, intent handling)    │
│  - Android Share Intent Bridge (ACTION_SEND, text/plain)               │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
┌───────────────────────────────────▼────────────────────────────────────┐
│                             DOMAIN LAYER                               │
│  - AnalyzeMessageUseCase (Decoupled, JARVIS Voice Assistant ready)     │
│  - MessageIntelligenceRepository (Interface)                           │
│  - Domain Models (MessageAnalysisResult, MessageRiskAssessment, etc.)  │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │
┌───────────────────────────────────▼────────────────────────────────────┐
│                              DATA LAYER                                │
│  - MessageIntelligenceRepositoryImpl (Coordination & Orchestration)    │
│  - MessageTextExtractor (URL, shortlink & obfuscation parsing)         │
│  - LanguageDetector (English, Tamil script, Tanglish, Spanish, French) │
│  - MessageThreatPatternMatcher (13 threat categories heuristics)       │
│  - MessageRiskScorer (0–100 multi-signal scoring & false-pos defenses) │
│  - LinkIntelligenceRepository (Recursive embedded link analysis)       │
│  - AiOrchestrator (Supplementary context, Gemini Nano / Cloud)         │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 3. Threat Taxonomy (13 Monitored Categories)

The engine actively evaluates 13 distinct threat vectors:

1. **SMS Scams (Smishing):** Deceptive pretexts inducing users into unverified actions.
2. **Fake OTP Requests:** Exploitative prompts soliciting or intercepting one-time passwords (differentiated from legitimate OTP delivery).
3. **Bank & Financial Impersonation:** Spoofed domestic and global banking alerts (e.g. SBI, HDFC, ICICI, Chase, Santander, BNP Paribas).
4. **Payment & Transfer Scams:** Advance fee demands, crypto wallet transfers, or untraceable gift card requests.
5. **UPI Fraud & QR Payment Scams:** Deceptive claims that entering a UPI PIN or scanning a QR code receives funds (when UPI PIN exclusively debits funds).
6. **Embedded Phishing & Malicious Links:** Obfuscated, shortened (`bit.ly`, `tinyurl`), or suspicious hyperlinks analyzed recursively via Link Intelligence.
7. **Fake Account Suspension & KYC Lures:** Fabricated panics threatening account termination within 24 hours unless PAN/Aadhaar/KYC is updated.
8. **Prize, Lottery & Reward Fraud:** False notifications claiming lottery wins, sweepstakes, or luxury gadget giveaways demanding fees.
9. **Employment & Work-from-Home Scams:** Fraudulent part-time online task schemes (e.g. paying for YouTube likes or hotel reviews).
10. **Package Delivery & Customs Lures:** Deceptive claims of missed parcel deliveries, incomplete addresses, or unpaid customs fees.
11. **Urgent Demands & Extortion:** Artificial deadlines, fabricated police arrest warrants, or imminent court litigation threats.
12. **Social Engineering & Psychological Manipulation:** Levers exploiting fear, urgency, authority, greed, or emotional blackmail.
13. **Suspicious Sender Information:** Mismatched country codes (e.g., international numbers claiming to be domestic banks) and anomalous alphanumeric headers.

---

## 4. Multilingual & Regional Support

The engine natively analyzes messages across 4 major linguistic families, including mixed-language and transliterated dialects:

| Language | Scope & Detection Method | Examples & Indicators |
|---|---|---|
| **English** | Standard vocabulary & grammatical patterns | "Account suspended", "Urgent action required", "Verify OTP" |
| **Tamil (Native)** | Unicode script block `\u0B80-\u0BFF` | "உங்கள் வங்கி கணக்கு முடக்கப்பட்டுள்ளது", "பணம் பெற PIN உள்ளிடவும்" |
| **Tamil (Tanglish)** | Transliterated phonetic keywords | "Ungal kanaku mudakkappadum", "Panam credit aagum pin enter pannunga" |
| **Spanish** | Diacritics (`¿`, `¡`, `ñ`, `á/é/í/ó/ú`) & lexicon | "Cuenta suspendida", "Actualice su KYC", "Haga clic aquí" |
| **French** | Diacritics (`œ`, `ç`, `à/è/ê/ë`, etc.) & lexicon | "Compte bloqué", "Vérification requise", "Colis retenu à la douane" |
| **Mixed / Multilingual** | Code-switching & compound scripts | English greetings with Tamil warnings or French links |

---

## 5. URL Extraction & Recursive Link Intelligence Integration

When a message contains links, the `MessageTextExtractor` unpacks standard, scheme-less, and evasion-obfuscated URLs (`hxxp://`, `[.]`, `(.)`, shorteners like `bit.ly`, `tinyurl`, `t.co`, and direct IP hosts).

Extracted links are passed directly to the `LinkIntelligenceRepository`, invoking:
- `UrlNormalizer`: Normalizes schemes, decomposes subdomains, and detects Punycode/homograph domains.
- `UrlStructureAnalyzer`: Evaluates credential targets, high-risk TLDs, and path entropy.
- `PhishingScorer`: Computes deterministic link risk scores.

The resulting link risk score feeds directly into the message's risk score synthesis, elevating the overall message severity if high-risk or critical URLs are embedded.

---

## 6. Multi-Signal Deterministic Risk Scoring

Risk scores span **0 to 100**, categorized into 5 standardized tiers:

- **Low Risk (0–19):** Benign transactional messages or standard personal communications.
- **Guarded (20–39):** Minor formatting anomalies without active threat signatures.
- **Medium Risk (40–59):** Coercive urgency or unverified links warranting caution.
- **High Risk (60–79):** Confirmed smishing signatures, fake suspension lures, or unverified sender spoofing. Guaranteed score floor: $\ge 60$.
- **Critical Risk (80–100):** Active OTP theft attempts, UPI PIN reverse extraction fraud, or verified phishing links. Guaranteed score floor: $\ge 80$.

### False-Positive Resistance Guardrails
Legitimate everyday communications are defended against misclassification through positive indicator rules:
1. **Legitimate OTP alerts:** Messages containing `"Do not share your OTP with anyone"` or `"Never disclose your OTP to bank staff"` are recognized as protective advisories, suppressing false-positive OTP harvesting alerts.
2. **Legitimate Bank Transaction Alerts:** Formats conforming to standard financial ledgers (`"A/C *1234 debited by INR ... Avail Bal: INR ..."`) are detected as authentic accounting notifications.
3. **Legitimate Courier Notifications:** Standard dispatch notices (`"Out for delivery with agent John. Track order on app"`) are distinguished from fraudulent customs fee requests.

---

## 7. Input Channels & Android System Integration

1. **Manual User Input:**
   - Dedicated multiline text field supporting pasting from clipboard.
   - Optional Sender ID / Phone Number input.
   - Rapid Preset buttons for immediate testing ("Bank KYC Smish", "UPI PIN Scam", "Tanglish Parcel Scam", "Legitimate Bank Alert", "Legitimate OTP Notice").
   - Clear and Analyze controls.
2. **Android Share Intent Integration:**
   - Declared in `AndroidManifest.xml` via `<intent-filter>` for `android.intent.action.SEND` with MIME type `text/plain`.
   - Handled in `MainActivity` (`onCreate` and `onNewIntent`).
   - Automatically navigates to `NavDestination.MessageIntelligence` and pre-populates the shared text for instant one-tap inspection.

---

## 8. Hybrid AI Orchestrator & Privacy Boundary

- **Pre-dispatch Sanitization:** `SensitiveDataSanitizer` redacts phone numbers, emails, credit card candidates, and credential tokens before prompt generation.
- **Privacy Firewall:** If an OTP or credential string is present, the request is tagged `PrivacyClassification.STRICTLY_LOCAL`. The `AiOrchestrator` unconditionally blocks cloud transmission and routes solely to local/on-device providers.
- **Non-Downgrade Invariance:** The deterministic score and findings remain strictly authoritative. AI provides supplementary explanation but can **never** downgrade a critical risk finding.
- **Graceful Degradation:** If network connectivity drops or AI inference times out, the deterministic analysis delivers immediate, zero-latency results without degradation.

---

## 9. Verification & Quality Assurance

- **Unit Test Suite:** 22+ comprehensive test cases across `MessageTextExtractorTest`, `LanguageDetectorTest`, `MessageThreatPatternMatcherTest`, `MessageRiskScorerTest`, `MessageIntelligenceRepositoryTest`, and `MessageIntelligenceViewModelTest`.
- **Integrity Status:** 0 regressions across all existing Phase 1, 2, 3, and 4 test suites.
