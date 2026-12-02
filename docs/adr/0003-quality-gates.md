# ADR 0003 — Quality Gates and Dependency Integrity

- **Status:** Accepted
- **Date:** 2026-12-02
- **Deciders:** B-Morph maintainers

## Context

Phase 0 must be reproducible and must not hide failures behind baselines or
disabled checks. The project needs lint, static analysis, formatting, unit
tests, an SBOM, license checks, and dependency verification that work on the
pinned Gradle/AGP/Kotlin baseline.

## Decision

- Run Android lint with `abortOnError = true`; do not add a lint baseline.
- Run Detekt and ktlint as CLI `JavaExec` tasks from the root build, using
  pinned CLI versions.
- Generate a CycloneDX SBOM from `releaseRuntimeClasspath` and check every
  component against an explicit license allowlist.
- Commit Gradle dependency verification metadata with SHA-256 checksums.
- Provide a single `qualityCheck` task that runs the local gate.
- Run the same Gradle tasks in CI; CI fails on any real task failure.
- Keep instrumented tests separate because they require a device.

## Rationale

- CLI Detekt/ktlint avoids plugin compatibility risk with Gradle 9 and keeps the
  tool versions in the version catalog.
- The license allowlist makes dependency licensing an explicit, reviewable
  policy instead of an assumption.
- Dependency verification detects substituted or tampered artifacts.
- A single gate reduces the chance that a contributor runs only a subset of the
  checks.

## Alternatives considered

1. **Detekt/ktlint Gradle plugins.** Convenient, but adds plugin/Gradle
   compatibility risk and more configuration surface. The CLI approach was
   proven with the pinned versions.
2. **Lint/test baselines.** Rejected: they hide failures and violate the
   project rules.
3. **No SBOM/license check.** Rejected: license and supply-chain review are
   explicit Phase 0 requirements.
4. **Run instrumented tests in hosted CI.** Deferred: hosted Linux runners do
   not provide reliable nested KVM, and emulator support for API 37 is not
   proven. CI compiles the instrumented tests; device execution is documented
   as a local requirement.

## Consequences

- Adding a dependency requires regenerating and reviewing
  `gradle/verification-metadata.xml`.
- A new license requires an explicit allowlist decision and a matrix update.
- Detekt/ktlint task configuration must remain configuration-cache compatible;
  avoid capturing `project` or script objects in execution lambdas.
- CI must install the exact SDK packages and use the checked-in wrapper.
