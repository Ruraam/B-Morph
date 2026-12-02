# Architecture

## Phase 0 scope

Phase 0 proves the build, the package structure, and the quality gates. It is
**not** a launcher implementation. There is no HOME role request, no HOME
intent filter, no app discovery, no icon-pack loading, and no widget host.

## Module graph

```text
B-Morph
└── :app        Android application, Compose UI, pure-Kotlin core helpers
```

A single module is intentional. The module graph grows only when a new module
contains real code with a clear boundary. Speculative empty modules are not
added. See [`adr/0002-module-structure.md`](adr/0002-module-structure.md).

## Package layout

```text
com.ruraam.bmorph
├── MainActivity.kt              Android entry point
├── core/
│   ├── AppIdentity.kt           Pure-Kotlin identity constants
│   └── SearchText.kt            Pure-Kotlin normalization and matching
└── ui/
    ├── Phase0Screen.kt          Compose diagnostic screen
    └── theme/
        └── BMorphTheme.kt       Material 3 theme and dynamic color
```

The intended direction is `ui -> core` and `MainActivity -> ui/core`. The
`core` package must not import Android classes. That keeps domain logic
unit-testable on the JVM and prevents accidental coupling to framework APIs.

## Runtime behavior today

1. `MainActivity` enables edge-to-edge drawing and sets the Compose content.
2. `BMorphTheme` selects dynamic light/dark colors when available, with static
   fallbacks.
3. `Phase0Screen` renders status text and a search-normalization diagnostic.
4. `SearchText.normalize` performs Unicode NFD decomposition, removes combining
   marks, lowercases with `Locale.ROOT`, trims, and collapses whitespace.
5. `SearchText.matches` requires every query token to be contained in the
   normalized label; an empty query matches everything.

There is no persistence, no background work, no network, and no IPC beyond the
standard launcher activity entry point.

## Build architecture

- Gradle Kotlin DSL with a version catalog at `gradle/libs.versions.toml`.
- AGP built-in Kotlin. `org.jetbrains.kotlin.android` is intentionally **not**
  applied; the Compose compiler plugin declares the Kotlin version and aligns
  KGP. See [`adr/0001-toolchain.md`](adr/0001-toolchain.md).
- Debug builds use the standard debug signing key. Release builds are
  intentionally unsigned and use R8/resource shrinking.
- Dependency verification is enforced by `gradle/verification-metadata.xml`.
- The release SBOM is generated with CycloneDX and checked against a license
  allowlist by `scripts/check-sbom-licenses.py`.

## Planned Phase 1 boundaries

These are design boundaries, not implemented features. They require explicit
authorization before code is added.

| Boundary | Responsibility | Preferred platform API |
|---|---|---|
| `launcher` | HOME role, lifecycle, default-launcher state | `RoleManager`, explicit intents |
| `apps` | Installed-app queries and profile handling | `LauncherApps`, `UserManager` |
| `icons` | Icon-pack discovery, parsing, caching, themed fallback | `PackageManager`, `Resources` |
| `widgets` | Widget host and binding | `AppWidgetHost`, `AppWidgetManager` |
| `search` | Query normalization, ranking, result presentation | Pure Kotlin plus app repository |
| `workspace` | Pages, items, folders, persistence | Room or DataStore, no hidden APIs |
| `settings` | User preferences and backup policy | DataStore, AndroidX |

Rules for these boundaries:

- No hidden or privileged APIs.
- No broad permissions unless the threat model documents the purpose and the
  user benefit.
- Icon packs and widgets are untrusted input.
- Work/profile data must remain separated and must respect user restrictions.
- Feature packages stay under `com.ruraam.bmorph`; modules are split only when
  the code justifies it.

## Testing strategy

- JVM unit tests cover pure logic (`core`).
- Compose instrumented tests cover the activity and UI wiring.
- Future repository/parser code gets fakes and table-driven tests.
- Performance work uses Macrobenchmark and Perfetto; no performance claim is
  made until measured.

## Security architecture

Phase 0 requests no permissions and has no network access. The only exported
component is the launcher activity with `MAIN`/`LAUNCHER` filters. Backup is
disabled and data-extraction rules exclude app data. See
[`THREAT-MODEL.md`](THREAT-MODEL.md).

## Decision records

- [`adr/0001-toolchain.md`](adr/0001-toolchain.md)
- [`adr/0002-module-structure.md`](adr/0002-module-structure.md)
- [`adr/0003-quality-gates.md`](adr/0003-quality-gates.md)
- [`adr/0004-phase0-ui.md`](adr/0004-phase0-ui.md)
