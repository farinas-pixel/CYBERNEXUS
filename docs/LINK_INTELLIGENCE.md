# CYBERNEXUS AI — Link Intelligence Specification & Implementation
## Real URL Analysis, Phishing Detection & Domain Intelligence

> **Platform:** CYBERNEXUS AI
> **Phase:** Phase 4 — Hybrid AI Foundation (Task 4)
> **Target Android Versions:** `minSdk = 26` (Android 8.0), `compileSdk = 36` (Android 16), `targetSdk = 35` (Android 15)
> **Classification:** Technical Feature & Security Specification

---

## 1. Overview & Architectural Hierarchy

The **CYBERNEXUS Link Intelligence Engine** delivers real-time, deterministic, and privacy-preserving hyperlink inspection. It protects users from sophisticated phishing campaigns, homograph domain spoofing, evasive open-redirect chains, and credential harvesting schemes.

The feature is constructed under **Clean Architecture** principles across presentation, domain, and data layers, deeply harmonized with the **Hybrid AI Orchestrator**:

```
┌──────────────────────────────────────────────────────────────────────────────┐
│                            PRESENTATION LAYER                                │
│   LinkIntelligenceScreen (Compose UI)  ◄───►  LinkIntelligenceViewModel      │
└──────────────────────────────────────┬───────────────────────────────────────┘
                                       │
                                       ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│                              DOMAIN LAYER                                    │
│   AnalyzeLinkUseCase  ──►  LinkIntelligenceRepository (Contract)             │
│   Domain Models: NormalizedUrl, UrlFinding, RedirectHop, LinkRiskAssessment  │
└──────────────────────────────────────┬───────────────────────────────────────┘
                                       │
                                       ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│                               DATA LAYER                                     │
│   LinkIntelligenceRepositoryImpl                                             │
│   ├── UrlNormalizer (IDN, Punycode, Scheme, RFC 1918 Private IP Filter)      │
│   ├── UrlStructureAnalyzer (Brand Impersonation, Executables, Auth Lures)    │
│   ├── SafeRedirectAnalyzer (Isolated 5-Hop Tracing, Loop & SSRF Guard)       │
│   ├── DomainIntelligenceAnalyzer (DNS Resolution, Safe TLS Scrutiny)         │
│   ├── PhishingScorer (Multi-Signal Deterministic 0-100 Weighted Scorer)      │
│   └── Hybrid AI Orchestrator Bridge (AiTaskCategory.LINK, Token Redaction)   │
└──────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. URL Normalization & Input Validation (`UrlNormalizer`)

Link analysis begins by normalizing the untrusted input string:
1. **Scheme Handling**:
   - Accepts `http://` and `https://`.
   - Safely defaults to `https://` if no scheme is specified (e.g. `login-paypal.com/verify` $\rightarrow$ `https://login-paypal.com/verify`).
   - Strictly rejects non-web and dangerous schemes (`file://`, `javascript:`, `data:`, `intent:`, `blob:`, `content:`).
2. **User-Info Deception Defense**:
   - Detects the authority credential trick (e.g. `https://paypal.com@evil-attacker.com/signin`).
   - Extracts `paypal.com` as misleading user-info text and resolves the true host to `evil-attacker.com`.
3. **Internationalized Domain Names (IDN) & Punycode**:
   - Converts hostnames using `java.net.IDN.toUnicode` and flags punycode domains (`xn--`).
4. **IP Address & SSRF Private Destination Detection**:
   - Classifies IPv4 and IPv6 hosts.
   - Detects loopback (`127.0.0.0/8`, `::1`), RFC 1918 private ranges (`10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`), link-local (`169.254.0.0/16`), and `.local`/`.internal`/`.lan` destinations.
5. **Non-Standard Network Ports**:
   - Standard web ports: 80, 443, 8080.
   - Flags unusual ports (e.g., 21, 22, 23, 25, 3389, 8443).

---

## 3. Deterministic Heuristic Rules (`UrlStructureAnalyzer`)

The structure analyzer applies 11 categories of deterministic security rules:
- **`BRAND_IMPERSONATION` (CRITICAL)**: Checks whether protected brand names (e.g., `paypal`, `apple`, `google`, `microsoft`, `netflix`, `amazon`, `chase`, `wellsfargo`, `bankofamerica`, `binance`, `coinbase`, `facebook`, `instagram`, `whatsapp`) appear in subdomains or root labels of unapproved domains (e.g., `paypal-security-update.com`).
- **`USERINFO_SPOOFING` (CRITICAL)**: Flags URLs concealing the true destination behind an `@` user-info token.
- **`DIRECT_EXECUTABLE_DOWNLOAD` (CRITICAL)**: Flags direct executable binary targets (`.exe`, `.apk`, `.scr`, `.bat`, `.ps1`, `.dmg`, `.sh`).
- **`HOMOGRAPH_PUNYCODE` (HIGH)**: Flags punycode lookalike domains (`xn--`).
- **`IP_RAW_HOSTNAME` (HIGH)**: Flags direct numeric IP URLs without authentic domain registration.
- **`IP_PRIVATE_DESTINATION` (CRITICAL)**: Flags intranet or internal loopback IP targets.
- **`SUSPICIOUS_AUTH_PATH` (HIGH)**: Flags sensitive authentication lure keywords (`login`, `verify`, `banking`, `password-reset`, `webscr`) hosted on unverified or deeply nested domains.
- **`SUSPICIOUS_ENCODING` (HIGH)**: Flags double URL encoding (`%25`), null bytes (`%00`), and path traversals (`%2e%2e`).
- **`EXCESSIVE_SUBDOMAINS` (MEDIUM)**: Flags domain structures with 3 or more subdomain levels.
- **`OPEN_REDIRECT_PARAMETER` (MEDIUM)**: Flags redirection query keys (`redirect_uri`, `return_to`, `dest`).
- **`UNUSUAL_PORT` (MEDIUM)**: Flags non-standard network ports.
- **`SCHEME_UNENCRYPTED_HTTP` (LOW)**: Flags plaintext HTTP transport.
- **`URL_SHORTENER` (LOW)**: Identifies link shorteners (`bit.ly`, `tinyurl.com`, `t.co`, etc.) without unfairly flagging them as malicious in isolation.

