# Milestone 1 Review & Adversarial Challenge Report

## Review Summary

**Verdict**: APPROVE

Milestone 1 satisfies all functional, architectural, and integrity requirements. The Unity Ads SDK dependency (`com.unity3d.ads:unity-ads:4.21.0`), build configuration (Game ID `800432785`, debug/release test mode), ProGuard keep rules, AD_ID permission, live dashboard placement IDs, core ads manager singleton, and application startup initialization have been independently inspected and verified. Compilation via `.\gradlew compileDebugKotlin --rerun-tasks` completed cleanly with exit code 0.

---

## 1. Observation

1. **Integrity & Authenticity**:
   - No hardcoded test results, facade logic, dummy shortcuts, or fabricated outputs were observed.
   - Core ad calls in `UnityAdsManager.kt` hook directly into the official Unity Ads SDK classes: `UnityAds.initialize` (line 78), `UnityAds.load` (lines 131, 238), `UnityAds.show` (lines 193, 296), and `BannerView` (line 392).

2. **Dependency & Build Configuration**:
   - `gradle/libs.versions.toml`:
     - Line 20: `unityAds = "4.21.0"`
     - Line 63: `unity-ads = { group = "com.unity3d.ads", name = "unity-ads", version.ref = "unityAds" }`
   - `app/build.gradle.kts`:
     - Line 36-40:
       ```kotlin
       buildConfigField(
           "String",
           "UNITY_GAME_ID",
           "\"${localProps.getProperty("UNITY_GAME_ID", "800432785")}\""
       )
       ```
     - Line 47-51 (release):
       ```kotlin
       buildConfigField(
           "Boolean",
           "UNITY_ADS_TEST_MODE",
           localProps.getProperty("UNITY_ADS_TEST_MODE_RELEASE", localProps.getProperty("UNITY_ADS_TEST_MODE", "false"))
       )
       ```
     - Line 59-63 (debug):
       ```kotlin
       buildConfigField(
           "Boolean",
           "UNITY_ADS_TEST_MODE",
           localProps.getProperty("UNITY_ADS_TEST_MODE_DEBUG", localProps.getProperty("UNITY_ADS_TEST_MODE", "true"))
       )
       ```
     - Line 119: `implementation(libs.unity.ads)`
   - Generated `app/build/generated/source/buildConfig/debug/app/gfont/andriod/BuildConfig.java`:
     - Line 15: `public static final Boolean UNITY_ADS_TEST_MODE = true;`
     - Line 17: `public static final String UNITY_GAME_ID = "800432785";`

3. **ProGuard / R8 Hardening**:
   - `app/proguard-rules.pro` (lines 65–87):
     - Keeps `com.unity3d.ads.**`, `com.unity3d.services.**`, and `com.applifier.**`.
     - Keeps `@android.webkit.JavascriptInterface` attributes and annotated methods.
     - Keeps WorkManager classes (`androidx.work.Worker`, `ListenableWorker`, `InputMerger`, `WorkDatabase_Impl`) to prevent breakage with `-repackageclasses ''`.

4. **Manifest Declaration**:
   - `app/src/main/AndroidManifest.xml` (line 7):
     ```xml
     <uses-permission android:name="com.google.android.gms.permission.AD_ID" />
     ```

5. **Placement IDs & Ad Configuration**:
   - `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsConfig.kt`:
     - Line 8: `const val BANNER_PLACEMENT_ID = "BP_Banner_Android"`
     - Line 9: `const val INTERSTITIAL_PLACEMENT_ID = "BP_Interstitial_Android"`
     - Line 10: `const val REWARDED_PLACEMENT_ID = "BP_Rewarded_Android"`
     - Line 13: `const val MIN_ACTIONS_BETWEEN_INTERSTITIALS = 3`
     - Line 16: `const val INTERSTITIAL_COOLDOWN_MS = 45_000L`
     - Line 19: `const val POST_REWARD_INTERSTITIAL_GRACE_MS = 90_000L`
     - Lines 22-23: `BANNER_WIDTH = 320`, `BANNER_HEIGHT = 50`

