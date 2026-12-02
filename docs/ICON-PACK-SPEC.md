# Icon-Pack Specification (Phase 1 Design)

> **Status: design only.** Phase 0 does not discover, parse, install, or load
> icon packs. This document defines the intended contract so implementation can
> be reviewed before it starts.

## Goals

- Support the widely used `appfilter.xml` mapping format.
- Treat every icon pack as untrusted input.
- Never execute code or load arbitrary files from a pack.
- Fall back safely when a mapping, drawable, or package is missing.
- Keep parsing and mapping pure enough to unit-test without a device.

## Non-goals

- Executing icon-pack code, plugins, or scripts.
- Downloading icon packs or updates.
- Copying Lawnicons or other upstream assets.
- Supporting every vendor-specific extension in the first iteration.
- Loading arbitrary bitmap paths outside the pack's resources.

## Pack discovery

An icon pack is an installed Android package that exposes a supported
component. Discovery must use `PackageManager`/`queryIntentActivities` with an
explicit intent filter and must not use `QUERY_ALL_PACKAGES` merely to enumerate
packs.

Proposed filters (support only after compatibility testing):

- `com.ruraam.bmorph.action.ICON_PACK` (B-Morph-native)
- Common public filters such as `org.adw.launcher.THEMES`,
  `com.gau.go.launcherex.theme`, and `com.novalauncher.THEME`

A pack record contains at least:

```kotlin
data class IconPack(
    val packageName: String,
    val label: String,
    val versionName: String?,
    val versionCode: Long,
)
```

The pack's package name is the identity. Do not trust its label for uniqueness.

## `appfilter.xml` contract

The parser accepts a resource stream owned by the pack, normally
`res/xml/appfilter.xml` or an asset with the same schema. Minimal supported
elements:

```xml
<resources>
    <item component="ComponentInfo{com.example.app/com.example.app.MainActivity}"
          drawable="example" />
    <item component="ComponentInfo{com.example.app/.MainActivity}"
          drawable="example_alt" />
    <calendar component="ComponentInfo{com.example.calendar/.MainActivity}"
              prefix="calendar_" />
    <dynamic-clock component="ComponentInfo{com.example.clock/.MainActivity}"
                   drawable="clock" />
</resources>
```

Rules:

- `component` uses `ComponentInfo{package/class}`. A leading `.` in the class
  is expanded against the package.
- `drawable` names a resource in the pack. It is a name, not a path.
- Unknown elements and attributes are ignored, but counted for diagnostics.
- Duplicate mappings resolve deterministically (first or last wins must be
  documented and tested; this spec recommends first wins).
- Calendar/dynamic-clock support is optional and must not break ordinary items.
- A mapping for a package that is not installed may be retained for future
  installs, but must not cause a crash.

## Parser security requirements

- Use a non-validating XML parser with DTD and external entity processing
  disabled. Reject `DOCTYPE`, external entities, and XInclude.
- Enforce a maximum stream size and a maximum number of entries before parsing
  or during parsing.
- Enforce a maximum string length for component/drawable names.
- Never resolve a drawable from a filesystem path or a content URI supplied by
  the XML.
- Catch `XmlPullParserException`, `IOException`, `NameNotFoundException`,
  `Resources.NotFoundException`, and `SecurityException` at the pack boundary.
- Parse on a background dispatcher; publish an immutable result.
- Do not log full XML or user app lists.

## Drawable resolution

1. Resolve the pack's resources with
   `PackageManager.getResourcesForApplication(packPackageName)`.
2. Resolve `drawable` by name with `getIdentifier(name, "drawable", pack)`.
3. Load with `Resources.getDrawable`/`getDrawableForDensity` and a density
   appropriate for the target.
4. Reject null, oversized, or invalid drawables.
5. Fall back to the app's own icon if the pack lookup fails.

Never load a drawable from another package based on an XML-provided path.

## Themed-icon fallback

When no pack mapping exists:

1. Use the app's adaptive icon.
2. If the adaptive icon exposes a `monochrome` layer, use it with the system or
   user-selected tint.
3. Otherwise use the normal icon.

This mirrors public adaptive-icon behavior. It does not copy Lawnchair or
Launcher3 code.

## Caching

- Cache parsed mappings keyed by pack package name, version code, and a hash of
  the source stream.
- Cache resolved drawables with a bounded LRU and explicit memory limits.
- Invalidate on package add/change/remove broadcasts and on pack version
  changes.
- Persist only derived mappings, never executable content.

## Scale and masking

- Normalize icons to the launcher's requested size and density.
- Apply the user's shape mask at render time, not by rewriting pack assets.
- Preserve content descriptions and accessibility semantics.
- Do not upscale small bitmaps beyond a documented threshold.

## Testing plan

- JVM tests with synthetic XML: valid items, shorthand classes, duplicates,
  malformed XML, DOCTYPE/XXE attempts, oversized input, unknown elements,
  calendar/dynamic-clock, and missing drawables.
- Instrumented tests with a test-only icon-pack APK or a fake
  `PackageManager`/`Resources` boundary.
- Fuzz/property tests for the parser once the format stabilizes.
- Performance test for a pack with thousands of entries; record memory and
  parse time in [`PERFORMANCE.md`](PERFORMANCE.md).

## Open questions

- Which public icon-pack intent filters are still reliable on Android 12+?
- Should calendar/dynamic-clock entries be supported in the first release?
- How should per-app overrides interact with pack mappings?
- What is the maximum acceptable pack size and entry count?
- How should work-profile apps be keyed in mappings?

These require compatibility testing and a threat-model update before
implementation.
