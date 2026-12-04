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

## Phase 1 batch (2026-12-03, local)

| # | Command | Exit | Result | Evidence |
|---|---|---|---|---|
| P1-1 | `./gradlew --no-daemon testDebugUnitTest detekt ktlintCheck` (after data layer) | 0 | JVM tests + static checks pass | local log |
| P1-2 | `./gradlew --no-daemon testDebugUnitTest detekt ktlintCheck :app:assembleDebug :app:assembleDebugAndroidTest` (after HOME/UI batch) | 0 | Unit/static checks pass, debug + androidTest APKs compile | local log |
| P1-3 | `./gradlew --no-daemon qualityCheck` | 0 | Full quality gate pass; lint 0 errors, 2 known warnings | `app/build/reports/lint-results-debug.txt` |
| P1-4 | `ANDROID_SERIAL=emulator-5554 ./gradlew --no-daemon verifyConnectedTests` on API 31 | 0 | 5 tests, 0 failures, 0 errors, 0 skipped | `TEST-B-Morph_API_31(AVD) - 12.xml` |
| P1-5 | `ANDROID_SERIAL=emulator-5554 ./gradlew --no-daemon verifyConnectedTests` on API 37 | 0 | 5 tests, 0 failures, 0 errors, 0 skipped | `TEST-Medium_Phone_API_37.0(AVD) - 17.xml` |

## Phase 1 closure batch (2026-12-04, local)

The closure batch added the launcher package-visibility query. Before the fix,
B-Morph's catalog showed only 2 apps on API 31 while Quickstep listed 19. After
the `<queries>` declaration, B-Morph listed 20 apps on API 31 and 22 on API 37.

| # | Command / validation | Exit | Result | Evidence |
|---|---|---|---|---|
| P1C-1 | `./gradlew --no-daemon qualityCheck` (after `<queries>` fix) | 0 | Full gate pass; 0 errors, 2 known warnings | local log |
| P1C-2 | `ANDROID_SERIAL=emulator-5554 ./gradlew --no-daemon verifyConnectedTests` on API 31 | 0 | 6 tests, 0 failures, 0 errors, 0 skipped | `TEST-B-Morph_API_31(AVD) - 12.xml` |
| P1C-3 | `ANDROID_SERIAL=emulator-5554 ./gradlew --no-daemon verifyConnectedTests` on API 37 | 0 | 6 tests, 0 failures, 0 errors, 0 skipped | `TEST-Medium_Phone_API_37.0(AVD) - 17.xml` |
| P1C-4 | API 31 manual ADB/UiAutomator validation | n/a | HOME role grant and default UI, 20-app catalog, fixture launch, HOME return, fixture uninstall/reinstall refresh, role revoke, role request refusal, rotation recreation, no B-Morph crash | `/tmp/opencode/final-api31*` (local run logs) |
| P1C-5 | API 37 manual ADB/UiAutomator validation | n/a | 22-app catalog, fixture launch, HOME return, fixture uninstall/reinstall refresh, role grant/revoke/refusal, rotation recreation, no B-Morph crash | `/tmp/opencode/final-api37` (local run logs) |
| P1C-6 | GitHub Actions run [47385587127](https://github.com/Ruraam/B-Morph/actions/runs/47385587127) | success | Quality gate passed on commit `182df3f` | GitHub Actions |

API 37's first scripted pass hit emulator orchestration races (role command and
UI-dump timing, plus System UI ANRs); every failed item was re-run manually and
passed. Only the manual re-runs are counted. The API 31 run had no such
orchestration failures.

The debug APK built from `182df3f` is
`app/build/outputs/apk/debug/app-debug.apk` (33 MB, SHA-256
`92b651e9811862260997cfaf91c5b37e62ceb486fde0a8145f31d4584d169cc4`), copied to
`/tmp/opencode/B-Morph-phase1-debug.apk` for physical Samsung Galaxy S24+
validation. The APK manifest contains the `<queries>` declaration.

### Phase 1 physical device validation (reported by the project owner)

The following checks were **reported by the project owner** on a Samsung Galaxy
S24+. They were not executed or independently reproduced by the development
agent, and no physical-device logs or screenshots were supplied.

| Check | Reported result |
|---|---|
| Install the Phase 1 debug APK | PASS |
| Grant the HOME role | PASS |
| Gesture HOME navigation | PASS |
| Return to the app catalog/drawer | PASS |
| Launcher persistence after a full reboot | PASS |
| Quickstep operation | PASS; no privileged Quickstep-service integration is claimed |
| Switch default launcher from B-Morph to Lawnchair | PASS |
| Switch default launcher from Lawnchair to B-Morph | PASS |

