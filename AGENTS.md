# AGENTS.md — Permanent Development Rules

These rules apply to every model and human working on B-Morph. Read
[`docs/HANDOFF.md`](docs/HANDOFF.md) first, then the relevant document under `docs/`.

## Product constraints

- B-Morph is an independent Android launcher by Ruraam Technologies.
- Phase 2 is the home workspace and navigation foundation only. Do not implement
  Phase 3+ work (icon packs, widgets, search, themes, B-Icon Studio) without
  explicit authorization.
- B-Icon Engine is Phase 3. Commercialization is Phase 10, after launcher
  stabilization. Do not move either earlier.
- Application ID is `com.ruraam.bmorph`; `minSdk` is 31; license is GPL-3.0-only.
- Commercial direction: a free trial followed by a **one-time permanent unlock**.
  No subscription, ads, telemetry, or mandatory Ruraam account. Do not implement
  Billing, entitlement checks, trial gating, or purchase UI without explicit
  authorization. See [`docs/MONETIZATION.md`](docs/MONETIZATION.md).
- GPLv3 rights are non-negotiable. A purchase must not restrict the rights to
  run, study, modify, or redistribute the source. Keep the source-build path
  functional and do not add intrusive DRM or a mandatory proprietary server.
- Never add trackers, ads, accounts, mandatory Play Services, network access, root,
  Shizuku, hidden APIs, excessive permissions, WebView-based core UI, proprietary
  dependencies, or downloadable/executable code.

## Architecture conventions

- Keep the module graph minimal; add a module only when it contains real code.
- Use package-by-feature under `com.ruraam.bmorph`.
- Keep pure Kotlin logic free of Android imports where practical so it is unit-testable.
- Use Compose for UI. Introduce native views only with a documented justification.
- Persist workspace data through the `workspace` store abstraction with atomic
  transactions and explicit schema migrations. Do not add Room, DataStore, KSP,
  or another storage dependency without an ADR and dependency review.
- Prefer Android platform APIs (`LauncherApps`, `AppWidgetHost`, `RoleManager`) over
  privileged or hidden APIs.
- Do not copy source from Launcher3, Lawnchair, Kvaesitso, Fossify, or Lawnicons.
  Reimplement concepts only after checking [`docs/LICENSE-MATRIX.md`](docs/LICENSE-MATRIX.md).
- Keep entitlement and payment logic out of the launcher core, storage, and
  rendering engines. Use a provider-independent entitlement contract; isolate
  any Google Play Billing adapter behind it. Do not add Billing dependencies
  until Phase 10 is explicitly authorized.

## Security and privacy

- Request the minimum permission set; every permission needs a documented purpose.
- No network permission in Phase 2. Do not add one without a threat-model update.
- No secrets, signing keys, keystores, tokens, or `local.properties` in Git.
- Purchase tokens, receipts, and entitlement records are sensitive. Never log
  them or send them to telemetry. Do not add intrusive DRM, device
  fingerprinting, a remote kill switch, or a mandatory proprietary server.
- No dynamic code loading, reflection into hidden APIs, or executable downloads.
- Treat icon packs and other third-party resources as untrusted input.
- Report vulnerabilities according to [`SECURITY.md`](SECURITY.md).

## Quality and non-regression

- No invented tests, results, benchmarks, or compatibility claims.
- Every behavior change needs a real test at the appropriate level.
- Keep the build reproducible: pinned versions, Gradle wrapper checksum, dependency
  verification metadata.
- Release builds stay unsigned until release engineering is authorized; never
  commit signing material.
- Fix root causes; do not add lint/test baselines to hide failures.
- Do not weaken quality gates to make a build pass.

## Git and change management

- Do not push, force-push, rewrite history, or delete user work without explicit
  authorization.
- Keep commits focused and explain the verified evidence in the message.
- Update [`docs/HANDOFF.md`](docs/HANDOFF.md) after every significant work batch.
- Update [`docs/TEST-MATRIX.md`](docs/TEST-MATRIX.md) with exact commands, results, and
  limitations.

## Validation commands

```bash
cd /path/to/B-Morph

./gradlew --version
./gradlew assembleDebug assembleRelease testDebugUnitTest lintDebug
./gradlew detekt ktlintCheck
./gradlew verifySbomLicenses
./gradlew verifyConnectedTests   # requires a booted device/emulator
```

The complete gate is `./gradlew qualityCheck`. A change is not complete until the
relevant commands have been run and their real outcomes recorded.