---

## 4. Safe Redirect Trajectory Analysis (`SafeRedirectAnalyzer`)

Redirect following is governed by strict security boundaries to prevent SSRF and resource exhaustion:
1. **Hop Cap**: Maximum 5 hops.
2. **Network Timeouts**: 3,500ms connect and read timeout.
3. **Payload Protection**: Connects using HTTP `HEAD` with `instanceFollowRedirects = false`. Never downloads executable response bodies.
4. **Private Network Firewall**: Evaluates every intermediate and landing URL against `UrlNormalizer.isPrivateOrLoopbackAddress()`. If any hop targets an internal network IP, the chain is immediately halted and flagged as an unverified/SSRF hazard.
5. **Loop & Downgrade Detection**: Identifies circular redirect loops and flags HTTPS $\rightarrow$ HTTP downgrades.

---

## 5. Domain Intelligence & TLS Scrutiny (`DomainIntelligenceAnalyzer`)

1. **Registrable Domain Extraction**: Accurately computes second-level registrable domains, accounting for multi-part public suffixes (e.g., `.co.uk`, `.com.au`, `.co.jp`, `.co.in`).
2. **Safe DNS Resolution**: Queries A and AAAA records via standard safe DNS lookups without shell dependencies.
3. **TLS Certificate Scrutiny**: Inspects TLS endpoints (port 443), evaluating certificate expiration dates, CA issuer distinguished names, and verifying hostname matching against server certificates.

---

## 6. Multi-Signal Deterministic Risk Scoring (`PhishingScorer`)

Aggregates findings into an explainable 0–100 risk score and 5 standard risk levels:
- **`0–19: LOW`**: No known threats or deceptive structures detected.
- **`20–39: GUARDED`**: Minor anomalies (e.g. unencrypted HTTP or clean URL shortener).
- **`40–59: MEDIUM`**: Multiple structural anomalies, deep subdomains, or unverified redirects.
- **`60–79: HIGH`**: High-risk threat patterns (IP hostname, HTTPS downgrade, credential lure paths).
- **`80–100: CRITICAL`**: Confirmed malicious threat vectors (brand masquerading, executable download, userinfo spoofing, SSRF).

### Invariants:
- A single weak signal (e.g., HTTP or shortener alone) never causes a High or Critical classification.
- Any critical severity finding (e.g., brand impersonation) guarantees a risk score of at least 80.
- Scores are capped at 100 and accompanied by concrete user guidance.

---

## 7. Hybrid AI Orchestrator Integration

Link Intelligence feeds into Tier 1 (Local), Tier 2 (On-Device), and Tier 3 (Cloud) via [AiOrchestrator]:
- **Category**: `AiTaskCategory.LINK`.
- **Privacy Firewall**:
  - URLs targeting private/loopback destinations or containing user info are classified as `PrivacyClassification.STRICTLY_LOCAL`, strictly preventing any cloud egress.
  - Query parameters with credentials or auth tokens are redacted via `SensitiveDataSanitizer` before building the AI request prompt.
- **Non-Overriding Supplementary Role**:
  - Deterministic heuristics govern the core security classification.
  - AI provides supplementary natural-language interpretation and contextual reasoning.
  - AI output can never downgrade or override deterministic Critical findings.

---

## 8. Threat Intelligence Sources (`ThreatIntelligenceProvider`)

- Abstraction layer: `ThreatIntelligenceProvider`.
- Default: `DefaultThreatIntelligenceProvider` explicitly reports `ThreatReputationResult.Unconfigured`.
- Ensures zero hardcoded secrets or mock threat feed data in production source code.

---

## 9. Verification & Testing Results

- **Unit Test Coverage**:
  - `UrlNormalizerTest`: 9 test cases verifying scheme handling, IDN, punycode, IP detection, and user-info spoofing.
  - `UrlStructureAnalyzerTest`: 7 test cases verifying brand masquerading, authentic domains, executables, and clean URL false-positive resistance.
  - `SafeRedirectAnalyzerTest`: 5 test cases verifying zero hops, single redirect, HTTPS downgrade, loops, and private IP SSRF blocking.
  - `DomainIntelligenceAnalyzerTest`: 4 test cases verifying registrable domain extraction, DNS, and TLS certificates.
  - `PhishingScorerTest`: 4 test cases verifying scoring consistency and false-positive resistance.
  - `LinkIntelligenceRepositoryTest`: 3 test cases verifying end-to-end repository pipeline, token redaction, and offline AI fallback.
  - `LinkIntelligenceViewModelTest`: 6 test cases verifying state transitions, parameter toggles, and duplicate submission prevention.
- **Total Suite**: 135 unit tests passed with 0 failures.
- **Build Verification**: Gradle debug APK compiled and verified (`assembleDebug`).
