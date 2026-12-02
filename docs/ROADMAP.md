# Roadmap

## Phase 0 — Foundation (current)

Goal: a reproducible, tested, documented Android foundation that does not claim
to be a launcher.

- [x] Audit upstream launchers and icon-pack tooling at exact commits.
- [x] Record licenses and reuse constraints.
- [x] Pin a compatible JDK/Gradle/AGP/Kotlin/SDK toolchain and prove it with a
  real build.
- [x] Create the minimal `:app` module and package structure.
- [x] Implement pure-Kotlin identity and search-normalization helpers with JVM
  tests.
- [x] Implement a Compose Phase 0 screen and instrumented UI test.
- [x] Build debug and unsigned release APKs.
- [x] Run unit tests, lint, Detekt, ktlint, SBOM generation, and license checks.
- [x] Generate and verify Gradle dependency verification metadata.
- [x] Add a CI workflow that runs the same gates.
- [ ] Record a final instrumented-test result on a booted emulator (pending
  environment).
- [ ] Publish the repository and run CI remotely (requires authorization and a
  remote).

**Exit criteria:** all Phase 0 validation criteria in
[`HANDOFF.md`](HANDOFF.md) are satisfied or explicitly reported as
environment-limited; no launcher behavior is claimed.

## Phase 1 — First usable launcher (not authorized)

Phase 1 starts only after explicit authorization. Tentative scope, in order:

1. **Launcher role and HOME entry point.** Request the HOME role through
   `RoleManager`, handle refusal, and keep a safe non-launcher fallback.
2. **App discovery and launch.** Use `LauncherApps` with profile awareness;
   request only the minimum permissions; handle work profiles and user
   restrictions.
3. **Workspace and app list.** Pages, folders, drag-and-drop, persistence, and
   accessibility.
4. **Search.** Query normalization, ranking, and fast result updates.
5. **Icon packs and themed icons.** Parse `appfilter.xml` as untrusted input;
   support adaptive-icon monochrome fallback; cache safely.
6. **Widgets.** `AppWidgetHost` binding, configuration, resize, and cleanup.
7. **Settings and backup.** Export/import without secrets; document every
   permission and data flow.

Each item needs tests, a threat-model update, and a performance budget before it
is called complete.

## Phase 2 — Differentiation

Candidate work, not committed:

- Advanced customization (grid, dock, gestures) with accessible defaults.
- Icon-pack authoring helpers and validation tooling.
- Search providers and optional local integrations.
- Backup/restore and migration tooling.
- Localization and RTL hardening.
- Baseline profiles and startup optimization.
- Foldable and large-screen layouts.

## Non-goals

- Trackers, ads, accounts, or mandatory Play Services.
- Network access in Phase 0; any future network feature needs a threat-model
  update and explicit approval.
- Root, Shizuku, hidden APIs, or privileged system permissions.
- WebView-based core UI.
- Downloadable or executable code.
- Copying upstream launcher source or proprietary assets.

## Quality gates per phase

Every phase must keep the full `./gradlew qualityCheck` gate green, keep
dependency verification valid, update the SBOM/license check, and record real
evidence in [`TEST-MATRIX.md`](TEST-MATRIX.md). A phase is not complete because
code compiles; it is complete when the documented criteria are met.
