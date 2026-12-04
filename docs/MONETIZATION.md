# Monetization Orientation

> **Status: product and architecture direction only.** Nothing in this document
> is implemented. Phase 1 adds no Billing dependency, no payment code, no
> entitlement check, and no network permission. Commercial work starts only
> after explicit authorization, after launcher stabilization, and in Phase 10.

## Product model

B-Morph is planned to use a **one-time purchase with a free trial**:

1. A user can evaluate B-Morph with all features for a limited trial period.
2. At the end of the trial, the user may buy a single permanent unlock.
3. There is no subscription, no recurring charge, no advertising, no telemetry,
   and no mandatory Ruraam account.
4. The trial duration and the final price are **not decided**. They must not be
   hard-coded or announced until a product decision and store review exist.

The purchase buys convenience, official distribution, and ongoing maintenance.
It does **not** buy additional permission to use the GPL-covered source code.

## Non-negotiable constraints

- **License:** B-Morph remains GPL-3.0-only. Every recipient keeps the GPLv3
  rights to run, study, modify, and redistribute the covered source.
- **No subscription:** one payment, permanent entitlement.
- **No ads, telemetry, or mandatory account:** purchase state is not an excuse
  to add tracking or identity requirements.
- **Google Play Billing** is the commercial payment path for Google Play
  distribution.
- **Provider-independent architecture:** the launcher core must not depend on
  Google Play Billing types or APIs.
- **Offline after validation:** once a purchase is validated, normal launcher
  operation must not require a network connection.
- **Restore:** purchases must be restorable after reinstall or on another
  device signed into the same store account.
- **Data preservation:** trial expiry, purchase, restore, refund, or provider
  failure must never delete or corrupt the workspace, settings, or icon
  overrides.
- **Minimal launcher after expiry:** the user must still be able to launch
  installed applications and change the default launcher.
- **No intrusive DRM:** no remote kill switch, no hardware fingerprinting, no
  mandatory proprietary server, no always-online check, no disabling of Android
  system escape hatches.
- **Source builds:** it must remain possible to compile B-Morph from its sources
  under the GPLv3, including the official feature set, without obtaining a
  commercial unlock.

## GPLv3 implications

The GPL allows charging money for distribution, but it does not allow adding
restrictions on the rights the GPL grants. In practical terms:

- A paid unlock cannot be described as a condition of the software license.
- Anyone who receives the GPL-covered code may build and redistribute it,
  including features that the official build gates behind a purchase.
- Purchase checks in the official build are a commercial and convenience
  mechanism, not a technical restriction of GPL rights.
- The project must not use contract terms, DRM, or store policy to forbid
  legitimate GPL redistribution.
- The source, build instructions, and license notices must remain available for
  every distributed build.

This is an architectural and compliance orientation, not legal advice. A
qualified review is required before the first commercial release, especially for
the interaction between GPL-3.0-only and the proprietary Google Play Billing
library. The Billing adapter must be isolated so that the licensing analysis and
the launcher core remain separable.

## Architecture direction

Commercial code will live outside the launcher core and outside rendering/icon
engines. A future module boundary is expected to look like this:

```text
:app                     wiring, UI, launcher features
  ├── :core              pure Kotlin domain logic
  ├── :launcher          workspace, app discovery, icons (future)
  └── :entitlements      provider-independent entitlement contract
        └── :billing-play   Google Play Billing adapter (future, optional)
```

Rules:

- `:core` and launcher features depend only on an entitlement **interface**,
  never on `com.android.billingclient`.
- The Play Billing adapter is replaceable. A different store or a future
  direct-distribution mechanism must be addable without changing launcher code.
- The entitlement layer exposes a small state model, not raw purchase objects.
- No payment SDK is added to the current single-module build. The module graph
  above is a direction, not an instruction to create empty modules now.
- Billing code must not own workspace storage, icon caches, or rendering
  surfaces.

## Entitlement state model

The provider-independent contract should expose at least:

