# Performance

## Current measurements

Phase 0 has **no runtime performance claims**. The only measured facts are build
outputs and test counts:

| Metric | Value | Environment |
|---|---|---|
| Debug APK size | 32 MB | `assembleDebug`, Compose debug tooling included |
| Release APK size | 2.0 MB | `assembleRelease`, R8 + resource shrinking, unsigned |
| JVM unit tests | 8 tests, 0 failures | `testDebugUnitTest` |
| Instrumented tests | see [`TEST-MATRIX.md`](TEST-MATRIX.md) | API 37 emulator |

APK sizes are observations from the verified build, not budgets. Build times are
machine-specific and are not used as performance evidence.

## Why no startup numbers yet

Phase 0 has no app discovery, icon loading, database, widget host, or workspace.
Measuring its startup would not predict Phase 1 behavior. Meaningful
measurements begin when those features exist and can be profiled with realistic
data.

## Proposed Phase 1 budgets

These are **targets to validate**, not achieved results:

| Area | Proposed target | Measurement |
|---|---|---|
| Cold start to first frame | ≤ 1000 ms on a mid-tier API 31 device | Macrobenchmark, `am start -W` |
| Warm start | ≤ 300 ms | Macrobenchmark |
| Search response (500 apps) | ≤ 100 ms from keystroke to results | Macrobenchmark + trace |
| Icon load (first screen) | no main-thread disk I/O; p95 ≤ 16 ms/frame | Perfetto, `dumpsys gfxinfo` |
| Workspace scroll | p95 frame time ≤ 16.7 ms at 60 Hz | `dumpsys gfxinfo`, Perfetto |
| Idle memory | documented per device class | Android Studio Memory Profiler |
| APK size | reviewed per release; no unbounded growth | `assembleRelease` |

Budgets must be adjusted with evidence, not silently ignored.

## Measurement plan

1. Add Macrobenchmark once a launchable workspace exists.
2. Use `Perfetto` traces for startup, search, and icon loading.
3. Use `dumpsys gfxinfo` and frame-timeline tests for scrolling.
4. Test with 0, 100, 500, and 2000 installed apps; include work profiles.
5. Test cold and warm starts, dark/light themes, and reduced-motion settings.
6. Record device model, API level, build type, and commit with every result.

## Known risks

- Compose startup and recomposition overhead if state is not scoped.
- Icon decoding on the main thread or unbounded caches.
- Room queries on the main thread or missing indices.
- Widget inflation blocking the launcher process.
- Large icon packs causing parse/memory spikes.
- Search ranking work repeated per keystroke.
- R8/resource shrinking changing behavior in release builds.

## Non-claims

- No battery, frame-rate, memory, or startup claim is made for Phase 0.
- No comparison with Launcher3, Lawnchair, Kvaesitso, or Fossify is made.
- No benchmark result is reported until the command and environment are
  recorded in [`TEST-MATRIX.md`](TEST-MATRIX.md).
