# ADR 0004 — Phase 0 UI Scope

- **Status:** Accepted
- **Date:** 2026-12-02
- **Deciders:** B-Morph maintainers

## Context

Phase 0 must prove the Compose stack and provide something testable without
pretending to be a launcher. Adding a HOME role, app discovery, or a workspace
would cross the Phase 1 boundary and create expectations the project cannot yet
meet.

## Decision

Ship a single Compose screen that:

- identifies the app and its Phase 0 status;
- states that the launcher role is not requested and no network permission is
  present;
- demonstrates the pure-Kotlin search normalization with an editable sample
  label;
- exposes stable test tags for an instrumented UI test.

Do not add:

- a HOME intent filter or role request;
- app discovery or a workspace;
- icon-pack loading;
- widget hosting;
- settings or persistence;
- network access.

## Rationale

- It exercises the real Compose/Activity/theme stack and produces meaningful
  instrumented tests.
- It makes the project's non-launcher status visible to anyone who installs the
  debug APK.
- It keeps Phase 0 honest and avoids a throwaway prototype that looks like a
  product.

## Alternatives considered

1. **Empty “Hello World” activity.** Rejected: it would not exercise the
   theme, state, or test infrastructure meaningfully.
2. **A full launcher prototype.** Rejected: it would violate the Phase 0 scope
   and require permissions, app discovery, and a HOME role.
3. **No UI, tests only.** Rejected: Compose and activity wiring need a real
   integration test.

## Consequences

- The screen is a diagnostic, not a product surface. Its strings say so.
- Phase 1 will replace it with a real launcher surface and update the tests.
- The screen must not be described as launcher functionality in release notes or
  documentation.
