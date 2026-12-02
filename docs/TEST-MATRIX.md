# Test Matrix

All results below are from the local workspace at
`/home/romain/Projets/B-Morphe` on 2026-12-02 unless stated otherwise. A result
is only listed as passing when the command actually completed successfully.

## Environment

| Item | Value |
|---|---|
| OS | Debian (forky), Linux x86_64 |
| JDK | OpenJDK 17.0.21.1 |
| Gradle | 9.6.0 (wrapper, SHA-256 pinned) |
| Android Gradle Plugin | 9.5.3 |
| Kotlin / KGP | 2.5.0 |
| compileSdk / targetSdk / minSdk | 37.1 / 37 / 31 |
| Build Tools | 36.0.0 |
| Tested emulator | API 37.0 Google APIs Play Store x86_64 emulator |

## Commands and results

| # | Command | Exit | Result | Evidence |
|---|---|---|---|---|
| 1 | `./gradlew --version` | 0 | Gradle 9.6.0, JVM 17.0.21.1 | wrapper output |
| 2 | `./gradlew assembleDebug` | 0 | Debug APK built (32 MB) | `app/build/outputs/apk/debug/app-debug.apk` |
| 3 | `./gradlew testDebugUnitTest assembleRelease` | 0 | 8 unit tests, 0 failures; unsigned release APK (2.0 MB) | `app/build/test-results/testDebugUnitTest/*.xml`; `app/build/outputs/apk/release/app-release-unsigned.apk` |
| 4 | `./gradlew lintDebug` | 0 | 0 errors, 2 warnings | `app/build/reports/lint-results-debug.{html,txt,xml}` |
| 5 | `./gradlew detekt ktlintCheck` | 0 | Detekt and ktlint pass | `build/reports/detekt/` |
| 6 | `./gradlew verifySbomLicenses` | 0 | 102/102 components checked; all licenses allowlisted | `app/build/reports/cyclonedx/bom.json` |
| 7 | `./gradlew --write-verification-metadata sha256 assembleDebug assembleRelease testDebugUnitTest lintDebug detekt ktlintCheck :app:cyclonedxDirectBom assembleDebugAndroidTest` | 0 | 506 components / 935 artifacts recorded | `gradle/verification-metadata.xml` |
| 8 | `./gradlew clean qualityCheck assembleDebugAndroidTest` | 0 | Full gate + androidTest compilation | `build/` outputs |
| 9 | `./gradlew qualityCheck` (final, after task-input fixes) | 0 | Full gate; Detekt and ktlint reran | `build/` outputs |
| 10 | PyYAML `safe_load` validation of `.github/workflows/ci.yml` | 0 | YAML parses as a mapping with the `quality` job and 7 steps | CI workflow file |
| 11 | `./gradlew verifyConnectedTests` | 0 | 2 instrumented tests, 0 failures, 0 errors, 0 skipped | `app/build/outputs/androidTest-results/connected/debug/TEST-*.xml` |

## Instrumented tests

`connectedDebugAndroidTest` ran on `emulator-5554` (API 37.0):

- `com.ruraam.bmorph.MainActivityTest.phase0ScreenIsDisplayed`
- `com.ruraam.bmorph.MainActivityTest.normalizationDiagnosticUpdates`

The suite reported 2 tests, 0 failures, 0 errors, and 0 skipped. The wrapper
task `verifyConnectedTests` checks the XML result and fails if no test case
executed; this guards against a device-install failure being reported as a
successful zero-test run. A first attempt did fail during installation because
the emulator was offline; it was rerun after the device stabilized and is not
counted as a passing result.

## Unit tests

`testDebugUnitTest` ran:

- `com.ruraam.bmorph.core.AppIdentityTest` — 3 tests, 0 failures.
- `com.ruraam.bmorph.core.SearchTextTest` — 5 tests, 0 failures.

The tests cover identity constants, accent/case/whitespace normalization,
locale-independent dotted-I handling, token matching, and empty-query behavior.

## Lint warnings

The final lint run reports two warnings and zero errors:

1. `AndroidGradlePluginVersion`: Gradle 9.9.3 is newer than the pinned 9.6.0.
   This is intentional; 9.6.0 is the AGP 9.5 minimum/default baseline.
2. `ObsoleteSdkInt`: `mipmap-anydpi-v26` is considered unnecessary at
   `minSdk 31`. The folder is kept because moving adaptive icons to
   `mipmap-anydpi` caused resource-merger/AAPT failures in this environment.

No lint baseline was added. Warnings are documented, not suppressed.

## Failures found and fixed during the batch

| Failure | Fix |
|---|---|
| `checkDebugAarMetadata` rejected Compose 1.13.1 against `android-37.0` | Installed `platforms;android-37.1`; set `compileSdkMinor = 1` |
| `cyclonedxBom` extension not found in AGP 9 Kotlin DSL | Used the `cyclonedxDirectBom` task and typed `CyclonedxDirectTask` configuration |
| ktlint CLI had ambiguous `external`/`shadowed` variants | Requested the `shadowed` variant explicitly |
| Detekt config contained CLI-only properties | Removed `buildUponDefaultConfig`/`allRules` from the YAML; passed the flag on the command line |
| Configuration cache rejected script captures in `doFirst` | Removed the `doFirst` directory creation and declared outputs instead |
| Renaming `mipmap-anydpi-v26` to `mipmap-anydpi` broke resource merging | Reverted to the working `-v26` layout; documented the lint warning |
| Lint warned about backup/obsolete SDK checks | Added data-extraction rules and removed the redundant SDK check |

## Limitations

- No physical-device test has been run.
- API 31–36, tablets, foldables, and OEM skins are untested.
- Instrumented tests require a booted emulator/device and are not run by hosted
  CI in this batch.
- No performance, battery, or startup measurement is claimed.
- Remote GitHub Actions has not run because no remote exists and nothing has
  been pushed.

## Reproduction

```bash
cd /home/romain/Projets/B-Morphe
./gradlew --version
./gradlew assembleDebug assembleRelease testDebugUnitTest lintDebug
./gradlew detekt ktlintCheck
./gradlew verifySbomLicenses
./gradlew qualityCheck
./gradlew verifyConnectedTests   # requires a device/emulator
```
