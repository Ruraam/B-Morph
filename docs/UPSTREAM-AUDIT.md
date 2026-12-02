# Upstream Audit

## Purpose and method

This audit records what B-Morph studied before writing launcher code. It is a
license and architecture review, not an endorsement or a code-import plan.

Method:

- Resolved each upstream `HEAD` to an exact commit.
- Cloned with `--filter=blob:none --no-checkout` and inspected files with
  `git show HEAD:<path>`.
- Verified the root license text and build/manifest configuration.
- Inspected only the files relevant to app discovery, profiles, icons, widgets,
  search, and persistence.
- Did **not** copy source, resources, or icon assets into B-Morph.

Audit date: 2026-12-02. All commits below are the exact commits inspected.

## Repositories

| Project | Repository | Commit | Root license | Evidence |
|---|---|---|---|---|
| AOSP Launcher3 | `https://android.googlesource.com/platform/packages/apps/Launcher3` | `2663cf0a414bd603d6a833cb691cea76eb1897b7` | Apache-2.0 | `Android.bp`: `default_applicable_licenses: ["Android-Apache-2.0"]`; Apache headers |
| Lawnchair | `https://github.com/LawnchairLauncher/lawnchair` | `e3aed0498f2d389bccf079962890a097086039c9` | Apache-2.0 | `LICENSE.txt` |
| Kvaesitso | `https://github.com/MM2-0/Kvaesitso` | `8462c8cae857207442d1976715795f54d599e94d` | GPL-3.0 | `LICENSE.txt` |
| Fossify Launcher | `https://github.com/FossifyOrg/Launcher` | `b1655590064ec1f425e51274ab300c5392e8b15b` | GPL-3.0 | `LICENSE` |
| Lawnicons | `https://github.com/LawnchairLauncher/lawnicons` | `0fc2ec66bb734cc352f3ef2f7fd36b20c1ee9cb7` | Apache-2.0 | `LICENSE` |

## AOSP Launcher3

### Observed configuration

- `AndroidManifest.xml`: `minSdkVersion=30`, `targetSdkVersion=33`.
- `Android.bp`: `min_launcher3_sdk_version = "31"`; platform build, not a
  standalone Gradle application.
- Launcher activity filters include `android.intent.category.HOME` and the
  privileged `android.intent.category.LAUNCHER_APP`.
- Permissions observed in `AndroidManifest-common.xml` include
  `QUERY_ALL_PACKAGES`, `BIND_APPWIDGET`,
  `BIND_NOTIFICATION_LISTENER_SERVICE`, `READ_DEVICE_CONFIG`,
  `WRITE_SECURE_SETTINGS`, `ROTATE_SURFACE_FLINGER`,
  `WAKEUP_SURFACE_FLINGER`, `SET_WALLPAPER`, and `RECEIVE_BOOT_COMPLETED`.
  Several are system/privileged capabilities and are not appropriate for an
  ordinary Play-distributed launcher.

### Architecture observations

- `src/com/android/launcher3/pm/UserCache.java` manages user/profile handles and
  serial numbers, with cached user info and broadcast-driven invalidation.
- `src/com/android/launcher3/icons/IconCache.java` maintains a persistent icon
  database and component-keyed cache; it is tightly coupled to Launcher3's
  database and application state.
- `src/com/android/launcher3/widget/LauncherAppWidgetHost.java` extends
  `AppWidgetHost` and coordinates widget binding/cleanup with the launcher
  model.
- `src/com/android/launcher3/model/DatabaseHelper.java` defines the workspace
  schema (version 32 at this commit); `LauncherProvider.java` exposes the
  provider under the `${applicationId}.settings` authority;
  `LauncherSettings.java` defines table/column contracts.
- `src/com/android/launcher3/model/data/WorkspaceItemInfo.java` models a
  workspace item with intent, user, icon, and launch state.

### Reuse decision

**Concepts only; no code or resources.** Launcher3 is a platform component with
privileged assumptions, a large hidden-API surface, and a different data model.
B-Morph will use public `LauncherApps`, `AppWidgetHost`, `RoleManager`, and
`PackageManager` APIs and design its own model. Apache-2.0 would permit code
reuse with notices, but the coupling and system assumptions make it a poor
foundation.

