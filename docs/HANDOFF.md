# B-Morph — Development Handoff

This is the short operational memory for any model or developer resuming work.
It is updated after every significant work batch. Detailed design lives in
[`ARCHITECTURE.md`](ARCHITECTURE.md), [`ROADMAP.md`](ROADMAP.md),
[`UPSTREAM-AUDIT.md`](UPSTREAM-AUDIT.md), and the ADRs under [`adr/`](adr/).
Do not duplicate those documents here.

## Current phase and batch

- **Phase 1 — Launcher Core and Android Integration (closed 2026-12-04).**
- **Phase 2 — Home Workspace and Navigation Foundation (authorized, in
  progress).**
- Phase 1 branch: `feature/phase1-launcher-core`, merged into `main` with merge
  commit `91b2c68` after the final CI run passed. PR
  [#1](https://github.com/Ruraam/B-Morph/pull/1) is merged.
- Phase 1 batch completed: roadmap alignment, pure catalog/domain,
  `LauncherApps` data layer, HOME/LAUNCHER manifest filters, `RoleManager`
  request/status wiring, minimal home/drawer Compose UI, async catalog loading,
  incremental package refresh with generation-based race handling, icon cache
  invalidation, launch error handling, and the launcher package-visibility
  `<queries>` declaration.
- Critical Phase 1 fix: without `<queries>`, API 31+ package visibility limited
  B-Morph's catalog to 2 system apps while Quickstep listed 19. The narrow
  LAUNCHER intent query restores the full catalog (20 apps on API 31, 22 on
  API 37) without `QUERY_ALL_PACKAGES`. A connected regression test covers it.
- Phase 1 local validation: `qualityCheck` pass; instrumented tests 6/0/0/0 on
  API 31 and 6/0/0/0 on API 37 (sequential, one emulator at a time).
- Phase 1 manual closure validations passed on both APIs: HOME role
  grant/refuse/revoke, HOME return, fixture launch, fixture install/uninstall
  catalog refresh, activity recreation, and no B-Morph crash.
- Physical Samsung Galaxy S24+ validation was reported by the project owner:
  debug APK install, HOME role, gesture HOME, drawer return, reboot persistence,
  Quickstep operation, and switching B-Morph ↔ Lawnchair all passed. These are
  **owner-reported** results, not independently executed by the development
  agent; no physical-device logs were provided.
- Phase 1 remote CI: PR run
  [47387776698](https://github.com/Ruraam/B-Morph/actions/runs/47387776698)
  — **success** on head `8cc5a91` before the merge.
- Phase 1 debug APK: `/tmp/opencode/B-Morph-phase1-debug.apk` (SHA-256
  `92b651e9811862260997cfaf91c5b37e62ceb486fde0a8145f31d4584d169cc4`).
- Phase 2 persistence decision: platform `SQLiteOpenHelper` behind a
  `WorkspaceStore` abstraction, with transactions and explicit schema
  migrations. No Room/DataStore/KSP dependency is added.
- No Billing dependency, entitlement code, trial gating, or purchase UI exists.

## Non-negotiable objectives and constraints

- Independent Android launcher by Ruraam Technologies.
- Application ID `com.ruraam.bmorph`; `minSdk = 31`; Kotlin; Compose with native
  views only when justified; GPL-3.0-only.
- No trackers, ads, accounts, subscriptions, mandatory Play Services/network/
  root/Shizuku, hidden APIs, excessive permissions, WebView-based core UI,
  proprietary dependencies, or downloadable/executable code.
- Commercial direction: free trial, then a one-time permanent unlock. GPLv3
  rights must remain intact; source builds must stay possible; no intrusive DRM
  and no mandatory proprietary server. See
  [`MONETIZATION.md`](MONETIZATION.md).
- No invented tests or results. Unfinished work is labeled unfinished.
- No push, force-push, history rewrite, or destructive Git operation without
  explicit authorization.
- Do not copy upstream code or assets. Concepts may be reimplemented only after
  license review.
- Work sequentially. Phase 2 is authorized; do not start Phase 3+ without
  explicit authorization.

## Validated architecture decisions

- Single Android application module `:app`; add modules only when they contain
  real code.
- Package-by-feature under `com.ruraam.bmorph`; pure Kotlin stays in `core`
  without Android imports.
- Compose UI; native views only with a documented justification.
- AGP built-in Kotlin. Do **not** apply `org.jetbrains.kotlin.android`. The
  Compose compiler plugin declares Kotlin 2.5.0 and aligns KGP.
- Release builds are unsigned and shrinking is enabled. No signing secrets are
  committed.
- CI runs the same Gradle gate as local development and must fail on real
  failures.
- Dependency verification, SBOM generation, and license allowlisting are part
  of the gate.
- Future commercial code must live in a provider-independent entitlement module
  outside the launcher core and rendering engines. Google Play Billing, when
  authorized, is only an adapter behind that contract.

See [`adr/0001-toolchain.md`](adr/0001-toolchain.md),
[`adr/0002-module-structure.md`](adr/0002-module-structure.md),
[`adr/0003-quality-gates.md`](adr/0003-quality-gates.md), and
[`adr/0004-phase0-ui.md`](adr/0004-phase0-ui.md).

## Commercial orientation (documented, not implemented)

- Free trial with all features, followed by a single permanent unlock. No
  subscription. Trial duration and price are undecided.
- No ads, telemetry, or mandatory Ruraam account. Google Play Billing is the
  planned payment path for Google Play distribution.
- The entitlement layer must be provider-independent and isolated from the
  launcher core, storage, and graphics engines.
- Purchases must restore, work offline after validation, and preserve the
  workspace and settings. Trial expiry must leave a minimal launcher that can
  still launch apps and switch launchers.
- GPL-3.0-only stays non-negotiable: a purchase must not restrict GPLv3 rights,
  and building from source must remain possible.
- No intrusive DRM, no device fingerprinting, no remote kill switch, and no
  mandatory proprietary server.
- No Billing dependency or commercial code is present in Phase 0. Read
  [`MONETIZATION.md`](MONETIZATION.md) before proposing commercial work.

## Exact toolchain and dependency versions

| Component | Version |
|---|---|
| JDK | 17.0.21.1 (Debian OpenJDK) |
| Gradle | 9.6.0 (SHA-256 `bbaeb2fef8710818cf0e261201dab964c572f92b942812df0c3620d62a529a01`) |
| Android Gradle Plugin | 9.5.3 |
| Kotlin / KGP | 2.5.0 |
| compileSdk / targetSdk | 37.1 / 37 |
| minSdk | 31 |
| Build Tools | 36.0.0 |
| Compose BOM | 2026.12.00 (Compose UI/runtime 1.13.1, Material3 1.5.0) |
| activity-compose | 1.13.0 |
| core-ktx | 1.19.1 |
| JUnit | 4.13.2 |
| AndroidX Test JUnit | 1.3.0 |
| Espresso | 3.7.0 |
| AndroidX Test Runner | 1.7.0 |
| Detekt CLI | 1.23.8 |
| ktlint CLI | 1.8.0 |
| CycloneDX Gradle plugin | 3.6.1 |

AGP 9.5.3 documents Gradle 9.6.0 as the minimum/default, JDK 17, Build Tools
36.0.0, and API 37. Compose 1.13.1 requires compileSdk 37.1, hence
`compileSdkMinor = 1`.

## Completed work

### Phase 0 (closed)

- Audited upstream repositories at exact commits:
  - AOSP Launcher3 `2663cf0a414bd603d6a833cb691cea76eb1897b7`
  - Lawnchair `e3aed0498f2d389bccf079962890a097086039c9`
  - Kvaesitso `8462c8cae857207442d1976715795f54d599e94d`
  - Fossify Launcher `b1655590064ec1f425e51274ab300c5392e8b15b`
  - Lawnicons `0fc2ec66bb734cc352f3ef2f7fd36b20c1ee9cb7`
- Confirmed root licenses: Launcher3 Apache-2.0, Lawnchair Apache-2.0,
  Kvaesitso GPL-3.0, Fossify GPL-3.0, Lawnicons Apache-2.0.
- Created the minimal `:app` module, Compose Phase 0 screen, theme, pure-Kotlin
  identity/search helpers, JVM tests, and instrumented UI test.
- Built debug and unsigned release APKs.
- Ran unit tests, lint, Detekt, ktlint, SBOM generation, and license checks.
- Ran the instrumented UI tests on an API 37 emulator: 2 tests, 0 failures.
- Added `verifyConnectedTests`, which fails when a connected run executes zero
  tests, and confirmed it passes.
- Generated and verified Gradle dependency verification metadata.
- Added the CI workflow and validated its YAML syntax.
- Wrote README, CONTRIBUTING, SECURITY, architecture, roadmap, upstream audit,
  license matrix, icon-pack spec, compatibility, threat model, performance, test
  matrix, build guide, four ADRs, and the monetization orientation.
- Removed personal absolute paths from tracked documentation.
- Published `https://github.com/Ruraam/B-Morph` as a public GPL-3.0 repository
  and pushed `main` without rewriting history.
- Ran GitHub Actions successfully: run
  [46990714991](https://github.com/Ruraam/B-Morph/actions/runs/46990714991)
  passed on commit `806d47f2e2f9817531cbfea6e9fd93d453a1fc6a`.
- Ran the instrumented UI suite on Android 12/API 31: 2 tests, 0 failures.
- Completed dependency verification metadata with a fresh Gradle cache so a
  clean CI checkout verifies all BOM/POM metadata.

### Phase 1 (closed)

- Aligned roadmap and permanent rules: B-Icon Engine remains Phase 3,
  commercialization is Phase 10 (`83f6ae8`).
- Added pure-Kotlin app catalog domain: `AppKey`/`AppEntry` identity by
  component + user profile, stable accent/case-insensitive ordering, dedup,
  and incremental per-package/profile merge (`4a44724`).
- Added Android launcher data foundation: `LauncherAppsSource`,
  `AndroidLauncherAppsSource` (public `LauncherApps` + profile broadcasts),
  `LauncherAppsRepository` (load/query/launch/icon mapping), bounded icon cache,
  and `HomeRoleController` (`cc32f52`).
- Added HOME integration and minimal launcher UI: HOME/DEFAULT/LAUNCHER intent
  filters, `singleTask` activity, `RoleManager` status/request flow, on-resume
  role refresh, home-settings fallback, home/drawer Compose UI, loading/empty/
  error states, dynamic Material 3 colors, async icon loading, package/profile
  icon-cache invalidation, and launch error messaging (`ee8908d`).
- JVM tests added for catalog/repository; Phase 0 diagnostic instrumented test
  replaced by Phase 1 launcher instrumented tests. The final Phase 1 suites ran
  on API 31 and API 37 with 6 tests, 0 failures on each.

## In progress

- Phase 2 — Home Workspace and Navigation Foundation: workspace domain,
  SQLite persistence, home/drawer/dock UI, shortcut management, settings,
  icon-engine contracts, performance baseline, and API 31/API 37 validation.
- Phase 2 branch: `feature/phase2-workspace` from `main` after the Phase 1
  closure docs commit.

## Remaining work

- Complete the Phase 2 lots and record real test/CI evidence.
- Keep Phase 1 tests green and preserve the package-visibility regression test.
- Physical Samsung Galaxy S24+ validation of the Phase 2 debug APK is pending
  unless the owner explicitly reports it.
- Phase 3+ remains unauthorized.

## Files created or modified

- Phase 0 baseline: see git history through `4a3c089` (foundation, docs, CI,
  quality gates).
- Phase 1 docs/rules: `AGENTS.md`, `docs/ROADMAP.md`,
  `docs/MONETIZATION.md`, `docs/ICON-PACK-SPEC.md`, `docs/HANDOFF.md`.
- Phase 1 core: `app/src/main/java/com/ruraam/bmorph/core/AppEntry.kt`,
  `app/src/main/java/com/ruraam/bmorph/core/AppCatalog.kt`,
  `app/src/main/java/com/ruraam/bmorph/core/AppIdentity.kt`,
  `app/src/test/java/com/ruraam/bmorph/core/AppCatalogTest.kt`,
  `app/src/test/java/com/ruraam/bmorph/core/AppIdentityTest.kt`.
- Phase 1 app data layer: `app/src/main/java/com/ruraam/bmorph/apps/*`,
  `app/src/main/java/com/ruraam/bmorph/home/HomeRoleController.kt`,
  `app/src/test/java/com/ruraam/bmorph/apps/LauncherAppsRepositoryTest.kt`.
- Phase 1 UI/integration: `app/src/main/AndroidManifest.xml`,
  `app/src/main/java/com/ruraam/bmorph/MainActivity.kt`,
  `app/src/main/java/com/ruraam/bmorph/ui/LauncherViewModel.kt`,
  `app/src/main/java/com/ruraam/bmorph/ui/LauncherScreen.kt`,
  `app/src/main/res/values/strings.xml`,
  `app/src/androidTest/java/com/ruraam/bmorph/MainActivityTest.kt`,
  `app/src/androidTest/java/com/ruraam/bmorph/LauncherAppsVisibilityTest.kt`,
  `docs/THREAT-MODEL.md`.

## Real build and test results

Phase 0 closure evidence (2026-12-02) remains valid and is recorded in
[`TEST-MATRIX.md`](TEST-MATRIX.md) and git history.

| Command | Result |
|---|---|
| Phase 0 `./gradlew qualityCheck` | Pass (see TEST-MATRIX) |
| Phase 0 `verifyConnectedTests` API 37 / API 31 | Pass; 2 tests, 0 failures each |
| Phase 0 GitHub Actions 46990714991 | Success on `806d47f` |

Phase 1 batch evidence (2026-12-03, local):

| Command | Result |
|---|---|
| `./gradlew --no-daemon testDebugUnitTest detekt ktlintCheck` (after `4a44724`) | Pass; 16 unit tests, 0 failures |
| `./gradlew --no-daemon testDebugUnitTest detekt ktlintCheck` (after `cc32f52`) | Pass; BUILD SUCCESSFUL |
| `./gradlew --no-daemon qualityCheck` (Phase 1, 2026-12-03) | Pass; 0 errors, 2 known lint warnings |
| `ANDROID_SERIAL=emulator-5554 ./gradlew --no-daemon verifyConnectedTests` (API 31) | Pass; 5 tests, 0 failures, 0 errors, 0 skipped |
| `ANDROID_SERIAL=emulator-5554 ./gradlew --no-daemon verifyConnectedTests` (API 37) | Pass; 5 tests, 0 failures, 0 errors, 0 skipped (first attempt had transient adb install failure; rerun passed) |
| GitHub Actions PR run [47011970473](https://github.com/Ruraam/B-Morph/actions/runs/47011970473) | Success on `61f24f1` |

Phase 1 closure batch evidence (2026-12-04, local):

| Command / validation | Result |
|---|---|
| `./gradlew --no-daemon qualityCheck` (after `<queries>` fix) | Pass; 0 errors, 2 known lint warnings |
| `ANDROID_SERIAL=emulator-5554 ./gradlew --no-daemon verifyConnectedTests` (API 31) | Pass; 6 tests, 0 failures, 0 errors, 0 skipped |
| `ANDROID_SERIAL=emulator-5554 ./gradlew --no-daemon verifyConnectedTests` (API 37) | Pass; 6 tests, 0 failures, 0 errors, 0 skipped |
| API 31 manual ADB/UiAutomator closure validation | Pass; role grant/default/refuse/revoke, HOME return, 20-app catalog, fixture launch, fixture uninstall/reinstall refresh, rotation, no crash |
| API 37 manual ADB/UiAutomator closure validation | Pass after retries; 22-app catalog, fixture launch, HOME return, fixture uninstall/reinstall refresh, role grant/refuse/revoke, rotation, no crash |
| GitHub Actions run [47385587127](https://github.com/Ruraam/B-Morph/actions/runs/47385587127) | Success on `182df3f` |
| Debug APK | `app/build/outputs/apk/debug/app-debug.apk`, 33 MB, SHA-256 `92b651e9811862260997cfaf91c5b37e62ceb486fde0a8145f31d4584d169cc4` |

## Reproduction commands

```bash
cd /path/to/B-Morph

./gradlew --version
./gradlew assembleDebug assembleRelease testDebugUnitTest lintDebug
./gradlew detekt ktlintCheck
./gradlew verifySbomLicenses
./gradlew qualityCheck
./gradlew verifyConnectedTests   # requires a booted device/emulator
```

Exact SDK packages and troubleshooting are in [`BUILD.md`](BUILD.md).

## Git state

- Branch: `feature/phase2-workspace` from `main`.
- Remote: `origin` = `https://github.com/Ruraam/B-Morph.git`.
- Phase 0 reference: `4a3c089` (`docs: close Phase 0 with CI and Android 12 results`).
- Phase 1 commits: `83f6ae8`, `4a44724`, `cc32f52`, `ee8908d`, `db655ba`,
  `9ae0142`, `61f24f1`, `3ef4666`, `182df3f` (package-visibility fix),
  `3f8de5f` (closure docs), `8cc5a91` (final handoff), merged by `91b2c68`.
- PR: [#1](https://github.com/Ruraam/B-Morph/pull/1) (merged with a merge
  commit; no squash, no rebase).
- Working tree: Phase 1 closure docs committed on `main`, then Phase 2 work on
  `feature/phase2-workspace`.
- No push, force-push, or history rewrite was performed on `main`; feature
  branches are pushed normally.
- `local.properties` is intentionally untracked.
- `assets/b-morph-banniere-animee.svg` is existing owner-provided artwork and is
  not part of the launcher code path.

## Problems encountered and fixes

- Compose 1.13.1 rejected compileSdk 37.0: installed `platforms;android-37.1`
  and set `compileSdkMinor = 1`.
- CycloneDX extension API differed in AGP 9 Kotlin DSL: used the
  `cyclonedxDirectBom` task and typed `CyclonedxDirectTask` configuration.
- ktlint CLI variant ambiguity: requested the `shadowed` variant explicitly.
- Detekt YAML contained CLI-only properties: removed them and passed the CLI
  flag.
- Configuration cache rejected script captures in `doFirst`: removed the
  directory-creation lambda and declared outputs.
- `mipmap-anydpi` (without `-v26`) broke resource merging: reverted to
  `mipmap-anydpi-v26`; `mipmap-anydpi-v31` still triggered the same lint
  warning, so the warning is documented rather than suppressed.
- Backup/obsolete SDK lint warnings: added data-extraction rules and removed a
  redundant SDK check.
- CI `setup-android` tried to install the removed `tools` SDK package: set
  `packages: platform-tools` and kept explicit platform/build-tools installs.
- CI dependency verification missed 16 BOM/POM metadata files: regenerated the
  metadata with a fresh `GRADLE_USER_HOME`; no dependency version changed.
- API 31+ package visibility limited B-Morph's catalog to 2 apps instead of 20.
  Added the documented LAUNCHER `<queries>` intent and a connected regression
  test; no `QUERY_ALL_PACKAGES` permission added.
- API 37 manual orchestration hit emulator System UI ANRs and role/dump timing
  races. Failed items were re-run manually and passed; only final re-runs are
  counted.

## Blockers, risks, and technical debt

- Phase 1 closure validation is complete; the code fix `182df3f` and closure
  docs `3f8de5f` are CI-green, and the PR is open without merge. Phase 2+
  remains unauthorized.
- `AndroidLauncherAppsSource` uses public `LauncherApps`/profile broadcasts;
  real device/profile behavior (work profile, private space, suspended apps)
  is deferred to the phases that own those features.
- Physical Samsung Galaxy S24+ validation is pending on the provided debug APK.
- Icon cache is memory-only and bounded; no disk cache and no icon-pack support
  (icon packs remain Phase 3).
- Instrumented test coverage is minimal/smoke-level for role/catalog/launch; it
  does not cover package install/remove events, work profile, or OEM variants.
- Instrumented tests need a working emulator/device. `verifyConnectedTests`
  guards against zero-test false positives.
- GitHub Actions emits non-fatal Node.js 20 deprecation notices for pinned
  action versions; upgrading actions is a separate deliberate change.
- Kotlin 2.5.0 + Compose 1.13.1 is proven by build, but keep the fallback in
  `adr/0001-toolchain.md` in mind if a future upgrade breaks.
- Release APK is unsigned until release engineering is authorized.
- `mipmap-anydpi-v26` and Gradle-version lint warnings are intentional and
  documented.
- No physical-device, API 32–36, tablet, foldable, or OEM testing yet.
- No performance or startup claims yet.
- The commercial model is documented only; no Billing dependency or entitlement
  code exists.

## Next precise action

1. Address any PR #1 review/CI feedback if it appears.
2. Do not merge PR #1 and do not start Phase 2 without explicit authorization.
3. If Phase 2 is authorized, begin with the Phase 2 gate in `docs/ROADMAP.md`
   and update docs/HANDOFF before coding.

## Remaining validation criteria (Phase 1)

- B-Morph can be selected as default HOME launcher via `RoleManager`; HOME
  returns to B-Morph; refusal/fallback behavior is safe.
- Installed launchable apps are discovered via `LauncherApps` and displayed with
  stable ordering and profile-aware identity.
- Launch handles removed/unavailable/SecurityException cases without crash.
- Catalog reacts to package/profile changes incrementally.
- Phase 0 tests remain valid; new unit/instrumented tests pass on API 31 and 37.
- `./gradlew --no-daemon qualityCheck` passes; APKs build; remote CI is green.
- `docs/HANDOFF.md`, `docs/TEST-MATRIX.md`, and threat model reflect reality.