```kotlin
sealed interface EntitlementState {
    data object Unknown : EntitlementState
    data class Trial(val endsAtEpochMillis: Long) : EntitlementState
    data object Entitled : EntitlementState
    data object Expired : EntitlementState
}
```

The final model must distinguish:

- never started a trial;
- trial active;
- trial expired;
- purchase pending;
- purchased and acknowledged;
- restored purchase;
- refunded or revoked purchase;
- provider unavailable (offline, store missing, transient error).

Provider failures must fail **open for basic launcher use**, not lock the user
out of launching apps. Feature gating decisions must be explicit and testable.

## Trial rules

- Trial start and duration are product decisions, not implementation details.
- The trial must be understandable without an account or network connection.
- A local record may use both wall-clock and elapsed-realtime signals; clock
  tampering must not destroy user data or trigger punitive behavior.
- The trial state must survive app restarts and normal process death.
- Reinstalling may reset a local-only trial. The project should not add
  intrusive device fingerprinting to prevent that; the commercial model must
  tolerate it.
- Expiry must be a reversible state transition. Buying later restores full
  access without a data migration.

## Purchase, restore, and offline behavior

Expected flow:

1. The user starts a purchase through the provider adapter.
2. The provider returns a purchase token and product state.
3. The adapter validates the purchase according to the provider's rules and
   records an entitlement.
4. The entitlement is cached locally so normal launcher use works offline.
5. On reinstall or a new device, the adapter queries the store for existing
   purchases and restores the entitlement.
6. Pending, cancelled, refunded, and revoked purchases are handled explicitly.
7. If the provider is unavailable, the last known valid entitlement is used for
   a documented grace period; basic launcher use is never blocked.

No proprietary server is required for normal operation. An optional validation
service may be considered later for fraud resistance, but it must not become a
mandatory dependency for launching apps or for offline use after validation.

## Expiry behavior

At trial expiry, B-Morph must remain a **minimal functional launcher**:

- launch installed applications;
- reach Android settings to change the default launcher, plus an in-app path to
  that system setting;
- keep the existing workspace and settings intact;
- avoid data loss, hidden lockouts, or a non-dismissible purchase screen.

The exact reduced feature set is a product decision. It must be specified and
tested before release. At minimum, the user must never be trapped in B-Morph or
prevented from switching away.

## Privacy and security

- Payment card data is handled by Google Play, never by B-Morph.
- Purchase tokens and entitlement records are sensitive. Do not log them, put
  them in analytics, or include them in crash reports.
- No telemetry is added to measure conversion. Product decisions must use store
  aggregate data or voluntary feedback.
- No account system is introduced for purchases. The store account is the
  purchase identity.
- The entitlement store is separate from workspace data and must not be used as
  an encryption key or a reason to delete data.
- Receipt validation, if added, must use pinned TLS and a documented threat
  model. It must not require a proprietary server for ordinary use.

## Testing requirements before implementation

- Pure JVM tests for the entitlement state machine: trial, expiry, purchase,
  pending, restore, refund, provider error, and clock changes.
- Fake provider tests proving the launcher core has no Billing dependency.
- Offline tests proving purchased users can launch apps without a network.
- Reinstall/restore tests with the provider sandbox.
- Data-preservation tests across trial expiry and purchase.
- Expiry UX tests proving app launch and launcher switching still work.
- A source-build test proving the GPL build path is not blocked by Billing.
- A license/SBOM review for the Billing library and any future payment SDK.

## Open product and legal questions

- Trial duration and price.
- Exact feature matrix for trial, expired, and purchased states.
- Whether a trial can be restarted after reinstall.
- Refund and revocation behavior.
- Regional pricing and store policy requirements.
- GPL-3.0-only compatibility of the Play Billing library and the chosen
  distribution model, with legal review.
- Whether an optional validation server is worth its operational and privacy
  cost.
- How to keep the minimal launcher genuinely useful without giving away the
  full differentiated product.

These questions must be resolved before Phase 10 work starts. They do not
authorize implementation now.
