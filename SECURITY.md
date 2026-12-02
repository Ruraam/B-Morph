# Security Policy

## Supported versions

B-Morph is in **Phase 0** and has no released or supported production version.
The current source tree is a development foundation. Security reports are still
welcome and will be handled as described below.

## Reporting a vulnerability

Do **not** open a public issue for a vulnerability. Use a private GitHub
Security Advisory on the B-Morph repository once it is published. If the
repository is not yet available, contact the maintainer through the Ruraam
Technologies project channel and include:

- affected commit or version;
- a description of the issue and its impact;
- reproduction steps or a proof of concept;
- the environment (device/API level, build type);
- any suggested mitigation.

Please allow time for triage and a coordinated fix before public disclosure.

## Scope

Phase 0 has no network permission, no HOME role, no app discovery, no icon-pack
loading, and no widget hosting. The most relevant current risks are build and
dependency supply-chain issues, exported Android components, and accidental
permission or data exposure.

Reports about the following are in scope:

- the application, manifest, build scripts, and CI configuration;
- dependency integrity, SBOM, and license-gate bypasses;
- unintended data collection or network access;
- unsafe handling of untrusted resources in future launcher features.

Reports about rooted devices, compromised operating systems, or physical
attackers with unlocked bootloaders are generally out of scope.

## Security expectations for contributions

- No trackers, ads, accounts, or mandatory Play Services.
- No network permission in Phase 0.
- No secrets, signing keys, keystores, tokens, or `local.properties` in Git.
- No dynamic code loading, hidden APIs, or executable downloads.
- Treat icon packs and other third-party resources as untrusted input.
- Keep exported components minimal and explicit.
- Update [`docs/THREAT-MODEL.md`](docs/THREAT-MODEL.md) when the attack surface
  changes.

See [`docs/THREAT-MODEL.md`](docs/THREAT-MODEL.md) for the current model.