## Lawnchair

### Observed configuration

- Apache-2.0 fork of Launcher3.
- Gradle 9.9.3, AGP 9.5.3, Kotlin 2.4.21, JDK 21.
- `compileSdk` 37.2, `targetSdk` 37, `minSdk` 26, Build Tools 37.0.0.
- Manifest still declares `targetSdkVersion=30`/`minSdkVersion=26` and merges
  Launcher3's common manifest; the build config supplies the effective modern
  target.
- Multi-module build with `iconloaderlib`, `searchuilib`, `hidden-api`,
  `compatLib` variants, `modules:widgetpicker`, and others.
- Common manifest permissions include `QUERY_ALL_PACKAGES`, `BIND_APPWIDGET`,
  `BIND_NOTIFICATION_LISTENER_SERVICE`, `BIND_WALLPAPER`,
  `WRITE_SECURE_SETTINGS`, `READ_DEVICE_CONFIG`, `EXPAND_STATUS_BAR`, and
  `ACCESS_RESTRICTED_SETTINGS`.

### Architecture observations

- `lawnchair/src/app/lawnchair/icons/iconpack/` contains `IconPack`,
  `CustomIconPack`, `SystemIconPack`, and `IconPackProvider`; the provider
  discovers packs and resolves drawables.
- `lawnchair/src/app/lawnchair/icons/ThemedIconCompat.kt` implements themed-icon
  fallback, including adaptive-icon `monochrome` handling.
- `lawnchair/src/app/lawnchair/data/AppDatabase.kt` is a Room database
  (version 3 at this commit) with icon-override entities/DAOs.
- `lawnchair/src/app/lawnchair/data/iconoverride/IconOverrideRepository.kt`
  stores per-component icon overrides.
- Widget profile grouping and picker code live in the widget-picker module and
  Launcher3-derived widget host code.
- The `hidden-api` module and `compatLib` variants confirm reliance on
  version-specific hidden/system behavior.

### Reuse decision

**Concepts only; no code or resources.** The icon-pack provider/fallback design
is useful prior art, but it is entangled with Launcher3 internals, hidden APIs,
and a large multi-module build. B-Morph will implement a small, testable parser
and resolver against public APIs. Apache-2.0 reuse would still require notices
and careful separation; it is not planned.

## Kvaesitso

### Observed configuration

- GPL-3.0.
- Gradle/AGP 9.4.1, Kotlin 2.4.21, `compileSdk` 37.2, `targetSdk` 37,
  `minSdk` 26.
- Highly modular: `app:app`, `app:ui`, `core:*`, `data:*`, `services:*`,
  `libs:*`, and `plugins:sdk`.
- Main launcher activity is in `app/ui/src/main/AndroidManifest.xml` with
  `MAIN`/`HOME` and `MAIN`/`LAUNCHER` filters.
- App manifest requests broad capabilities including `INTERNET`,
  `ACCESS_FINE_LOCATION`, `READ/WRITE_CALENDAR`, `READ_CONTACTS`,
  `MANAGE_EXTERNAL_STORAGE`, `REQUEST_INSTALL_PACKAGES`,
  `INTERACT_ACROSS_PROFILES`, `QUERY_ALL_PACKAGES`, and `CALL_PHONE`.

### Architecture observations

- `core/profiles/.../ProfileManager.kt` models personal, work, and private-space
  profiles (`Profile.Type`), observes `LauncherApps` callbacks, and tracks
  locked/hidden state.
- `services/icons/.../IconPack.kt`, `IconPackManager.kt`, and
  `loaders/AppFilterIconPackInstaller.kt` implement icon-pack discovery and
  `appfilter.xml` installation into a database.
- `services/icons/.../providers/` separates icon-pack, custom, and legacy
  providers.
- `data/database/.../AppDatabase.kt` is a Room database including
  `IconPackEntity`; icon-pack installation is batched.
- Search is split across `services:search`, `data:searchable`, and UI modules,
  with ranking and provider abstractions.

### Reuse decision

**No code reuse.** Kvaesitso is GPL-3.0, so direct code reuse would be
license-compatible with B-Morph's GPL-3.0-only choice, but it would import a
large Koin/Room/multi-module architecture and broad permissions that B-Morph
does not want. The profile model and icon-pack pipeline are useful design
references only. Any future reuse must preserve GPL notices and be reviewed
explicitly.

