# Contributing to B-Morph

B-Morph is in **Phase 0**. Contributions that add launcher behavior before an
explicit Phase 1 authorization are out of scope. Read
[`AGENTS.md`](AGENTS.md) and [`docs/HANDOFF.md`](docs/HANDOFF.md) first.

## Before you start

- Check the current batch and next action in [`docs/HANDOFF.md`](docs/HANDOFF.md).
- For architecture or scope changes, open a discussion or issue before writing
  code. Record durable decisions as an ADR under [`docs/adr/`](docs/adr/).
- Do not copy source, resources, or icon assets from another launcher. Review
  [`docs/LICENSE-MATRIX.md`](docs/LICENSE-MATRIX.md) and reimplement concepts
  only.
- Do not add a HOME intent filter, role request, app discovery, icon-pack
  loading, network permission, hidden API, or executable download in Phase 0.

## Development setup

Follow [`docs/BUILD.md`](docs/BUILD.md). The verified environment is JDK 17,
Android SDK platform API 37.1, Build Tools 36.0.0, Gradle 9.6.0, AGP 9.5.3, and
Kotlin 2.5.0.

## Coding rules

- Package by feature under `com.ruraam.bmorph`.
- Keep pure logic free of Android imports where practical.
- Prefer platform APIs over privileged or hidden APIs.
- Use Compose for UI. Document any native view and its justification.
- Request no permission without a documented purpose in the threat model.
- Never commit secrets, signing material, tokens, or `local.properties`.
- Keep changes focused and update documentation with the code.

## Tests and quality gate

Every behavior change needs a real test at the appropriate level. Do not add
test or lint baselines to hide failures. Run the relevant commands and record
the exact outcome in [`docs/TEST-MATRIX.md`](docs/TEST-MATRIX.md):

```bash
cd /home/romain/Projets/B-Morphe

./gradlew assembleDebug assembleRelease testDebugUnitTest lintDebug
./gradlew detekt ktlintCheck
./gradlew verifySbomLicenses
./gradlew qualityCheck
./gradlew connectedDebugAndroidTest   # requires a booted device/emulator
```

If a command cannot run in your environment, say so explicitly. Never report an
unexecuted test as passing.

## Commits and reviews

- Keep commits focused on one logical change.
- Explain the verified evidence in the commit message.
- Do not push, force-push, rewrite history, or delete other people's work
  without explicit authorization.
- Do not weaken the quality gate to make a build pass; fix the root cause.
- Release builds remain unsigned in Phase 0.

## License

By contributing, you agree that your contribution is licensed under
**GPL-3.0-only**, the license of this repository. Do not contribute code or
assets you cannot license under those terms.
