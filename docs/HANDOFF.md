# B-Morph — Development Handoff

This is the short operational memory for any model or developer resuming work.
It is updated after every significant work batch. Detailed design lives in
[`ARCHITECTURE.md`](ARCHITECTURE.md), [`ROADMAP.md`](ROADMAP.md),
[`UPSTREAM-AUDIT.md`](UPSTREAM-AUDIT.md), and the ADRs under [`adr/`](adr/).
Do not duplicate those documents here.

## Current phase and batch

- **Phase 0 — Foundation only. Phase 1 is not authorized.**
- Batch: Phase 0 closure — repository published, remote CI passed, API 31 and
  API 37 instrumented tests passed, and the future commercial orientation was
  documented.
- No launcher role, HOME intent filter, app discovery, icon-pack loading, widget
  hosting, or launcher functionality is implemented or claimed.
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
- Work sequentially. Do not start Phase 1 without explicit authorization.

## Validated architecture decisions

- Single Android application module `:app` in Phase 0; add modules only when
  they contain real code.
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

## In progress

- None. Phase 0 is closed. The final documentation commit is the one containing
  this handoff; its CI run is reported in the closure report.

## Remaining work

- Start Phase 1 only after explicit authorization.
- Phase 3 commercial work only after explicit authorization and legal review.

## Files created or modified

- Root: `README.md`, `CONTRIBUTING.md`, `SECURITY.md`, `LICENSE`, `AGENTS.md`,
  `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`,
  `gradle/libs.versions.toml`, `gradlew`, `gradlew.bat`,
  `gradle/wrapper/*`, `gradle/verification-metadata.xml`, `.gitignore`,
  `.gitattributes`, `.editorconfig`.
- App: `app/build.gradle.kts`, `app/proguard-rules.pro`,
  `app/src/main/AndroidManifest.xml`,
  `app/src/main/java/com/ruraam/bmorph/**`,
  `app/src/main/res/**`, `app/src/test/**`, `app/src/androidTest/**`.
- Quality/CI: `config/detekt/detekt.yml`,
  `scripts/check-sbom-licenses.py`,
  `scripts/check-connected-test-results.py`, `.github/workflows/ci.yml`.
- Docs: `docs/HANDOFF.md`, `docs/ARCHITECTURE.md`, `docs/ROADMAP.md`,
  `docs/UPSTREAM-AUDIT.md`, `docs/LICENSE-MATRIX.md`,
  `docs/ICON-PACK-SPEC.md`, `docs/COMPATIBILITY.md`, `docs/THREAT-MODEL.md`,
  `docs/PERFORMANCE.md`, `docs/TEST-MATRIX.md`, `docs/BUILD.md`,
  `docs/MONETIZATION.md`, `docs/adr/0001-toolchain.md`,
  `docs/adr/0002-module-structure.md`,
  `docs/adr/0003-quality-gates.md`, `docs/adr/0004-phase0-ui.md`.

## Real build and test results

All commands were run from a local checkout on 2026-12-02.
Exact evidence is in [`TEST-MATRIX.md`](TEST-MATRIX.md).

| Command | Result |
|---|---|
| `./gradlew --version` | Gradle 9.6.0, JVM 17.0.21.1 |
| `./gradlew assembleDebug` | Pass; debug APK 32 MB |
| `./gradlew testDebugUnitTest assembleRelease` | Pass; 8 tests, 0 failures; release APK 2.0 MB unsigned |
| `./gradlew lintDebug` | Pass; 0 errors, 2 documented warnings |
| `./gradlew detekt ktlintCheck` | Pass |
| `./gradlew verifySbomLicenses` | Pass; 102/102 components allowlisted |
| `./gradlew clean qualityCheck assembleDebugAndroidTest` | Pass |
| `./gradlew qualityCheck` (final) | Pass; Detekt/ktlint reran after input declarations were added |
| `./gradlew verifyConnectedTests` (API 37) | Pass; 2 instrumented tests, 0 failures, 0 errors, 0 skipped |
| `./gradlew verifyConnectedTests` (API 31) | Pass; 2 instrumented tests, 0 failures, 0 errors, 0 skipped |
| Fresh-cache metadata regeneration + `qualityCheck` | Pass; 516 components / 954 artifacts recorded |
| GitHub Actions `CI` run 46990714991 | Success; `qualityCheck` passed on `806d47f` |

No result is reported as passing until the command completed successfully.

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

- Branch: `main`.
- Remote: `origin` = `https://github.com/Ruraam/B-Morph.git`.
- Phase 0 content commit: `1e4addf` (`chore: establish verified Phase 0 foundation`).
- CI-verified commit: `806d47f2e2f9817531cbfea6e9fd93d453a1fc6a`.
- Final documentation commit: see `git log -1`.
- No force-push and no history rewrite occurred.
- `local.properties` is intentionally untracked.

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

## Blockers, risks, and technical debt

- Instrumented tests need a working emulator/device. The API 37 emulator was
  slow to boot and one install attempt hit a transient offline state; the
  `verifyConnectedTests` guard prevents a zero-test run from being reported as a
  pass. API 31 and API 37 both pass.
- GitHub Actions emits non-fatal Node.js 20 deprecation notices for the pinned
  action versions. The run still succeeds; upgrading actions is a separate,
  deliberate change.
- Kotlin 2.5.0 + Compose 1.13.1 is proven by a real build, but the combination is
  newer than the upstream projects audited; keep the fallback in
  `adr/0001-toolchain.md` in mind if a future upgrade breaks.
- The release APK is unsigned; signing is a future release-engineering decision.
- The `mipmap-anydpi-v26` and Gradle-version lint warnings are intentional and
  documented.
- No physical-device, API 32–36, tablet, foldable, or OEM testing yet.
- No performance or startup claims yet.
- The commercial model is documented only; no Billing dependency or entitlement
  code exists.

## Next precise action

1. Do not start Phase 1 or Phase 3 without explicit authorization.
2. If Phase 1 is authorized, begin with the Phase 1 gate in
   [`ROADMAP.md`](ROADMAP.md) and update the threat model before adding the HOME
   role, app discovery, icon packs, or widgets.
3. If a new work batch starts, update this handoff first so the next model has
   current state.

## Remaining validation criteria

- Debug and unsigned release APKs build from a clean checkout. (CI did this.)
- Unit tests pass; instrumented tests pass on API 31 and API 37 (2 tests, 0
  failures on each).
- Lint, Detekt, ktlint, SBOM generation, and license allowlist checks pass.
- Dependency verification metadata verifies a fresh-cache build and the hosted
  CI build.
- CI workflow is syntactically valid and runs the same `qualityCheck` gate.
  (Run 46990714991 passed.)
- All required Phase 0 docs are present, accurate, and free of unverified claims.
- Git commits exist and are pushed; no force-push or history rewrite occurred.
