# CYBERNEXUS AI — Platform Architecture & Documentation

> **Hybrid AI-Powered Personal Cybersecurity and Opportunity Intelligence Platform**  
> *"Your Digital World. One Intelligent Security Shield."*  
> Native Android Application — Phase 1 & Phase 2 Verified

---

## 1. Project Overview

**CYBERNEXUS AI** is an advanced, production-oriented personal cybersecurity and opportunity intelligence mobile application engineered for Android. The platform is architected across 13 planned development phases to provide proactive threat mitigation, system integrity analysis, decentralized zero-knowledge architecture, and intelligent on-device opportunity auditing.

### Milestones Completed:
- **Phase 1: Project & Architecture Foundation**: Verified Clean Architecture, toolchain compatibility, authentic hardware telemetry, version-controlled Gradle wrapper, and successful debug build.
- **Phase 2: UI/UX Foundation**: Premium cyber-intelligence design system (Deep Navy, Electric Blue, Cyan, Violet, Glassmorphism), full Jetpack Compose navigation backstack, and complete UI suites for all 13 core screens.

---

## 2. Design System (Phase 2)

- **Application Name:** `CYBERNEXUS AI`
- **Official Tagline:** `Your Digital World. One Intelligent Security Shield.`
- **Visual Theme:** Premium Dark Cyber-Intelligence Interface
- **Primary Color Palette:**
  - `CyberNavyDeep` (`#070B14`) — Root Background
  - `CyberNavySurface` (`#0F172A`) — Slate Navy Base
  - `CyberNavyCard` (`#131D31`) — Glassmorphic Container
  - `CyberElectricBlue` (`#2563EB`) — Primary Neon Blue
  - `CyberCyan` (`#00E5FF`) — Electric Cyan Accent
  - `CyberViolet` (`#7C3AED`) — Deep AI Purple
  - `CyberSuccess` (`#10B981`) — Emerald Verified
  - `CyberWarning` (`#F59E0B`) — Amber Caution
  - `CyberError` (`#EF4444`) — Crimson Threat Alert
- **UI Style:** Modern glassmorphism with subtle gradient cards, frosted borders (`0x3338BDF8`), rounded corners (`12.dp`–`20.dp`), clean typography hierarchy, and smooth crossfade transitions.

---

## 3. Core Screen Suites Implemented

1. **Welcome / Splash Screen (`SplashScreen.kt`)**: Animated pulsing shield emblem, branding, tagline, API 26+ baseline indicator, and direct entry points.
2. **Login Screen (`LoginScreen.kt`)**: Operator authentication portal with identity and passkey input fields, session token chip, password visibility toggle, and phase roadmap notice.
3. **Registration Screen (`RegisterScreen.kt`)**: Security profile initialization with handle, email, passkey inputs, and defensive tier selector (Personal Shield, Opportunity X-Ray, Enterprise Nexus).
4. **Nexus Command Centre Dashboard (`DashboardScreen.kt`)**: Central security workspace featuring authentic device telemetry (`android.os.Build`), master shield status, and interactive feature cards for all modules.
5. **Link Intelligence Screen (`LinkIntelligenceScreen.kt`)**: URL inspection interface with heuristic spoof checks, SSL scrutiny, and recursive redirect unpacking toggles.
6. **Message Intelligence Screen (`MessageIntelligenceScreen.kt`)**: SMS and instant message analysis suite with vector scrutiny for urgency lures, bank fraud, and credential harvesters.
7. **QR Shield Screen (`QrShieldScreen.kt`)**: Quishing defense interface with animated visual targeting reticle, image import, and manual payload parser.
8. **Opportunity X-Ray Screen (`OpportunityXRayScreen.kt`)**: Investment and recruitment scam audit submission workflow with fraud signature parameters.
9. **Nexus AI Assistant Screen (`NexusAssistantScreen.kt`)**: Conversational cybersecurity advisor chat interface with suggested prompt chips and real-time bubble rendering.
10. **Privacy Guardian Screen (`PrivacyGuardianScreen.kt`)**: Data leak defense controls with toggles for clipboard surveillance, ad tracker blocking, and sensor access alerts.
11. **App Security Review Screen (`AppSecurityScreen.kt`)**: Installed package audit interface with category filter tabs and high-risk permission matrices.
12. **Threat Connection Screen (`ThreatConnectionScreen.kt`)**: Multi-vector attack correlation graph visualizer linking threats across links, apps, and SMS.
13. **Activity & Security Alerts Screen (`ActivityHistoryScreen.kt`)**: Encrypted local audit log viewer with event filter chips and export workflow.
14. **Phase 1 Foundation Screen (`FoundationScreen.kt`)**: Preserved engineering diagnostic screen displaying live runtime telemetry and architectural layer status.

---

## 4. Technology Stack & Selected Versions

