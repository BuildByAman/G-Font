# Dispatch for Explorer Survey 2


## 2026-11-10T16:35:07Z
You are Explorer 2 on the G-Font Unity Ads Integration project.
Working directory: c:\Users\dell\G-Font
Your state folder: c:\Users\dell\G-Font\.agents\teamwork\explorer_survey_2
Original request file: c:\Users\dell\G-Font\.agents\teamwork\ORIGINAL_REQUEST.md
Implementation plan: C:\Users\dell\.gemini\antigravity\brain\1132f7de-5fac-40c7-b334-b92c37227eea\unity_ads_integration_plan.md

Task:
You MUST read `c:\Users\dell\G-Font\.agents\teamwork\ORIGINAL_REQUEST.md` before starting work.
Explore and survey the Application lifecycle and Core Ads architecture:
1. Read and inspect `app/src/main/java/app/gfont/andriod/GFontApplication.kt` and existing core structure under `app/src/main/java/app/gfont/andriod/core/`.
2. Examine Unity Ads Android SDK architecture and APIs:
   - `UnityAds.initialize(context, gameId, testMode, initializationListener)`
   - `IUnityAdsInitializationListener` (onInitializationComplete, onInitializationFailed)
   - `UnityAds.load(placementId, loadListener)` & `IUnityAdsLoadListener`
   - `UnityAds.show(activity, placementId, showOptions, showListener)` & `IUnityAdsShowListener`
   - Rewarded vs Interstitial completion checking (`UnityAdsShowCompletionState.COMPLETED`).
3. Design the exact interface, properties, and methods for:
   - `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsConfig.kt`
   - `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsManager.kt`
   including frequency capping (actions count and cooldown timestamp), auto-preloading, and thread safety.
Write your findings and recommendation report to `c:\Users\dell\G-Font\.agents\teamwork\explorer_survey_2\handoff.md` and send a message when done.
