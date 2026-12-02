# Test Matrix

All results below are from a local checkout on 2026-12-02 unless stated
otherwise. A result is only listed as passing when the command actually
completed successfully.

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
| Tested emulators | API 37.0 Google APIs Play Store x86_64; API 31.0 Google APIs x86_64 |

## Commands and results

| # | Command | Exit | Result | Evidence |
|---|---|---|---|---|
| 1 | `./gradlew --version` | 0 | Gradle 9.6.0, JVM 17.0.21.1 | wrapper output |
| 2 | `./gradlew assembleDebug` | 0 | Debug APK built (32 MB) | `app/build/outputs/apk/debug/app-debug.apk` |
| 3 | `./gradlew testDebugUnitTest assembleRelease` | 0 | 8 unit tests, 0 failures; unsigned release APK (2.0 MB) | `app/build/test-results/testDebugUnitTest/*.xml`; `app/build/outputs/apk/release/app-release-unsigned.apk` |
| 4 | `./gradlew lintDebug` | 0 | 0 errors, 2 warnings | `app/build/reports/lint-results-debug.{html,txt,xml}` |
| 5 | `./gradlew detekt ktlintCheck` | 0 | Detekt and ktlint pass | `build/reports/detekt/` |
| 6 | `./gradlew verifySbomLicenses` | 0 | 102/102 components checked; all licenses allowlisted | `app/build/reports/cyclonedx/bom.json` |
| 7 | `./gradlew --write-verification-metadata sha256 assembleDebug assembleRelease testDebugUnitTest lintDebug detekt ktlintCheck :app:cyclonedxDirectBom assembleDebugAndroidTest` | 0 | 506 components / 935 artifacts initially; 516 / 954 after clean-CI metadata completion | `gradle/verification-metadata.xml` |
| 8 | `./gradlew clean qualityCheck assembleDebugAndroidTest` | 0 | Full gate + androidTest compilation | `build/` outputs |
| 9 | `./gradlew qualityCheck` (final, after task-input fixes) | 0 | Full gate; Detekt and ktlint reran | `build/` outputs |
| 10 | PyYAML `safe_load` validation of `.github/workflows/ci.yml` | 0 | YAML parses as a mapping with the `quality` job and 7 steps | CI workflow file |
| 11 | `./gradlew verifyConnectedTests` on API 37 | 0 | 2 instrumented tests, 0 failures, 0 errors, 0 skipped | Earlier connected-test XML |
| 12 | `./gradlew verifyConnectedTests` on API 31 | 0 | 2 instrumented tests, 0 failures, 0 errors, 0 skipped | `app/build/outputs/androidTest-results/connected/debug/TEST-B-Morph_API_31(AVD) - 12.xml` |
| 13 | `GRADLE_USER_HOME=/tmp/... ./gradlew --write-verification-metadata sha256 qualityCheck` | 0 | Fresh-cache resolution; metadata regenerated and gate passed | `gradle/verification-metadata.xml` |
| 14 | GitHub Actions run [46990714991](https://github.com/Ruraam/B-Morph/actions/runs/46990714991) | success | Quality gate passed on commit `806d47f` | GitHub Actions |

## Instrumented tests

`connectedDebugAndroidTest` ran on two emulators:

- API 37.0 (`emulator-5554`, Google APIs Play Store x86_64).
- API 31.0 (`emulator-5554`, Google APIs x86_64, Android 12).

Each run executed:

- `com.ruraam.bmorph.MainActivityTest.phase0ScreenIsDisplayed`
- `com.ruraam.bmorph.MainActivityTest.normalizationDiagnosticUpdates`

Both suites reported 2 tests, 0 failures, 0 errors, and 0 skipped. The API 31
XML is `TEST-B-Morph_API_31(AVD) - 12.xml`; the earlier API 37 result was
recorded before the API 31 run replaced the connected-results directory.

The wrapper task `verifyConnectedTests` checks the XML result and fails if no
test case executed; this guards against a device-install failure being reported
as a successful zero-test run. A first attempt on API 37 failed during
installation because the emulator was offline; it was rerun after the device
stabilized and is not counted as a passing result.

## Remote CI

GitHub Actions run
[46990714991](https://github.com/Ruraam/B-Morph/actions/runs/46990714991)
completed successfully on commit `806d47f2e2f9817531cbfea6e9fd93d453a1fc6a`.
The `Quality gate` job ran the checked-in workflow, installed JDK 17,
`platforms;android-37.1`, and Build Tools 36.0.0, then executed
`./gradlew --no-daemon qualityCheck`. It did not run instrumented tests; those
were executed locally on API 31 and API 37.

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
   `minSdk 31`. Removing the qualifier (`mipmap-anydpi`) caused AAPT2 to fail
   with `resource mipmap/ic_launcher not found`; using `mipmap-anydpi-v31`
   built but still produced the same warning. The folder is therefore kept at
   `-v26`.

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
| `mipmap-anydpi-v31` still triggered `ObsoleteSdkInt` | Kept `-v26`; the warning is a tool false positive for this AAPT2 requirement |
| Lint warned about backup/obsolete SDK checks | Added data-extraction rules and removed the redundant SDK check |
| CI `setup-android` failed installing the removed `tools` SDK package | Set `packages: platform-tools`; the workflow installs the required packages explicitly |
| CI dependency verification failed on 16 BOM/POM metadata files | Regenerated metadata with a fresh `GRADLE_USER_HOME`; no dependency version changed |

## Limitations

- No physical-device test has been run.
- API 32–36, tablets, foldables, and OEM skins are untested. API 31 and API 37
  emulators were tested.
- Instrumented tests require a booted emulator/device and are not run by hosted
  CI; they were executed locally on API 31 and API 37.
- No performance, battery, or startup measurement is claimed.
- GitHub Actions emitted non-fatal Node.js 20 deprecation notices for the pinned
  action versions. They did not affect the successful run.

## Reproduction

```bash
cd /path/to/B-Morph
./gradlew --version
./gradlew assembleDebug assembleRelease testDebugUnitTest lintDebug
./gradlew detekt ktlintCheck
./gradlew verifySbomLicenses
./gradlew qualityCheck
./gradlew verifyConnectedTests   # requires a device/emulator
```
