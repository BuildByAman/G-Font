# BRIEFING — 2026-11-10T16:41:00Z

## Mission
Explore and survey Application lifecycle and Core Ads architecture for Unity Ads integration in G-Font Android app.

## 🔒 My Identity
- Archetype: explorer
- Roles: Teamwork explorer
- Working directory: c:\Users\dell\G-Font
- State folder: c:\Users\dell\G-Font\.agents\teamwork\explorer_survey_2
- Original parent: bb290e90-bcaf-4f45-b61e-653263456f4e
- Milestone: Survey Application Lifecycle and Core Ads Architecture

## 🔒 Key Constraints
- Read-only investigation — do NOT implement
- Strictly read ORIGINAL_REQUEST.md before starting work
- Design exact interface, properties, and methods for UnityAdsConfig and UnityAdsManager
- Maintain thread safety, frequency capping, auto-preloading, and completion state handling

## Current Parent
- Conversation ID: bb290e90-bcaf-4f45-b61e-653263456f4e
- Updated: 2026-11-10T16:41:00Z

## Investigation State
- **Explored paths**:
  - `app/src/main/java/app/gfont/andriod/GFontApplication.kt`
  - `app/src/main/java/app/gfont/andriod/core/` (crash, review, database, network, update)
  - `app/src/main/java/app/gfont/andriod/MainActivity.kt`
  - `app/src/main/java/app/gfont/andriod/ui/screens/splash/SplashScreen.kt`
  - `app/src/main/java/app/gfont/andriod/ui/screens/detail/FontDetailScreen.kt`
  - Peer explorer reports (`explorer_survey_1/handoff.md`)
  - Unity Ads SDK 4.12.5 Android API documentation
- **Key findings**:
  - `GFontApplication.onCreate()` is the optimal entry point for asynchronous `UnityAdsManager.initialize()`. The 2-second splash screen (`SplashScreen.kt`) provides adequate lead time for SDK init and background ad preloading.
  - Unity Ads SDK provides `UnityAds.initialize(context, gameId, testMode, listener)`, `UnityAds.load()`, `UnityAds.show()`, and `BannerView`.
  - Rewarded completion must be guarded by checking `UnityAdsShowCompletionState.COMPLETED` before granting rewards.
  - Interstitials require both a 45-second cooldown and a 3-action threshold persisted in `SharedPreferences` to protect UX and comply with Google Play Better Ads policies.
  - Full thread safety is guaranteed via `AtomicBoolean`, `AtomicInteger`, `AtomicLong`, and `Handler(Looper.getMainLooper())` main thread callback posting.
- **Unexplored areas**:
  - Jetpack Compose `AndroidView` integration and layout placement (handled by Explorer 3).
  - Build configuration injection and ProGuard rules (handled by Explorer 1).

## Key Decisions Made
- `UnityAdsManager` implemented as a Kotlin `object` (singleton) under `app.gfont.andriod.core.ads`.
- Preload automatically immediately after `onInitializationComplete` and after every ad show/complete/failure.
- Wrap all SDK invocations in defensive try-catches and guarantee non-blocking execution of `onAdDismissed`.
- Factory helper `createBannerView` included in `UnityAdsManager` to cleanly support Explorer 3's `UnityBannerAd` Compose component.

## Artifact Index
- `c:\Users\dell\G-Font\.agents\teamwork\explorer_survey_2\handoff.md` — Full 5-component survey and architectural specification report.
- `c:\Users\dell\G-Font\.agents\teamwork\explorer_survey_2\progress.md` — Task progress and heartbeat log.
- `c:\Users\dell\G-Font\.agents\teamwork\explorer_survey_2\DISPATCH.md` — Inbound instructions log.