6. **Ads Manager Architecture**:
   - `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsManager.kt`:
     - Concurrency primitives: `isInitializing`, `isLoadingInterstitial`, and `isLoadingRewarded` use `AtomicBoolean`.
     - State tracking: `_isInitialized`, `_isInterstitialLoaded`, `_isRewardedLoaded`, `_isBannerLoaded` exposed via `StateFlow<Boolean>`.
     - Auto-preloading: `preloadAll()` invoked immediately upon initialization completion (line 87) and after ad completion/failure (lines 204, 221, 307, 324).
     - Frequency capping: Interstitial display requires `actionCount >= 3`, `cooldownElapsed >= 45s`, and `rewardGraceElapsed >= 90s` (lines 169–171).
     - Rewarded verification: Line 325 strictly checks `state == UnityAds.UnityAdsShowCompletionState.COMPLETED` before invoking `onRewardEarned`.
     - Thread dispatching: `runOnMainThread()` dispatches UI callbacks to `Handler(Looper.getMainLooper())` (lines 401–407).
     - Banner creation: `createBannerView(activity, listener)` validates activity lifecycle (`!activity.isFinishing && !activity.isDestroyed`) (lines 382–399).

7. **Application Initialization**:
   - `app/src/main/java/app/gfont/andriod/GFontApplication.kt`:
     - Lines 13–17: Invokes `UnityAdsManager.initialize(context = this, gameId = BuildConfig.UNITY_GAME_ID, testMode = BuildConfig.UNITY_ADS_TEST_MODE)` in `onCreate()`.

8. **Compilation Verification**:
   - Command: `.\gradlew compileDebugKotlin --rerun-tasks`
   - Result: `BUILD SUCCESSFUL in 2m 11s` (16 actionable tasks: 16 executed, exit code 0).
   - Compiler emitted deprecation notices for 4.x callback interfaces (`IUnityAdsInitializationListener`, `IUnityAdsLoadListener`, `IUnityAdsShowListener`), confirming these classes belong to the official Unity Ads 4.21.0 library and are fully operational.

---

## 2. Logic Chain

1. **Integrity Validation**: Direct inspection of the source code confirms authentic integration with `com.unity3d.ads` classes. There are no synthetic mock classes or hardcoded test bypasses. (Observation 1)
2. **Build Configuration**: Injecting `UNITY_GAME_ID = "800432785"` and conditional test mode directly into `buildConfigField` ensures the runtime values in `BuildConfig.java` match the user's live dashboard configuration while allowing `local.properties` overrides without modifying tracked repository files. (Observation 2)
3. **Obfuscation Safety**: The project configures `-repackageclasses ''` in ProGuard. By adding explicit keep rules for `com.unity3d.ads.**`, `com.unity3d.services.**`, `com.applifier.**`, and `@android.webkit.JavascriptInterface`, runtime reflection and WebView bridge communication are protected against R8 stripping and class relocation. (Observation 3)
4. **Ad ID Compliance**: Android 12+ requires `com.google.android.gms.permission.AD_ID` for ad networks to obtain the advertising ID. Inclusion in `AndroidManifest.xml` ensures high fill rates and proper device categorization. (Observation 4)
5. **Dashboard Synchronization**: Placement IDs in `UnityAdsConfig.kt` (`BP_Banner_Android`, `BP_Interstitial_Android`, `BP_Rewarded_Android`) match the live Unity Gaming Services dashboard configuration specified in the user request. (Observation 5)
6. **Robustness & UX Protection**:
   - Concurrency guards prevent duplicate concurrent loads or inits.
   - Frequency capping prevents ad spam by requiring 3 distinct user actions and a 45-second cooldown between interstitials, plus a 90-second post-reward grace period.
   - When an ad is not ready or conditions are not met, `onProceed()` is called synchronously without blocking navigation.
   - Rewarded ads strictly require `COMPLETED` state; skipped or failed ads do not award benefits.
   - All UI callbacks are dispatched on Android's MainLooper. (Observation 6)
7. **Clean Compilation**: Re-running compilation with `--rerun-tasks` confirms clean compilation of all 16 Gradle tasks with exit code 0. (Observation 8)

---

## 3. Adversarial Challenges & Findings

### [Low / Non-blocking] Finding 1: Non-atomic increment on `actionCount`
- **Location**: `UnityAdsManager.kt:46, 167`
- **Observation**: `actionCount` is declared `@Volatile private var actionCount = 0` and incremented via `actionCount++`. In Java/Kotlin bytecode, `actionCount++` is a read-modify-write operation (`getfield`, `iadd`, `putfield`), which is not atomic.
- **Attack Scenario**: If `recordActionAndMaybeShowInterstitial` were called concurrently from multiple background threads, increments could race and be dropped.
- **Blast Radius**: In practice, user interactions in G-Font originate from the main UI thread, so race conditions are improbable.
- **Mitigation**: In a future refactoring or polish pass, switch `actionCount` to `java.util.concurrent.atomic.AtomicInteger` (`actionCount.incrementAndGet()`).

