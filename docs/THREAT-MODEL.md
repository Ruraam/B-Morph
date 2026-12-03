# Threat Model

## Scope

This model covers the Phase 0 foundation and the Phase 1 launcher core now in
implementation. Phase 1 adds the HOME role/default-launcher flow, app discovery
through `LauncherApps`, app launching, and a minimal home/app-drawer UI. It still
has no network permission, no icon-pack loading, no widget hosting, no billing,
and no telemetry. The model remains broader than the current code where later
phases are concerned.

## System context

```text
User
  │
  ▼
B-Morph app process ── LauncherApps / RoleManager / PackageManager
  │                         │
  │                         └── installed apps, profiles, launchable activities
  ├── AppWidgetHost ────────── widget providers (Phase 4, not implemented)
  ├── local storage ────────── settings, workspace, caches (future)
  └── intents / role UI ────── Android system UI and other apps
```

## Assets

- Installed-app list, labels, icons, and usage/search history.
- Work-profile and private-space app information.
- User preferences, workspace layout, and icon overrides.
- Widget bindings and widget-provided views.
- Icon-pack files and derived mappings.
- Build integrity: source, dependencies, SBOM, and release artifacts.

## Trust boundaries

1. **B-Morph process vs. other apps.** Intents, content providers, and exported
   components cross this boundary.
2. **B-Morph vs. package manager.** App labels, icons, and package metadata are
   untrusted input even when supplied by the OS.
3. **B-Morph vs. icon packs.** XML and drawables are attacker-controlled.
4. **B-Morph vs. widget providers.** `RemoteViews` and binding requests are
   attacker-controlled.
5. **Personal vs. work/private profiles.** Data must not leak across profiles.
6. **Build vs. dependency supply chain.** Artifacts and metadata can be
   tampered with.
7. **Device backup/transfer.** App data can leave the device.

## Phase 0/1 threats and mitigations

| Threat | Impact | Current mitigation | Residual risk |
|---|---|---|---|
| Another app launches the exported activity | Low/medium; UI state confusion | Activity is a launcher surface; it reads no untrusted intent extras for sensitive actions and only exposes app launch via `LauncherApps` | Review any new intent handling |
| Accidental network or permission addition | Privacy violation | Manifest has no permissions; no network dependency; review rules in `AGENTS.md` | Reviewer must catch it |
| Backup leaks app data | Data exposure | `allowBackup=false`; data-extraction rules exclude app data | OS/OEM behavior varies |
| Dependency substitution or tampering | Code execution in build | Pinned versions, wrapper SHA-256, dependency verification metadata, SBOM | Compromised upstream release still possible |
| License violation | Legal/distribution risk | SBOM license allowlist; upstream audit; no copied code | Manual asset provenance still required |
| Hidden/privileged API use | Policy and compatibility risk | No such APIs in Phase 0; review rule | Future code must be checked |

## Phase 1 launcher-core threats and mitigations

| Threat | Impact | Required mitigation | Status |
|---|---|---|---|
| User tricked into setting unintended default launcher | Home-screen takeover | Use only `RoleManager.createRequestRoleIntent`; show explicit status; keep in-app path to Android Home settings; never force | In progress |
| Launching wrong component/profile | Cross-profile data exposure or wrong app | Key by package/class/user serial; launch through `LauncherApps.startMainActivity` for the resolved user | Implemented in data layer |
| App removed/suspended between render and launch | Crash or confusing behavior | Catch `ActivityNotFoundException`, `SecurityException`, `IllegalStateException`, `IllegalArgumentException`; refresh catalog | Implemented in data layer; UI wiring pending |
| `LauncherApps` callback flood / race with full reload | Stale/inconsistent catalog | Serialize updates in ViewModel, cancel stale jobs, apply incremental merge on main-state owner | Pending |
| Icon decode/cache exhaustion | OOM / jank | Bounded in-memory cache; fixed decode size; load off main thread | Cache implemented; load path pending |
| Receiver/callback leak | Memory leak, extra work | Register on start/resume lifecycle as appropriate; unregister on stop/destroy; cancel coroutines | Pending |
| Untrusted labels/icons from packages | UI spoofing/resource issues | Treat as untrusted display data; do not log sensitive content; handle null/empty labels | Partial |

## Later-phase threats and required mitigations

### Malicious icon packs

Threats: XXE/DOCTYPE, external entity expansion, zip bombs, oversized XML,
path traversal, drawable resource bombs, spoofed package names, parser crashes,
and resource exhaustion.

Required mitigations:

- Disable DTD/external entities and reject `DOCTYPE`.
- Enforce input size, entry count, and string length limits.
- Resolve drawables only through the pack's own `Resources`, never a path.
- Catch parser/resource exceptions at the boundary.
- Parse off the main thread with cancellation.
- Cache with bounded memory and invalidate on package changes.
- Add fuzz/property tests and a large-pack performance test.

### Malicious or compromised apps

Threats: spoofed labels/icons, malicious intents, task hijacking, and misleading
launch targets.

Required mitigations:

- Launch with explicit `Intent`s and the correct user/profile.
- Validate components with `LauncherApps`/`PackageManager`.
- Do not trust labels for identity; key by package/component/user.
- Handle `SecurityException` and missing packages gracefully.
- Avoid implicit intents for sensitive actions.

### Widget providers

Threats: malicious `RemoteViews`, binding abuse, oversized widgets, and
cross-profile widget access.

Required mitigations:

- Use `AppWidgetHost`/`AppWidgetManager` public APIs.
- Bind only widgets the user selects; validate provider and profile.
- Enforce size limits and handle inflation failures.
- Clean up bindings when widgets or packages are removed.
- Do not grant broad permissions to widget providers.

### Profile and private-space leakage

Threats: work-app data appearing in personal search, cross-profile intents, and
private-space exposure when locked.

Required mitigations:

- Key data by `UserHandle` and serial.
- Respect `LauncherApps` restrictions and locked/hidden state.
- Keep search and workspace queries profile-scoped.
- Test with work profiles and private space on supported API levels.
- Do not log profile-identifying data.

### Exported components and intents

Threats: unauthorized settings changes, intent redirection, and data exposure.

Required mitigations:

- Default to `exported=false`.
- Export only components with a documented contract.
- Validate all intent extras and URIs.
- Use explicit intents and signature permissions where appropriate.
- Add tests for malformed extras and unauthorized callers.

### Backup and data transfer

Threats: workspace/search data leaving the device or being restored into an
unexpected profile.

Required mitigations:

- Keep backup disabled by default until a reviewed export/import design exists.
- If backup is added, exclude secrets and profile-sensitive data.
- Document the data classes and restore behavior.

### Search privacy

Threats: search history or app usage retained without consent or exposed to
other apps.

Required mitigations:

- Keep search local; no network in the launcher core.
- Minimize retention; document any history feature.
- Provide a clear local-data deletion path.
- Do not include search text in logs or analytics.

## Out of scope

- Rooted devices, unlocked bootloaders, and physical attackers.
- A compromised operating system or malicious system apps.
- Side-channel attacks against the device.
- Play Services or vendor services that B-Morph does not depend on.
- Network threats in Phase 1, because the app has no network permission.

## Review triggers

Update this model before:

- adding any permission or exported component;
- adding network access or a new data store;
- implementing icon packs, widgets, profiles, or search history;
- changing backup behavior;
- importing third-party code or assets;
- publishing a release or changing the signing model.
