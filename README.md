<div align="center">

<img src="https://raw.githubusercontent.com/Ruraam/B-Morph/03f3f869a124e4de227533f936aa4977a07193d1/assets/b-morph-banniere-animee.svg" alt="debup" width="560">

</div>

B-Morph is an independent Android launcher project by **Ruraam Technologies**.
It is licensed under **GPL-3.0-only**.

> **Phase 0 status: foundation only.** B-Morph is not yet a usable launcher.
> It does not request the HOME role, does not appear as a HOME app, does not
> discover installed apps, and does not load icon packs. The current APK is a
> development shell used to prove the toolchain, architecture, tests, and
> quality gates.

## What exists today

- A minimal Compose application with application ID `com.ruraam.bmorph` and
  `minSdk = 31`.
- Pure-Kotlin identity constants and locale-independent search text
  normalization, covered by JVM unit tests.
- A Compose diagnostic screen and an instrumented UI test.
- Debug and unsigned release builds, R8 shrinking for release, lint, Detekt,
  ktlint, CycloneDX SBOM generation, and a dependency-license allowlist check.
- Gradle dependency verification metadata and a Gradle wrapper checksum.
- Upstream research, architecture notes, ADRs, a threat model, and a Phase 1
  roadmap.

## What is deliberately absent

- No HOME intent filter, role request, or default-launcher behavior.
- No app discovery, workspace, search over installed apps, widgets, profiles,
  icon packs, or launcher settings.
- No network permission, analytics, ads, accounts, trackers, or Play Services
  requirement.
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

The release APK is intentionally **unsigned** in Phase 0. Never commit signing
keys or keystores.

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
