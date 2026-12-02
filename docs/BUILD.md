# Build Guide

## Verified toolchain

The following versions were used for the real Phase 0 builds recorded in
[`TEST-MATRIX.md`](TEST-MATRIX.md):

| Component | Version |
|---|---|
| JDK | OpenJDK 17.0.21.1 (Debian) |
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.5.3 |
| Kotlin / KGP | 2.5.0 |
| compileSdk | 37.1 (`compileSdk = 37`, `compileSdkMinor = 1`) |
| targetSdk | 37 |
| minSdk | 31 |
| Build Tools | 36.0.0 |
| Compose BOM | 2026.12.00 |
| activity-compose | 1.13.0 |
| core-ktx | 1.19.1 |

Gradle 9.6.0 is the minimum and default version documented for AGP 9.5. The
wrapper distribution is pinned by SHA-256 in
`gradle/wrapper/gradle-wrapper.properties`.

## Prerequisites

- JDK 17 on `PATH` or `JAVA_HOME`.
- Android SDK with:
  - platform `platforms;android-37.1`
  - build tools `build-tools;36.0.0`
- A booted device or emulator for instrumented tests.

Install the SDK packages with the command-line tools:

```bash
sdkmanager "platforms;android-37.1" "build-tools;36.0.0"
```

Create `local.properties` locally; it is ignored by Git:

```properties
sdk.dir=/absolute/path/to/Android/Sdk
```

## Commands

```bash
cd /home/romain/Projets/B-Morphe

./gradlew --version
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew assembleRelease
./gradlew lintDebug
./gradlew detekt ktlintCheck
./gradlew verifySbomLicenses
./gradlew qualityCheck
./gradlew connectedDebugAndroidTest
```

`qualityCheck` runs debug/release assembly, compiles the instrumented test APK,
runs unit tests, lint, Detekt, ktlint, SBOM generation, and the license
allowlist check. It does **not** execute instrumented tests, because those
require a device.

## Why compileSdk 37.1

Compose UI 1.13.1 (from Compose BOM 2026.12.00) requires consumers to compile
against API 37.1 or newer. With only `android-37.0` installed, the build fails
in `checkDebugAarMetadata`. The project therefore sets:

```kotlin
compileSdk = 37
compileSdkMinor = 1
```

and CI must install `platforms;android-37.1`. `targetSdk` remains 37.

## Release builds

Release builds use R8 and resource shrinking but remain **unsigned**:

```text
app/build/outputs/apk/release/app-release-unsigned.apk
```

Never commit a keystore, signing key, or signing password. Signing is a release
engineering decision that is out of scope for Phase 0.

## Dependency verification

`gradle/verification-metadata.xml` pins SHA-256 checksums for resolved
dependencies and metadata. It was generated with:

```bash
./gradlew --write-verification-metadata sha256 \
  assembleDebug assembleRelease testDebugUnitTest lintDebug \
  detekt ktlintCheck :app:cyclonedxDirectBom assembleDebugAndroidTest
```

Subsequent builds verify the metadata automatically. If a dependency is added,
regenerate the file deliberately, review the diff, and commit it with the
dependency change. Do not disable verification to make a build pass.

## SBOM and license check

```bash
./gradlew verifySbomLicenses
```

This generates `app/build/reports/cyclonedx/bom.json` from
`releaseRuntimeClasspath` and checks every component against the allowlist in
`scripts/check-sbom-licenses.py`. A missing license or a non-allowlisted license
fails the task.

## Troubleshooting

### `resource mipmap/ic_launcher not found`

Keep adaptive icons in `app/src/main/res/mipmap-anydpi-v26/`. Renaming the
folder to `mipmap-anydpi` caused AAPT/resource-merger failures in the verified
environment. Lint reports this as an `ObsoleteSdkInt` warning; the warning is
accepted because the `-v26` folder is the working adaptive-icon layout.

### `Dependency ... requires ... compile against version 37.1`

Install `platforms;android-37.1` and keep `compileSdkMinor = 1`. Do not lower
the Compose BOM just to avoid installing the platform unless you have a tested
reason and update this document.

### `Cannot choose between the available variants of com.pinterest.ktlint:ktlint-cli`

The root build requests the `shadowed` variant explicitly for the ktlint CLI
configuration. Keep that attribute; do not remove it without testing ktlint
resolution on Gradle 9.6.

### Configuration cache errors in Detekt/ktlint tasks

The quality tasks are `JavaExec` tasks. Avoid capturing `project` or script
objects in `doFirst` blocks. The current tasks only use serializable
configuration inputs.

### No emulator acceleration

Instrumented tests need a working device or emulator. If `/dev/kvm` is not
usable, report the tests as unexecuted rather than as passing.

## Reproducibility notes

- The Gradle wrapper JAR and distribution are checked in/pinned.
- Dependency versions are centralized in `gradle/libs.versions.toml`.
- Dependency verification metadata is committed.
- The SBOM is generated from the release runtime classpath on every gate run.
- CI uses the same Gradle commands as local development.