## Fossify Launcher

### Observed configuration

- GPL-3.0.
- AGP 9.5.1, Kotlin 2.3.10, `compileSdk` 36, `targetSdk` 36, `minSdk` 26,
  Java/JVM target 17.
- Single application module with a conventional `org.fossify.home` package.
- Manifest requests `QUERY_ALL_PACKAGES`, `BIND_APPWIDGET`,
  `BIND_DEVICE_ADMIN`, `REQUEST_DELETE_PACKAGES`, `EXPAND_STATUS_BAR`, and
  `USE_FINGERPRINT`; it declares `MAIN`/`HOME` and multiple `LAUNCHER`
  activities.
- Room database version 5 at this commit (`AppsDatabase.kt`).

### Architecture observations

- `MainActivity.kt` checks/handles the launcher role and hosts the app UI.
- `AllAppsFragment.kt` loads apps with `queryIntentActivities` and a
  `QUERY_ALL_PACKAGES`-style broad query; it assumes a single personal profile.
- `views/MyAppWidgetHost.kt` and related views implement widget hosting and
  resize behavior.
- `models/AppLauncher.kt` and the Room DAO persist launcher entries.
- No icon-pack support was found in the inspected paths.

### Reuse decision

**No code reuse.** Fossify is a useful example of a simpler, single-module
launcher, but it uses broad package visibility, a different UI stack, and
GPL-3.0 code. B-Morph will design profile-aware app discovery around
`LauncherApps` rather than copying the query model.

## Lawnicons

### Observed configuration

- Apache-2.0.
- AGP 9.5.3, Kotlin 2.5.0, `compileSdk` 37, `targetSdk` 37, `minSdk` 26.
- Not a launcher: an icon-pack/icon-authoring app with `INTERNET` and
  `POST_NOTIFICATIONS` permissions.
- `app/assets/appfilter.xml` maps components to drawable names.
- `app/src/main/res/xml/grayscale_icon_map.xml` maps drawables for grayscale
  themed icons.
- `svg-processor/` contains SVG-to-vector generation and an
  `AppfilterDiffCreator`.

### Format observations

- `appfilter.xml` uses `<item component="ComponentInfo{package/class}"
  drawable="name"/>`.
- Calendar and dynamic-clock entries are represented with dedicated elements
  (`<calendar>` and `<dynamic-clock>`) in addition to ordinary items.
- The project supports many launcher intent filters and generates vector
  drawables from SVG sources.

### Reuse decision

**Format knowledge only; no assets or code.** Lawnicons' own icons and SVG
sources are not imported. B-Morph's icon-pack specification is a clean design
for parsing third-party `appfilter.xml` and for optional monochrome fallback.
Any future support for Lawnicons-style dynamic entries must be implemented and
tested independently.

## Cross-cutting conclusions

1. **No upstream code is copied.** B-Morph remains a clean-room implementation
   under GPL-3.0-only.
2. **Public APIs first.** Launcher3/Lawnchair/Kvaesitso rely on hidden or
   privileged capabilities that B-Morph will avoid. `LauncherApps`,
   `AppWidgetHost`, `RoleManager`, `PackageManager`, and `UserManager` are the
   intended public foundation.
3. **Permissions are not inherited.** Upstream broad permissions are evidence
   of what those projects need for their feature sets, not a template for
   B-Morph. Every future permission needs its own justification and threat-model
   entry.
4. **Icon packs are untrusted input.** The audit reinforces the need for strict
   XML parsing, size limits, package-ownership checks, and resource-loading
   guards.
5. **GPL compatibility is not a reason to copy.** Kvaesitso and Fossify are
   GPL-3.0, but B-Morph's architecture and quality goals favor independent,
   smaller implementations.

## Limitations

- This was a targeted audit, not a full security review of every upstream file.
- Only root licenses were verified. Per-file/per-asset licenses, third-party
  notices, and icon-source provenance were not exhaustively audited because no
  upstream assets are imported.
- Upstream `HEAD` moves. The commits above are the only ones this audit covers.
- Build configurations were read, not rebuilt, for the upstream projects.
