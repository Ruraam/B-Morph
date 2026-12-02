# ADR 0001 — Toolchain and SDK Baseline

- **Status:** Accepted
- **Date:** 2026-12-02
- **Deciders:** B-Morph maintainers

## Context

Phase 0 needs a stable, mutually compatible JDK/Gradle/AGP/Kotlin/Android SDK
combination that can be proven with a real build, not just metadata checks. The
project also needs a modern Compose baseline, JDK 17 compatibility, and a
toolchain that works with AGP 9's built-in Kotlin support.

## Decision

Use the following baseline:

| Component | Version |
|---|---|
| JDK | 17 (verified with OpenJDK 17.0.21.1) |
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.5.3 |
| Kotlin / KGP | 2.5.0 |
| compileSdk | 37.1 (`compileSdk = 37`, `compileSdkMinor = 1`) |
| targetSdk | 37 |
| minSdk | 31 |
| Build Tools | 36.0.0 |
| Compose BOM | 2026.12.00 |
| activity-compose | 1.13.0 |
| core-ktx | 1.19.1 |

Do **not** apply `org.jetbrains.kotlin.android`. AGP 9 provides built-in Kotlin.
The `org.jetbrains.kotlin.plugin.compose` plugin at 2.5.0 aligns KGP to 2.5.0.

## Evidence

- AGP 9.5.3 documentation: Gradle 9.6.0 is the minimum/default, JDK 17 is
  required, Build Tools 36.0.0 is the default, and API 37 is supported.
- AGP 9.5.3's POM depends on KGP 2.2.10; Android's built-in Kotlin guidance
  allows a declared Kotlin plugin version at or above that baseline and aligns
  KGP to it.
- Real builds with this exact combination succeeded:
  `assembleDebug`, `assembleRelease`, `testDebugUnitTest`, `lintDebug`,
  `detekt`, `ktlintCheck`, `verifySbomLicenses`, and
  `clean qualityCheck assembleDebugAndroidTest`.
- Compose UI 1.13.1 requires `compileSdk` 37.1 or newer; the build initially
  failed against 37.0 in `checkDebugAarMetadata`. Installing platform 37.1 and
  setting `compileSdkMinor = 1` fixed it.

## Alternatives considered

1. **AGP default KGP 2.2.10 + Compose BOM 2025.10.01.** A conservative fallback
   if Kotlin 2.5.0 or Compose 1.13.1 failed. It was not needed; the verified
   build passed with the newer combination.
2. **Kotlin 2.4.21 (used by Lawnchair/Kvaesitso).** Also plausible, but
   Lawnicons already used Kotlin 2.5.0 with AGP 9.5.3, and the real build proved
   2.5.0 works here.
3. **Gradle 9.9.3 (used by Lawnchair/Lawnicons).** Newer, but AGP 9.5.3's
   documented minimum/default is 9.6.0. Pinning 9.6.0 keeps the verified
   combination aligned with AGP's tested baseline. Lint reports the newer
   version as an informational warning.
4. **compileSdk 37.0 + older Compose.** Rejected because it would require
   downgrading Compose solely to avoid installing platform 37.1. The platform is
   a normal SDK package and is required in CI.

## Consequences

- Contributors and CI must install `platforms;android-37.1` and Build Tools
  36.0.0.
- The Gradle wrapper and dependency verification metadata must stay in sync with
  this baseline.
- Upgrading any component requires a real build/test run and an update to this
  ADR, `BUILD.md`, `COMPATIBILITY.md`, and `TEST-MATRIX.md`.
- The project intentionally accepts the Gradle 9.9.3 lint warning rather than
  drifting from the AGP-tested Gradle baseline.
