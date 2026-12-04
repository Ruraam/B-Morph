# Compatibility

## Verified build environment

The following was actually used for the Phase 0 builds and tests recorded in
[`TEST-MATRIX.md`](TEST-MATRIX.md):

| Item | Value |
|---|---|
| OS | Debian (forky), Linux x86_64 |
| JDK | OpenJDK 17.0.21.1 |
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.5.3 |
| Kotlin / KGP | 2.5.0 |
| compileSdk | 37.1 |
| targetSdk | 37 |
| minSdk | 31 |
| Build Tools | 36.0.0 |
| Compose BOM | 2026.12.00 |
| Emulators | Android Emulator 37.3.10.0; API 37.0 Google APIs Play Store x86_64; API 31.0 Google APIs x86_64 |

## Device/API support

- **Minimum:** API 31 (Android 12). The app uses dynamic color unconditionally
  because the minimum API already supports it.
- **Target:** API 37.
- **Tested:** API 31.0 (Android 12) and API 37.0 emulators. Each ran the
  Phase 1 instrumented suite: 6 tests, 0 failures, 0 errors, 0 skipped. See
  [`TEST-MATRIX.md`](TEST-MATRIX.md) for the exact XML evidence.
- **Physical device (owner-reported):** a Samsung Galaxy S24+ validation was
  reported by the project owner: debug APK install, HOME role, gesture HOME,
  drawer return, reboot persistence, Quickstep operation, and switching between
  B-Morph and Lawnchair all passed. The development agent did not execute or
  independently reproduce these checks; no device logs were supplied.
- **Not yet tested by the agent:** API 32–36, tablets, foldables, desktop
  windowing, OEM skins, work profiles, and multi-display setups.

Do not claim support for an untested API level or form factor.

## Toolchain compatibility notes

- AGP 9.5.3 documents Gradle 9.6.0 as the minimum/default and JDK 17 as the
  required JDK. The verified build uses exactly those versions.
- AGP 9 uses built-in Kotlin. Applying `org.jetbrains.kotlin.android` is
  intentionally avoided. The Compose compiler plugin at Kotlin 2.5.0 aligns KGP
  to 2.5.0; the real build proves the combination.
- Compose UI 1.13.1 (Compose BOM 2026.12.00) requires `compileSdk` 37.1 or
  newer. The project uses `compileSdk = 37` plus `compileSdkMinor = 1`.
- Build Tools 36.0.0 is installed and used explicitly.

## Upstream reference points

At audit time, upstream projects used:

| Project | AGP | Kotlin | Gradle | compileSdk | targetSdk | minSdk |
|---|---|---|---|---|---|---|
| Lawnchair | 9.5.3 | 2.4.21 | 9.9.3 | 37.2 | 37 | 26 |
| Kvaesitso | 9.4.1 | 2.4.21 | not recorded here | 37.2 | 37 | 26 |
| Fossify Launcher | 9.5.1 | 2.3.10 | 9.9.1 | 36 | 36 | 26 |
| Lawnicons | 9.5.3 | 2.5.0 | 9.9.3 | 37 | 37 | 26 |

These are observations for context, not compatibility guarantees for B-Morph.
B-Morph uses its own verified combination above.

## Known limitations

- The release APK is unsigned and is not installable as a production release
  without a signing decision.
- Instrumented tests require a device/emulator; hosted CI runs the quality gate
  but not connected tests. Local API 31 and API 37 emulator runs passed.
- Phase 1 physical validation is owner-reported, not agent-executed. Phase 2
  physical validation is pending unless separately reported.
- The `mipmap-anydpi-v26` layout produces an `ObsoleteSdkInt` lint warning.
  Renaming it to `mipmap-anydpi` caused an AAPT2 resource-not-found failure;
  `mipmap-anydpi-v31` still produced the warning. The `-v26` folder is kept.
- Lint reports that Gradle 9.9.3 is newer than 9.6.0. B-Morph intentionally
  pins 9.6.0, the AGP 9.5 default/minimum, and verifies that version.
- No performance, battery, or startup claims are made yet.

## Compatibility review checklist

Before adding a supported device/API claim:

1. Run the debug and release builds on that environment.
2. Run unit tests and instrumented tests.
3. Record the exact device, API level, and result in `TEST-MATRIX.md`.
4. Check permissions, profiles, and windowing behavior.
5. Update this document and the README if the claim changes.
