# License Matrix

## Project license

B-Morph is licensed under **GPL-3.0-only**. The full text is in
[`../LICENSE`](../LICENSE). Contributions are accepted under the same terms.

## Upstream projects

| Project | Commit | SPDX license | Compatible with GPL-3.0-only? | Code reuse decision | Notice/asset obligations |
|---|---|---|---|---|---|
| AOSP Launcher3 | `2663cf0a414bd603d6a833cb691cea76eb1897b7` | Apache-2.0 | Yes, Apache-2.0 is compatible with GPLv3 | No code copied; concepts only | If code were reused: preserve Apache notices and state changes |
| Lawnchair | `e3aed0498f2d389bccf079962890a097086039c9` | Apache-2.0 | Yes | No code copied; concepts only | Same as above; retain `LICENSE.txt` and notices |
| Kvaesitso | `8462c8cae857207442d1976715795f54d599e94d` | GPL-3.0 | Yes; GPL-3.0-only is the project license | No code copied; concepts only | If code were reused: retain GPL notices and source obligations |
| Fossify Launcher | `b1655590064ec1f425e51274ab300c5392e8b15b` | GPL-3.0 | Yes | No code copied; concepts only | Same as above |
| Lawnicons | `0fc2ec66bb734cc352f3ef2f7fd36b20c1ee9cb7` | Apache-2.0 (root) | Yes for the repository code | No code or icon assets copied | Per-icon provenance was not exhaustively audited; do not import assets without a separate review |

### Why “compatible” does not mean “copy it”

License compatibility answers whether a combination is legally permissible. It
does not answer whether copying is technically or strategically wise. B-Morph
does not copy upstream launcher code because:

- Launcher3/Lawnchair are coupled to hidden or privileged platform behavior.
- Kvaesitso is a large multi-module architecture with broad permissions.
- Fossify uses a different UI stack and a broad package-query model.
- Importing code would create maintenance, notice, and provenance obligations
  that are disproportionate for Phase 0.

The audit therefore records **concepts**, not copied implementations. See
[`UPSTREAM-AUDIT.md`](UPSTREAM-AUDIT.md).

## Dependency licenses

Release dependencies are checked by
[`../scripts/check-sbom-licenses.py`](../scripts/check-sbom-licenses.py) against
this allowlist:

- 0BSD
- Apache-2.0
- BSD-2-Clause
- BSD-3-Clause
- CC0-1.0
- ISC
- MIT
- MPL-2.0
- Unlicense

The check runs on the CycloneDX SBOM generated from
`releaseRuntimeClasspath`. A component with no license, or with a license
outside the allowlist, fails `verifySbomLicenses`. The current gate checked
102/102 components successfully; see [`TEST-MATRIX.md`](TEST-MATRIX.md).

### Adding a dependency

1. Confirm it is necessary and has a compatible license.
2. Prefer AndroidX/platform APIs and small, maintained libraries.
3. Add the version to `gradle/libs.versions.toml`.
4. Regenerate dependency verification metadata and review the diff.
5. Run `./gradlew verifySbomLicenses` and record the result.
6. Update this matrix if the license policy changes.

Do not add a proprietary, source-available-only, or unclear-license dependency
to make a build pass. Do not disable the license check.

## Assets and fonts

Phase 0 contains only original vector/XML resources created for B-Morph. No
upstream launcher icons, Lawnicons SVGs, fonts, or artwork are included. Future
asset imports require:

- an explicit source and license record;
- a notice update if required;
- a check that the asset can be distributed under GPL-3.0-only;
- separation of third-party assets from project-original assets.

## Trademarks

The GPL covers copyright permissions, not trademarks. “B-Morph” and “Ruraam
Technologies” branding must not be used to imply endorsement by upstream
projects. Upstream project names are used only for factual attribution.

## Review triggers

Revisit this matrix when:

- a new upstream project or commit is audited;
- code or assets are imported;
- a dependency is added or upgraded;
- the project license or distribution model changes;
- a release is published.
