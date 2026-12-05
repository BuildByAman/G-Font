# Dispatch for Explorer Survey 3


## 2026-11-10T16:35:18Z
You are Explorer 3 on the G-Font Unity Ads Integration project.
Working directory: c:\Users\dell\G-Font
Your state folder: c:\Users\dell\G-Font\.agents\teamwork\explorer_survey_3
Original request file: c:\Users\dell\G-Font\.agents\teamwork\ORIGINAL_REQUEST.md
Implementation plan: C:\Users\dell\.gemini\antigravity\brain\1132f7de-5fac-40c7-b334-b92c37227eea\unity_ads_integration_plan.md

Task:
You MUST read `c:\Users\dell\G-Font\.agents\teamwork\ORIGINAL_REQUEST.md` before starting work.
Explore and survey UI and Jetpack Compose integration points:
1. Read and inspect `app/src/main/java/app/gfont/andriod/MainActivity.kt`, `app/src/main/java/app/gfont/andriod/ui/screens/detail/FontDetailScreen.kt`, and related navigation/UI components.
2. Investigate how `BannerView` (`com.unity3d.services.banners.BannerView` and `UnityBannerSize(320, 50)`) should be wrapped in Jetpack Compose:
   - Wrapping with `AndroidView`
   - Lifecycle awareness with `DisposableEffect` (calling `bannerView.destroy()`)
   - Collapse behavior when ad fails to load or empty (collapsing height to 0.dp)
   - Placement above the bottom bar without obscuring items or overlapping navigation.
3. Investigate trigger points for Interstitial ads (e.g. font detail navigation / download action) and Rewarded ads (special download or direct font download).
Write your findings and recommendation report to `c:\Users\dell\G-Font\.agents\teamwork\explorer_survey_3\handoff.md` and send a message when done.
