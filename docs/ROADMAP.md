# Roadmap

## Phase 0 — Foundation (closed)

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
- [x] Record final instrumented-test results on booted API 31 and API 37
  emulators (2 tests, 0 failures on each).
- [x] Publish the repository and run CI remotely: GitHub Actions run
  [46990714991](https://github.com/Ruraam/B-Morph/actions/runs/46990714991)
  passed on commit `806d47f`.

**Exit criteria:** all Phase 0 validation criteria in
[`HANDOFF.md`](HANDOFF.md) are satisfied or explicitly reported as
environment-limited; no launcher behavior is claimed.

## Phase 1 — Launcher Core and Android Integration (closed 2026-12-04)

Goal: a first launcher that can be selected as Android's default home app,
discovers the real launchable applications through public APIs, launches them
safely, and provides a minimal usable home screen and app drawer.

Scope, in order:

1. **HOME integration.** Declare the HOME activity, use
   `RoleManager.ROLE_HOME` for the explicit default-launcher request, handle
   refusal, and keep a safe non-launcher fallback.
2. **App catalog.** Use `LauncherApps` with profile awareness. Identity is the
   component plus user profile. Handle labels, original icons, stable
   alphabetical ordering, multiple activities per package, enabled/suspended/
   unavailable apps, incremental refresh, and errors. No `QUERY_ALL_PACKAGES`
   unless a documented technical need appears.
3. **Launching.** Launch through public `LauncherApps` APIs with the correct
   user profile. Handle removed packages, security errors, and unavailable
   activities without crashing.
4. **Minimal interface.** Replace the Phase 0 diagnostic with a home screen,
   app drawer, icon grid, labels, smooth scrolling, home/drawer navigation,
   loading/error/empty states, light/dark themes, dynamic Material You colors,
   and basic accessibility. This is a functional foundation, not the final
   B-Morph design.
5. **Robustness.** Asynchronous catalog loading, no expensive disk work on the
   main thread, a bounded native-icon cache, correct coroutine cancellation,
   incremental updates, callback registration/unregistration, activity
   recreation, and no known leaks. No speculative optimization.

Phase 1 does **not** include the persistent workspace, folders, advanced
customization, the universal icon-pack engine, widgets, B-Search, B-Theme
Engine, B-Icon Studio, or any commercial feature. Those are later phases and
must not be started implicitly.

**Exit criteria:** B-Morph can be selected as the default launcher; HOME returns
to it; installed apps are discovered, displayed, and launched; the catalog reacts
to package changes; errors do not crash the launcher; Phase 0 tests and gates
remain valid; new tests pass on API 31 and API 37; remote CI is green; and
remaining limitations are documented.

**Closure evidence:** the local API 31/API 37 runs and the package-visibility
fix are recorded in [`TEST-MATRIX.md`](TEST-MATRIX.md). The project owner
reported a successful physical Samsung Galaxy S24+ validation (install, HOME
role, gesture HOME, drawer return, reboot persistence, Quickstep operation, and
switching to/from Lawnchair). Those physical results are owner-reported, not
independently executed by the development agent. PR
[#1](https://github.com/Ruraam/B-Morph/pull/1) was merged with a merge commit
after the final CI run passed.

## Phase 2 — Home Workspace and Navigation Foundation (authorized, in progress)

Goal: make B-Morph a usable launcher with a home workspace independent from the
app drawer, persistent configuration, configurable grid/dock, movable shortcuts,
and architecture ready for the future icon engine.

Scope, in order:

1. **Workspace architecture.** Android wallpaper, configurable grid, multiple
   horizontal pages, bottom dock, page indicator, correct system insets, and
   compatibility with gesture and three-button navigation. Separate home
   workspace, app drawer, dock, navigation, workspace state, and persistence.
2. **Navigation.** Vertical swipe opens the drawer; Android Back closes the
   drawer and returns to the workspace; HOME returns to the workspace or closes
   the drawer; horizontal page navigation; coherent activity recreation. Do not
   intercept reserved system gestures and do not use privileged or accessibility
   services to bypass Android limitations.
3. **Shortcuts.** Long-press an app in the drawer to add it to the workspace;
   move shortcuts within the grid and between pages; add/remove dock shortcuts;
   remove a workspace shortcut without uninstalling the app; detect cell
   collisions; handle uninstalled apps and catalog updates without losing the
   saved layout.
4. **Persistence.** Store pages, positions, app identities, dock contents, grid
   dimensions, display preferences, and schema version. Use atomic transactions,
   explicit migrations, off-main-thread I/O, no silent configuration loss, and
   recovery after process death or reboot. Invalid or incomplete data must not be
   silently destroyed.
5. **Settings.** Rows/columns, icon size, labels, dock enablement and slot count,
   page indicator, system wallpaper picker, and B-Morph/license information.
   Apply changes live where possible. Grid changes must preserve existing
   shortcuts or reposition them deterministically without silent loss.
6. **Icon-engine preparation.** Define the contracts for native, adaptive,
   monochrome, themed, and future icon-pack sources; keep the native
   implementation; provide cache invalidation on package/theme changes. Do not
   implement the full icon-pack parser in Phase 2.
7. **Performance baseline.** Measure cold/warm start, HOME return, drawer opening,
   scrolling, memory, icon loading, recomposition behavior, and a large catalog.
   Document the measurement conditions and emulator limitations. Do not claim
   unmeasured performance.

Phase 2 does **not** include Billing, subscriptions or trials, a theme store, a
full icon-pack engine, forced Material You generation, widgets, app folders,
privileged Quickstep integration, root/Shizuku/ADB requirements, or cloud sync.

**Exit criteria:** the workspace is functional and independent from the drawer;
navigation is coherent; shortcuts are movable; the dock works; configuration
survives a reboot; grid changes do not destroy shortcuts; settings work; Phase 1
tests remain green; Phase 2 tests pass on API 31 and API 37; CI is green;
limitations are documented; and physical validation is completed or explicitly
declared pending.

## Phase 3 — B-Icon Engine (not authorized)

Goal: a universal, safe icon-pack engine. This phase remains the home of
icon-pack support; it is not part of Phase 1.

Tentative scope:

- Parse `appfilter.xml` and related metadata as untrusted input.
- Support adaptive icons, monochrome/themed fallback, and per-app overrides.
- Bounded caches, package-change invalidation, and cancellation.
- Parser fuzz/property tests, size limits, and a large-pack performance test.
- See [`ICON-PACK-SPEC.md`](ICON-PACK-SPEC.md).

## Phase 4 — Widgets (not authorized)

Tentative scope: `AppWidgetHost` binding, configuration, resize, cleanup, and
provider/profile validation.

## Phase 5 — B-Search (not authorized)

Tentative scope: local app search, query normalization, ranking, fast result
updates, and optional local providers. No network by default.

## Phase 6 — B-Theme Engine and Interface Variants (not authorized)

Tentative scope: the complete Glass, Minimal, and Desktop interfaces, shared
design tokens, and accessible theming. Phase 2 only provides a functional
Material 3 foundation.

## Phase 7 — B-Icon Studio (not authorized)

Tentative scope: icon-pack authoring, validation, preview, and export tooling.

## Phase 8 — Performance, Accessibility, and Large Screens (not authorized)

Tentative scope: baseline profiles, startup and frame budgets, foldable/tablet
layouts, RTL and localization hardening, and measured improvements.

## Phase 9 — Stabilization and Release Candidate (not authorized)

Tentative scope: migration testing, release engineering, signing policy,
compatibility matrix completion, and final security/privacy review.

## Phase 10 — Commercialization (not authorized, after launcher stabilization)

Goal: a one-time purchase with a free trial, without compromising GPLv3 rights
or the launcher's offline behavior. See [`MONETIZATION.md`](MONETIZATION.md).

Tentative scope, in order:

1. **Entitlement contract.** Provider-independent state model and local
   entitlement store, isolated from launcher core, storage, and rendering.
2. **Trial lifecycle.** Start, expiry, restart behavior, clock handling, and
   data preservation.
3. **Minimal expired mode.** App launch and launcher switching remain possible;
   the user is never trapped or forced through a purchase screen.
4. **Google Play Billing adapter.** One-time product, acknowledgement, pending
   purchases, restore, refund/revocation, and offline cache. Added only after
   explicit authorization and a GPL/license review.
5. **Purchase UX.** Clear price, trial terms, restore path, and no dark
   patterns. Trial duration and price remain undecided until product approval.
6. **Verification and release.** Store sandbox tests, restore tests, offline
   tests, source-build checks, SBOM/license review, and a privacy review.

**Exit criteria:** a user can evaluate the product, buy once, restore, and keep
using the launcher offline; expiry never destroys data or blocks app launch or
launcher switching; the GPL source-build path remains intact; and no
subscription, ads, telemetry, mandatory account, or intrusive DRM exists.

Do not add a Billing dependency, payment SDK, entitlement code, or commercial
UI before Phase 10 is explicitly authorized.

## Non-goals

- Trackers, ads, accounts, or mandatory Play Services.
- Network access in Phase 1; any future network feature needs a threat-model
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