| Component | Selected Version | Scope / Notes |
|---|---|---|
| **Operating System** | Windows 11 (10.0 amd64) | Host development environment |
| **JDK** | Eclipse Adoptium Temurin 17.0.20.1 LTS | Set via `JAVA_HOME=C:\Users\Admin\AndroidJDK` |
| **Gradle** | 8.14.3 | Version-controlled Gradle Wrapper (`gradlew.bat`) |
| **Android Gradle Plugin (AGP)** | 8.13.0 | Modern Android application plugin |
| **Kotlin** | 2.3.20 | Kotlin language runtime and compiler |
| **Compose Compiler Plugin** | `org.jetbrains.kotlin.plugin.compose:2.3.20` | Integrated Kotlin 2.x Compose compiler |
| **Compose BOM** | `androidx.compose:compose-bom:2026.03.01` | Aligns Compose UI 1.10.6 & Material3 1.4.0 |
| **Material 3** | 1.4.0 (managed by BOM) | Adaptive Cyber-Intelligence theme |
| **Compile SDK** | API 36 (Android 16 Baklava) | Installed platform `android-36` |
| **Target SDK** | API 35 (Android 15 VanillaIceCream) | Modern target compliance |
| **Minimum SDK** | API 26 (Android 8.0 Oreo) | Strictly adheres to backward compatibility |
| **Application ID / Namespace** | `com.cybernexus.ai` | Standard reverse-DNS package identifier |

---

## 5. Navigation & Reusable Components

- **Navigation Controller (`NexusNavigator.kt`)**: Type-safe stack navigation controller supporting push, pop, clear, and native Android `BackHandler` integration.
- **Navigation Contract (`NavDestination.kt`)**: Sealed interface cataloging all 14 screens with unique route keys and human-readable titles.
- **Reusable UI Components**:
  - `CyberPrimaryButton`: Gradient action button with press animations and icon support.
  - `CyberSecondaryButton`: Outlined glassmorphic button with frosted border.
  - `CyberTextButton`: Compact action button for secondary links and toggles.
  - `CyberGlassCard`: Translucent frosted card container with gradient rim borders.
  - `CyberFeatureCard`: Interactive navigation card for dashboard modules.
  - `CyberTextField`: Input field with custom label, outline focus states, and password visibility toggle.
  - `CyberTopBar`: Consistent top app bar with status bar padding, back button, title, and action slot.
  - `CyberStatusChip`: Real-time operational indicator pills.
  - `CyberMiniBadge`: Compact phase and category indicator badges.

---

## 6. Build, Test & Deployment Verification

### Unit Tests
```cmd
$env:JAVA_HOME = "C:\Users\Admin\AndroidJDK"
.\gradlew.bat test
```
- **Result:** `BUILD SUCCESSFUL` (Exit code 0).
- **Test Coverage:** All unit tests pass across platform utilities, telemetry use cases, configuration constants, navigation contracts, and backstack controller:
  - `PlatformUtilsTest` (6 tests)
  - `GetSystemInfoUseCaseTest` (1 test)
  - `AppConfigTest` (1 test)
  - `NavDestinationTest` (3 tests)
  - `NexusNavigatorTest` (4 tests)

### Debug APK Compilation
```cmd
$env:JAVA_HOME = "C:\Users\Admin\AndroidJDK"
.\gradlew.bat assembleDebug
```
- **Result:** `BUILD SUCCESSFUL` (Exit code 0).
- **Generated Artifact:** `app/build/outputs/apk/debug/app-debug.apk`
- **File Size:** `12,027,252 bytes` (~11.47 MB)
- **SHA-256 Checksum:** `2D9F78BCB8E0F5A251215056496186DC9DE0F69DAC32A9B29D7269F67472B6B6`

### Physical Device Deployment
```cmd
adb devices -l
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.cybernexus.ai/.MainActivity
```
- **Status:** Pending physical device USB connection (no emulator-dependent workflow).

---

## 7. Development Roadmap (13 Phases)

| Phase | Milestone | Status | Key Deliverables |
|---|---|---|---|
| **Phase 1** | **Project & Architecture Foundation** | **DONE** | Clean Architecture, Gradle Wrapper, Telemetry, API 26 Baseline |
| **Phase 2** | **UI/UX Foundation** | **DONE** | Glassmorphic Design System, 13 Screens, Compose Navigation |
| **Phase 3** | **Authentication & Vault** | *Scheduled* | Firebase Auth, Biometric Keystore, Encrypted Session Vault |
| **Phase 4** | **Link Intelligence Engine** | *Scheduled* | Real-time heuristic URL scanner, SSL certificate validator |
| **Phase 5** | **Message Intelligence Engine** | *Scheduled* | NLP smishing detection, fraud signature parsing |
| **Phase 6** | **QR Shield Engine** | *Scheduled* | CameraX barcode scanning, payload sanitizer |
| **Phase 7** | **Opportunity X-Ray Engine** | *Scheduled* | Autonomous recruitment and investment scam analysis |
| **Phase 8** | **Nexus AI Assistant** | *Scheduled* | Gemini Nano & Cloud conversational cyber defense |
| **Phase 9** | **Privacy Guardian Engine** | *Scheduled* | Android AppOps sensor auditing, tracker blocking |
| **Phase 10** | **App Security Review Engine** | *Scheduled* | PackageManager risk analysis, sideloaded APK scanning |
| **Phase 11** | **Threat Connection Engine** | *Scheduled* | Multi-vector attack graph correlation engine |
| **Phase 12** | **Activity & Security Alerts** | *Scheduled* | Encrypted local SQLite/Room audit logs, notification daemon |
| **Phase 13** | **Production Hardening** | *Scheduled* | ProGuard/R8 optimization, security audits, release signing |