These results are owner-reported evidence only. Automated emulator evidence
remains the API 31/API 37 runs above. A Phase 2 physical validation is pending
unless the owner reports it separately.

### Phase 1 merge

PR [#1](https://github.com/Ruraam/B-Morph/pull/1) was merged into `main` with a
merge commit (`91b2c68`) after the final CI run
[47387776698](https://github.com/Ruraam/B-Morph/actions/runs/47387776698)
passed on head `8cc5a91`. No squash, rebase, or history rewrite was used.

## Instrumented tests

### Phase 0 (historical)

API 37.0 and API 31.0 each ran 2 Phase 0 tests, 0 failures. The Phase 0 screen
was replaced in Phase 1.

### Phase 1 (2026-12-03 and closure batch 2026-12-04)

`connectedDebugAndroidTest` ran sequentially (one emulator at a time):

- API 31.0 (`emulator-5554`, Google APIs x86_64, Android 12) — 6 tests, 0
  failures, 0 errors, 0 skipped.
- API 37.0 (`emulator-5554`, Google APIs Play Store x86_64, Android 17) — 6
  tests, 0 failures, 0 errors, 0 skipped.

Executed tests:

- `MainActivityTest.homeScreenShowsDefaultLauncherState`
- `MainActivityTest.drawerOpensAndShowsCatalogState`
- `MainActivityTest.activityRecreationPreservesHomeScreen`
- `MainActivityTest.defaultLauncherActionIsVisibleWhenNotDefaultOrRoleUnavailable`
- `MainActivityTest.canLaunchBMorphFromDrawer`
- `LauncherAppsVisibilityTest.launcherIntentQuerySeesInstalledLauncherActivities`

The first API 37 attempt failed before test execution due to a transient adb
package-manager install error (`Broken pipe`); `verifyConnectedTests` correctly
reported 0 executed tests. The emulator was healthy on retry and the rerun
passed. The transient failed attempt is not counted as a passing result.

The wrapper task `verifyConnectedTests` checks the XML result and fails if no
test case executed; this guards against a device-install failure being reported
as a successful zero-test run. A first attempt on API 37 failed during
installation because the emulator was offline; it was rerun after the device
stabilized and is not counted as a passing result.

## Remote CI

Phase 0: GitHub Actions run
[46990714991](https://github.com/Ruraam/B-Morph/actions/runs/46990714991)
completed successfully on commit `806d47f2e2f9817531cbfea6e9fd93d453a1fc6a`.

Phase 1: PR [#1](https://github.com/Ruraam/B-Morph/pull/1), GitHub Actions run
[47011970473](https://github.com/Ruraam/B-Morph/actions/runs/47011970473)
— **success** on head `61f24f1`.

Phase 1 closure: GitHub Actions run
[47385587127](https://github.com/Ruraam/B-Morph/actions/runs/47385587127)
— **success** on head `182df3f` (package-visibility fix).

Phase 1 final PR head: GitHub Actions run
[47387776698](https://github.com/Ruraam/B-Morph/actions/runs/47387776698)
— **success** on head `8cc5a91`; PR #1 then merged with merge commit `91b2c68`.

## Unit tests

Phase 1 `testDebugUnitTest` covers:

- `com.ruraam.bmorph.core.AppIdentityTest` — identity, phase, SDK/license.
- `com.ruraam.bmorph.core.SearchTextTest` — normalization and matching.
- `com.ruraam.bmorph.core.AppCatalogTest` — profile/component identity,
  deduplication, stable ordering, incremental merge, disabled entries.
- `com.ruraam.bmorph.apps.LauncherAppsRepositoryTest` — load, partial profile
  failure, package/profile query, change events, launch mapping, label fallback.

All unit tests pass in the recorded Phase 1 runs.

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

- A physical Samsung Galaxy S24+ validation was **reported by the project
  owner** and is listed above; it was not independently executed by the
  development agent. Phase 2 physical validation is pending.
- API 32–36, tablets, foldables, and OEM skins are untested. API 31 and API 37
  emulators were tested. Work profile, private space, and multi-profile behavior
  are deferred to the phases that own those features, as authorized.
- Instrumented tests require a booted emulator/device and are not run by hosted
  CI; they were executed locally on API 31 and API 37.
- No performance, battery, or startup measurement is claimed.
- GitHub Actions emits non-fatal Node.js 20 deprecation notices for the pinned
  action versions.
- Phase 1 remote CI is green for PR #1 head `182df3f`; instrumented tests remain
  local-only in CI.
- API 37 manual orchestration needed retries because of emulator System UI ANRs;
  the final manual re-runs passed. This is an emulator timing limitation, not a
  claimed app failure.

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
