# ADR 0002 — Single Module and Package-by-Feature

- **Status:** Accepted
- **Date:** 2026-12-02
- **Deciders:** B-Morph maintainers

## Context

B-Morph needs a structure that supports a launcher's eventual feature set
without creating speculative modules or a framework before there is code to put
in it. Phase 0 has only an activity, a small UI, and two pure-Kotlin helpers.

## Decision

- Use a single Android application module, `:app`, in Phase 0.
- Organize code by feature under `com.ruraam.bmorph`.
- Keep pure Kotlin logic in `core` with no Android imports.
- Add a module only when it contains real code with a clear boundary and a
  documented dependency direction.
- Keep UI code in `ui` and feature-specific packages as they appear.

## Rationale

- A single module keeps build times and configuration simple while the codebase
  is small.
- Package-by-feature avoids a premature layered architecture and makes future
  extraction into modules mechanical.
- A pure `core` boundary enables fast JVM tests and discourages hidden Android
  coupling.
- The upstream audit shows that large multi-module launchers carry significant
  complexity; B-Morph should earn that complexity incrementally.

## Alternatives considered

1. **Multi-module from day one (`core`, `data`, `ui`, `features`).** Rejected:
   empty modules add build overhead and enforce boundaries before there is
   evidence they are correct.
2. **Single flat package.** Rejected: it scales poorly and obscures the
   pure/Android boundary.
3. **Feature modules immediately.** Deferred until a feature has enough code and
   tests to justify isolation.

## Consequences

- Future modules must be introduced with an ADR or a documented rationale.
- Dependency direction must remain acyclic: `ui -> core`, app wiring -> both.
- Moving code into modules later is expected; package boundaries should make it
  straightforward.