### [Low / Non-blocking] Finding 2: Monotonic time vs Wall-clock time for cooldowns
- **Location**: `UnityAdsManager.kt:168, 326`
- **Observation**: Frequency capping cooldowns compare `System.currentTimeMillis()`.
- **Attack Scenario**: If device system time is manually adjusted backwards by the user or via daylight saving / NTP corrections, `now - lastInterstitialShownAtMs` could evaluate to a negative value, artificially extending the cooldown period.
- **Blast Radius**: Edge-case behavior if users change device time.
- **Mitigation**: Prefer `android.os.SystemClock.elapsedRealtime()` for interval and cooldown calculations as it is strictly monotonic and counts elapsed time including deep sleep.

### [Low / Non-blocking] Finding 3: Activity lifecycle guard on full-screen ad display
- **Location**: `UnityAdsManager.kt:193, 296`
- **Observation**: `createBannerView` guards against dead activities with `if (activity.isFinishing || activity.isDestroyed) return null`. However, `recordActionAndMaybeShowInterstitial` and `showRewarded` do not perform this pre-check prior to invoking `UnityAds.show(activity, ...)`.
- **Attack Scenario**: If an activity is finishing or destroyed when a navigation hook fires, `UnityAds.show` may throw or log an error.
- **Mitigation**: The existing `try-catch` block catches `Throwable` and dispatches `proceedOnce()` / `dispatchOnce(onUnavailable)`, so the app will not crash. Adding an explicit `if (activity.isFinishing || activity.isDestroyed)` pre-check in Milestone 2 callers or manager methods provides defense-in-depth.

---

## 4. Coverage & Verified Claims

| Feature / Claim | Verification Method | Result |
|---|---|---|
| Integrity Check | Inspection of source code against facade patterns | PASS (Zero integrity violations) |
| Dependency `unity-ads:4.21.0` | `libs.versions.toml` & `app/build.gradle.kts` inspection | PASS |
| BuildConfig Fields (`800432785`, test mode) | `BuildConfig.java` inspection | PASS |
| ProGuard Keep Rules | `app/proguard-rules.pro` inspection | PASS |
| Manifest Permission `AD_ID` | `app/src/main/AndroidManifest.xml` inspection | PASS |
| Dashboard Placement IDs | `UnityAdsConfig.kt` inspection | PASS |
| Thread Safety & Preloading | `UnityAdsManager.kt` inspection | PASS |
| Frequency Capping (45s, 3 actions, 90s grace) | `UnityAdsManager.kt` inspection | PASS |
| Rewarded Completion Logic | `UnityAdsManager.kt` inspection | PASS |
| Application Startup Init | `GFontApplication.kt` inspection | PASS |
| Clean Compilation | `.\gradlew compileDebugKotlin --rerun-tasks` | PASS (Exit code 0, 16 tasks executed) |

---

## 5. Conclusion

Milestone 1 is **APPROVED**. The ads foundation is sound, strictly adheres to the requested live dashboard credentials, maintains non-blocking UI guarantees, and compiles without errors. The project is ready for Milestone 2 (Jetpack Compose UI integration, `UnityBannerAd.kt`, and `MainActivity.kt` hooks).

---

## 6. Verification Method

To independently re-verify this milestone:
1. **Compile Kotlin sources**:
   ```powershell
   .\gradlew compileDebugKotlin --rerun-tasks
   ```
   *Expected Result*: `BUILD SUCCESSFUL` with exit code 0.
2. **Inspect generated BuildConfig**:
   Check `app/build/generated/source/buildConfig/debug/app/gfont/andriod/BuildConfig.java`:
   - `UNITY_GAME_ID` == `"800432785"`
   - `UNITY_ADS_TEST_MODE` == `true`
3. **Verify placement IDs**:
   Check `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsConfig.kt`:
   - `BANNER_PLACEMENT_ID` == `"BP_Banner_Android"`
   - `INTERSTITIAL_PLACEMENT_ID` == `"BP_Interstitial_Android"`
   - `REWARDED_PLACEMENT_ID` == `"BP_Rewarded_Android"`
