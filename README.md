<div align="center">

<img src="assets/b-morph-banniere-animee.svg" alt="debup" width="560">

</div>

B-Morph is an independent Android launcher project by **Ruraam Technologies**.
It is licensed under **GPL-3.0-only**.

> **Status: Phase 1 closed; Phase 2 (home workspace) in progress.** B-Morph is
> now a usable launcher core: it can hold the HOME role, discover and launch
> installed apps through public Android APIs, and show a home screen and app
> drawer. Phase 2 adds a persistent multi-page workspace, dock, movable
> shortcuts, settings, and icon-engine contracts. It is not a final product.

## What exists today

- A Compose launcher with application ID `com.ruraam.bmorph` and `minSdk = 31`.
- HOME role request/status flow and HOME/LAUNCHER entry points.
- A profile-aware `LauncherApps` catalog with stable component + profile
  identity, incremental package refresh, safe launch errors, and a bounded
  native-icon cache.
- The documented LAUNCHER `<queries>` declaration; no `QUERY_ALL_PACKAGES`.
- A minimal home screen and app drawer with loading/empty/error states,
  dynamic Material 3 colors, and basic accessibility.
- Pure-Kotlin identity, catalog, and search-normalization logic with JVM tests.
- Debug and unsigned release builds, R8 shrinking for release, lint, Detekt,
  ktlint, CycloneDX SBOM generation, dependency verification, and a
  dependency-license allowlist check.
- Upstream research, architecture notes, ADRs, a threat model, and phase
  roadmaps.

## What is deliberately absent or still in progress

- Phase 2 workspace persistence, multi-page home, dock, drag-and-drop, and
  settings are being implemented; do not treat them as complete until the
  Phase 2 test matrix says so.
- No icon-pack engine, widgets, app search, theme engine, or B-Icon Studio.
- No network permission, analytics, ads, accounts, trackers, or Play Services
  requirement.
- No Billing, subscription, trial, or purchase UI.
- No root, Shizuku, hidden APIs, dynamic code loading, or executable downloads.
- No copied upstream launcher code. See
  [`docs/UPSTREAM-AUDIT.md`](docs/UPSTREAM-AUDIT.md) and
  [`docs/LICENSE-MATRIX.md`](docs/LICENSE-MATRIX.md).

## Requirements

- JDK 17 (the verified build used OpenJDK 17.0.21.1).
- Android SDK with platform **API 37.1** and Build Tools **36.0.0**.
- Gradle is supplied by the checked-in wrapper; do not install a separate
  Gradle distribution.

`local.properties` is machine-specific and must not be committed. Point it at
your SDK, for example:

```properties
sdk.dir=/home/you/Android/Sdk
```

## Build and test

```bash
cd /path/to/B-Morph

./gradlew --version
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew assembleRelease
./gradlew lintDebug
./gradlew detekt ktlintCheck
./gradlew verifySbomLicenses
./gradlew qualityCheck
```

Instrumented tests require a booted device or emulator. `verifyConnectedTests`
runs them and fails if the device install failed without executing any test:

```bash
./gradlew verifyConnectedTests
```

The release APK is intentionally **unsigned** until release engineering is
authorized. Never commit signing keys or keystores.

## Documentation

- [`docs/HANDOFF.md`](docs/HANDOFF.md) — operational state for the next
  developer or model.
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — current and planned
  boundaries.
- [`docs/ROADMAP.md`](docs/ROADMAP.md) — phase gates and Phase 1 scope.
- [`docs/BUILD.md`](docs/BUILD.md) — exact toolchain and build troubleshooting.
- [`docs/TEST-MATRIX.md`](docs/TEST-MATRIX.md) — commands, results, and
  limitations.
- [`docs/UPSTREAM-AUDIT.md`](docs/UPSTREAM-AUDIT.md) — audited projects and
  exact commits.
- [`docs/LICENSE-MATRIX.md`](docs/LICENSE-MATRIX.md) — license compatibility and
  reuse decisions.
- [`docs/ICON-PACK-SPEC.md`](docs/ICON-PACK-SPEC.md) — Phase 1 icon-pack design.
- [`docs/COMPATIBILITY.md`](docs/COMPATIBILITY.md) — verified and unverified
  environments.
- [`docs/THREAT-MODEL.md`](docs/THREAT-MODEL.md) — assets, threats, and
  mitigations.
- [`docs/PERFORMANCE.md`](docs/PERFORMANCE.md) — measured facts and future
  budgets.
- [`docs/MONETIZATION.md`](docs/MONETIZATION.md) — future trial/one-time-purchase
  orientation, not implemented.
- [`AGENTS.md`](AGENTS.md) — permanent rules for contributors and coding
  agents.

## Contributing and security

Read [`CONTRIBUTING.md`](CONTRIBUTING.md) before changing code. Report
vulnerabilities as described in [`SECURITY.md`](SECURITY.md).

## License

B-Morph is free software: you can redistribute it and/or modify it under the
terms of the GNU General Public License as published by the Free Software
Foundation, version 3 of the License only. See [`LICENSE`](LICENSE).

B-Morph is distributed in the hope that it will be useful, but **without any
warranty**, without even the implied warranty of merchantability or fitness for
a particular purpose. See the GNU General Public License for details.
