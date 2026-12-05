# Milestone 1 Completion Handoff Report: Dependency Setup & Core Ads Architecture

## 1. Observation
- **Project Root**: `c:\Users\dell\G-Font`
- **Gradle Version**: `Gradle 8.14.5` with Android Gradle Plugin `8.7.3` and Kotlin `2.0.21`.
- **Target & Compile SDK**: `36` (Min SDK `24`).
- **Unity Ads Dashboard Credentials**:
  - Unity Game ID: `800432785`
  - Banner Placement ID: `BP_Banner_Android`
  - Interstitial Placement ID: `BP_Interstitial_Android`
  - Rewarded Placement ID: `BP_Rewarded_Android`
- **Dependency Resolution**:
  - `gradle/libs.versions.toml`: contains `unityAds = "4.21.0"` under `[versions]` and `unity-ads = { group = "com.unity3d.ads", name = "unity-ads", version.ref = "unityAds" }` under `[libraries]`.
  - `app/build.gradle.kts`: declares `implementation(libs.unity.ads)`, generates `BuildConfig.UNITY_GAME_ID` (default `"800432785"`) and `BuildConfig.UNITY_ADS_TEST_MODE` (`true` for debug, `false` for release, with `local.properties` override support).
- **ProGuard / R8 Hardening**:
  - `app/proguard-rules.pro` contains full keep rules for `com.unity3d.ads.**`, `com.unity3d.services.**`, `com.applifier.**`, `JavascriptInterface`, reflection attributes, and WorkManager (`androidx.work.Worker`, `ListenableWorker`, `InputMerger`, `WorkDatabase_Impl`).
- **Core Ads Infrastructure**:
  - `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsConfig.kt`: Configures live placement IDs, frequency capping thresholds (`MIN_ACTIONS_BETWEEN_INTERSTITIALS = 3`, `INTERSTITIAL_COOLDOWN_MS = 45_000L`, `POST_REWARD_INTERSTITIAL_GRACE_MS = 90_000L`), and banner dimensions (`BANNER_WIDTH = 320`, `BANNER_HEIGHT = 50`).
  - `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsManager.kt`: Implements thread-safe singleton initialization, StateFlow state tracking (`isInitialized`, `isInterstitialLoaded`, `isRewardedLoaded`, `isBannerLoaded`), auto-preloading (`preloadAll`, `loadInterstitial`, `loadRewarded`), frequency-capped interstitial display (`recordActionAndMaybeShowInterstitial`, `showInterstitial`), completion-verified rewarded ads (`showRewarded`), banner factory (`createBannerView`), and main-looper dispatching.
- **Application Startup Integration**:
  - `app/src/main/java/app/gfont/andriod/GFontApplication.kt`: Invokes `UnityAdsManager.initialize(this, BuildConfig.UNITY_GAME_ID, BuildConfig.UNITY_ADS_TEST_MODE)` in `onCreate()`.
- **Compilation Output**:
  - Command: `.\gradlew compileDebugKotlin`
  - Result: `BUILD SUCCESSFUL in 14s` (16 actionable tasks: 2 executed, 14 up-to-date, exit code 0).

## 2. Logic Chain
1. **Dependency Resolution**:
   - The project uses `RepositoriesMode.FAIL_ON_PROJECT_REPOS` in `settings.gradle.kts` with `google()` and `mavenCentral()`.
   - `com.unity3d.ads:unity-ads:4.21.0` resolves directly from Maven Central.
   - Declaring `unity-ads` in `libs.versions.toml` and injecting `implementation(libs.unity.ads)` provides type-safe compile-time access to the Unity Ads SDK.
2. **Build Configuration**:
   - `app/build.gradle.kts` extracts `UNITY_GAME_ID` from `localProps` with default `"800432785"`.
   - For `UNITY_ADS_TEST_MODE`, `debug` defaults to `true` (overridable via `UNITY_ADS_TEST_MODE_DEBUG` or `UNITY_ADS_TEST_MODE`), while `release` defaults to `false` (overridable via `UNITY_ADS_TEST_MODE_RELEASE` or `UNITY_ADS_TEST_MODE`).
   - This ensures safe testing during local development while automatically disabling test mode in release builds unless explicitly overridden.
3. **ProGuard / R8 Protection**:
   - The build config uses aggressive R8 shrinking (`-repackageclasses ''`).
   - Unity Ads relies on dynamic class loading, internal services, and WebView JavaScript interfaces (`@android.webkit.JavascriptInterface`).
   - Comprehensive keep rules for `com.unity3d.ads.**`, `com.unity3d.services.**`, and `com.applifier.**` prevent classes from being moved or renamed, preventing runtime `ClassNotFoundException` and JavaScript bridge failure.
4. **Ad Manager Architecture**:
   - `UnityAdsManager` uses atomic variables and `StateFlow` primitives to ensure thread safety across concurrent SDK callbacks.
   - Asynchronous preloading occurs immediately upon initialization and is re-triggered automatically after every ad impression or failure.
   - Interstitial displays require both action count threshold (>= 3 actions) and cooldown interval (>= 45 seconds elapsed, plus 90 seconds post-reward grace), protecting UX and Google Play compliance.
   - Rewarded callbacks strictly gate rewards on `UnityAdsShowCompletionState.COMPLETED`.
   - MainLooper dispatching guarantees all UI callbacks execute safely on the Android main thread.
5. **Application Lifecycle**:
   - Initializing `UnityAdsManager` in `GFontApplication.onCreate()` allows SDK initialization and ad preloading to run concurrently with the 2-second splash screen (`SplashScreen.kt`), so ads are pre-cached before the user interacts with the app.

## 3. Caveats
- Unity Ads SDK 4.x emits compiler deprecation warnings for `IUnityAdsInitializationListener`, `IUnityAdsLoadListener`, and `IUnityAdsShowListener` in favor of new `InitializationConfiguration` / `InterstitialAd` APIs in SDK 4.12+. The implemented callbacks are fully supported and functional in SDK 4.21.0.
- When running in an emulator without Google Play Services or on an offline device, ad loading will fail silently without crashing or blocking user navigation.

## 4. Conclusion
Milestone 1 is complete:
- Dependencies, BuildConfig properties, and ProGuard rules are configured.
- Core ads architecture (`UnityAdsConfig.kt`, `UnityAdsManager.kt`) is implemented with live dashboard IDs and frequency capping.
- `GFontApplication.kt` initializes the ad engine at startup.
- The project compiles cleanly with `.\gradlew compileDebugKotlin` exiting 0.
- All interface contracts for Milestone 2 (`showInterstitial`, `showRewarded`, `createBannerView`, `isBannerLoaded`) are ready.

## 5. Verification Method
To independently verify Milestone 1:
1. Run Kotlin compilation:
   ```powershell
   .\gradlew compileDebugKotlin
   ```
   **Expected**: `BUILD SUCCESSFUL` with exit code 0.
2. Verify generated `BuildConfig.java`:
   Inspect `app/build/generated/source/buildConfig/debug/app/gfont/andriod/BuildConfig.java`:
   - `UNITY_GAME_ID` equals `"800432785"`.
   - `UNITY_ADS_TEST_MODE` equals `true`.
3. Inspect `GFontApplication.kt`:
   - Confirm `UnityAdsManager.initialize` is called with `BuildConfig.UNITY_GAME_ID` and `BuildConfig.UNITY_ADS_TEST_MODE`.
