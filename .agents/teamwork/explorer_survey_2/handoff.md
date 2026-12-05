# Survey & Core Ads Architecture Handoff Report: Application Lifecycle & Unity Ads Manager

## 1. Observation

### 1.1 Application Lifecycle & Current Structure
- **Application Class**: `app/src/main/java/app/gfont/andriod/GFontApplication.kt`
  ```kotlin
  package app.gfont.andriod

  import android.app.Application
  import app.gfont.andriod.core.crash.CrashHandler

  class GFontApplication : Application() {
      override fun onCreate() {
          super.onCreate()
          CrashHandler.install(this)
      }
  }
  ```
  `GFontApplication` runs on process startup before any Activity or Service. Currently, only `CrashHandler.install(this)` is called in `onCreate()`.
- **Existing `core` Package Layout** (`app/src/main/java/app/gfont/andriod/core/`):
  Subpackages include:
  - `crash/CrashHandler.kt`: Uncaught exception handling, singleton pattern with `install(context)`.
  - `database/`: Room database, DAO, entities, converters.
  - `download/`: `FontDownloadManager.kt`, `IconDownloadManager.kt` handling WorkManager downloads.
  - `engine/`: Typeface and variable axis engines.
  - `network/`: Retrofit, OkHttp, `NetworkMonitor.kt`, `FontLoaderHelper.kt`.
  - `review/InAppReviewManager.kt`: Uses `SharedPreferences` for action counts (`user_action_count`) and cooldown timestamp (`last_review_timestamp`).
  - `security/`: `ApiKeyProvider.kt`, `RateLimitInterceptor.kt`.
  - `theme/`: Compose theme, design tokens.
  - `update/InAppUpdateManager.kt`: Google Play in-app updates manager.
  **Ads Infrastructure Status**: No ads package or classes currently exist under `core/ads`.
- **Startup Timeline & Lead Time**:
  In `app/src/main/java/app/gfont/andriod/ui/screens/splash/SplashScreen.kt` (lines 61-84):
  `SplashScreen` executes asynchronous pre-caching of top 10 fonts and features a cinematic delay of `delay(2000)`. This provides a guaranteed ~2-3 second window during application cold start during which Unity Ads SDK can initialize and preload ads without competing for user attention or blocking the UI thread.
- **Manifest Permissions**:
  `app/src/main/AndroidManifest.xml` already requests:
  - `android.permission.INTERNET` (line 5)
  - `android.permission.ACCESS_NETWORK_STATE` (line 6)
  Both are prerequisites for Unity Ads SDK operation.

### 1.2 Unity Ads SDK Android APIs (`com.unity3d.ads:unity-ads:4.12.5`)
Direct inspection of official Unity Ads 4.x Android SDK architecture reveals the following contracts:
1. **Entry Point & Initialization**:
   - Class: `com.unity3d.ads.UnityAds`
   - Method: `UnityAds.initialize(context: Context, gameId: String, testMode: Boolean, initializationListener: IUnityAdsInitializationListener)`
   - Interface: `com.unity3d.ads.IUnityAdsInitializationListener`
     - `fun onInitializationComplete()`
     - `fun onInitializationFailed(error: UnityAds.UnityAdsInitializationError, message: String)`
   - Status Query: `UnityAds.isInitialized(): Boolean`
2. **Ad Preloading**:
   - Method: `UnityAds.load(placementId: String, loadListener: IUnityAdsLoadListener)` or `UnityAds.load(placementId: String, loadOptions: UnityAdsLoadOptions, loadListener: IUnityAdsLoadListener)`
   - Interface: `com.unity3d.ads.IUnityAdsLoadListener`
     - `fun onUnityAdsAdLoaded(placementId: String)`
     - `fun onUnityAdsFailedToLoad(placementId: String, error: UnityAds.UnityAdsLoadError, message: String)`
3. **Ad Presentation & Playback**:
   - Method: `UnityAds.show(activity: Activity, placementId: String, showOptions: UnityAdsShowOptions, showListener: IUnityAdsShowListener)`
   - Interface: `com.unity3d.ads.IUnityAdsShowListener`
     - `fun onUnityAdsShowStart(placementId: String)`
     - `fun onUnityAdsShowClick(placementId: String)`
     - `fun onUnityAdsShowFailure(placementId: String, error: UnityAds.UnityAdsShowError, message: String)`
     - `fun onUnityAdsShowComplete(placementId: String, state: UnityAds.UnityAdsShowCompletionState)`
4. **Completion States**:
   - `UnityAds.UnityAdsShowCompletionState.COMPLETED`: The ad was watched to the end. For Rewarded ads, reward must be granted.
   - `UnityAds.UnityAdsShowCompletionState.SKIPPED`: The user skipped before completion. For Rewarded ads, reward must NOT be granted.
5. **Banner Ads**:
   - Class: `com.unity3d.services.banners.BannerView`
   - Sizing: `com.unity3d.services.banners.UnityBannerSize(width: Int, height: Int)` (standard 320x50)
   - Listener: `com.unity3d.services.banners.BannerView.IListener`
     - `fun onBannerLoaded(bannerAdView: BannerView)`
     - `fun onBannerClick(bannerAdView: BannerView)`
     - `fun onBannerFailedToLoad(bannerAdView: BannerView, error: BannerErrorInfo)`
     - `fun onBannerLeftApplication(bannerAdView: BannerView)`
   - Destruction: `bannerView.destroy()` must be invoked to release webview memory and event handlers.

---

## 2. Logic Chain

1. **Initialization Placement**:
   - `GFontApplication.onCreate()` is the earliest lifecycle hook in an Android app.
   - Initializing `UnityAdsManager` inside `GFontApplication.onCreate()` guarantees that initialization starts concurrently with the 2-second splash screen (`SplashScreen.kt:82`).
   - By the time the user enters `FontsCatalogScreen` or opens a `FontDetailScreen`, the SDK is initialized and interstitial/rewarded units are already cached in memory, preventing playback latency.
   - Passing `applicationContext` avoids leaking any Activity context.

2. **Thread Safety & Concurrency Control**:
   - Unity Ads callbacks (`IUnityAdsInitializationListener`, `IUnityAdsLoadListener`, `IUnityAdsShowListener`) are invoked from background worker threads created by the SDK.
   - State management requires atomic primitives:
     - `AtomicBoolean` for `isInitialized`, `isInitializing`, `isInterstitialLoaded`, `isInterstitialLoading`, `isRewardedLoaded`, `isRewardedLoading`.
     - `AtomicInteger` for `actionCounter`.
     - `AtomicLong` for `lastInterstitialShowTime`.
   - All client callbacks (`onAdDismissed`, `onRewardGranted`, `onFailed`) must be dispatched to the Android Main Looper (`Handler(Looper.getMainLooper()).post { ... }`) to ensure Compose state updates and Activity UI changes do not throw `CalledFromWrongThreadException`.

3. **Smart Frequency Capping & UX Protection**:
   - Interstitials can cause severe user churn and violate Google Play policy if shown abruptly or too frequently.
   - Two-tier gating protects user experience:
     - **Time Cooldown**: Minimum 45,000 ms (45 seconds) between interstitial ad showings.
     - **Action Counter**: Minimum 3 qualifying user actions (e.g., viewing font details, toggling favorite, downloading) between interstitials.
   - Counter and timestamp are persisted in `SharedPreferences` (`gfont_ads_prefs`) matching the established architectural pattern in `InAppReviewManager.kt`. This prevents ad spam even if the app process restarts.
   - If frequency conditions are not met or the ad is not ready, `showInterstitial()` must immediately execute `onAdDismissed()` without delay, ensuring user interactions never hang or freeze.

4. **Auto-Preload Architecture**:
   - An ad should always be cached in memory prior to being needed.
   - Immediately upon `onInitializationComplete()`, `UnityAdsManager` triggers `preloadAll()`, which calls `loadInterstitial()` and `loadRewarded()`.
   - When an ad completes (`onUnityAdsShowComplete`) or fails to show (`onUnityAdsShowFailure`), `UnityAdsManager` marks `isLoaded = false` and automatically re-triggers `load()` for that placement.
   - The loading flag (`isInterstitialLoading` / `isRewardedLoading`) uses `compareAndSet(false, true)` to ensure duplicate concurrent load requests are discarded.

5. **Completion State Handling for Rewarded Ads**:
   - For Rewarded ads, users expect a reward in exchange for viewing the complete video.
   - In `onUnityAdsShowComplete(placementId, state)`:
     - If `state == UnityAds.UnityAdsShowCompletionState.COMPLETED`: Call `onRewardGranted()` on the main thread, increment total completed rewards in `SharedPreferences`, and call `onAdDismissed()`.
     - If `state == UnityAds.UnityAdsShowCompletionState.SKIPPED`: Do NOT invoke `onRewardGranted()`. Invoke `onAdDismissed()`.
   - In both cases, trigger background reloading so the next rewarded opportunity is ready.

6. **Defensive Fail-Safe Execution**:
   - All calls to `UnityAds.initialize()`, `UnityAds.load()`, and `UnityAds.show()` are wrapped in `try / catch (e: Throwable)` blocks.
   - If the host Activity is finishing or destroyed (`activity.isFinishing || activity.isDestroyed`), show calls immediately abort and invoke dismiss callbacks to prevent window token crashes.
   - The user's intended action (`onAdDismissed`) is guaranteed to fire in all failure or error branches.

---

## 3. Caveats

1. **Test Game ID vs Production Credentials**:
   - Default test Game ID `5732145` serves test ads with test banners. When deploying to production, `UNITY_GAME_ID` must be configured in `local.properties` (or CI environment) and `UNITY_ADS_TEST_MODE=false`.
2. **Activity Requirement for Full-Screen Ads**:
   - `UnityAds.show()` strictly requires an active, foreground `Activity` context (not `Application` or `ContextWrapper`). Jetpack Compose composables must obtain the current activity via `LocalContext.current as? Activity` or receive it from the parent screen.
3. **Banner Container Resizing**:
   - While Interstitial and Rewarded ads are managed purely via `UnityAdsManager`, Banner ads require an Android `View` (`BannerView`). `UnityAdsManager` provides a factory method `createBannerView(activity, listener)`, while the Jetpack Compose lifecycle wrapper (`UnityBannerAd.kt`) is surveyed by Explorer 3.
4. **Ad Blocker / Offline Handling**:
   - On devices with active network blockers or zero internet connection, `onInitializationFailed` or `onUnityAdsFailedToLoad` will trigger. `UnityAdsManager` fails silently without interrupting app functionality, allowing the app to run completely offline.

---

## 4. Conclusion & Concrete Architectural Specifications

### 4.1 Modifications to `app/src/main/java/app/gfont/andriod/GFontApplication.kt`

```kotlin
package app.gfont.andriod

import android.app.Application
import app.gfont.andriod.core.ads.UnityAdsConfig
import app.gfont.andriod.core.ads.UnityAdsManager
import app.gfont.andriod.core.crash.CrashHandler

class GFontApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this)

        // Initialize Unity Ads SDK globally with graceful fallback
        val gameId = if (BuildConfig.UNITY_GAME_ID.isNotBlank()) {
            BuildConfig.UNITY_GAME_ID
        } else {
            UnityAdsConfig.DEFAULT_TEST_GAME_ID
        }
        val testMode = BuildConfig.UNITY_ADS_TEST_MODE

        UnityAdsManager.initialize(
            context = this,
            gameId = gameId,
            testMode = testMode
        )
    }
}
```

---

### 4.2 Exact Specification: `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsConfig.kt`

```kotlin
package app.gfont.andriod.core.ads

/**
 * Configuration constants and default values for Unity Ads integration.
 */
object UnityAdsConfig {

    // Default Test Game ID provided by Unity for Android testing
    const val DEFAULT_TEST_GAME_ID = "5732145"
    const val DEFAULT_TEST_MODE = true

    // Standard Unity Ads Android Placement IDs
    const val BANNER_PLACEMENT_ID = "Banner_Android"
    const val INTERSTITIAL_PLACEMENT_ID = "Interstitial_Android"
    const val REWARDED_PLACEMENT_ID = "Rewarded_Android"

    // Frequency Capping & UX Guardrails
    const val MIN_ACTIONS_BETWEEN_INTERSTITIALS = 3
    const val INTERSTITIAL_COOLDOWN_MS = 45_000L // 45 seconds minimum between interstitials

    // Banner Dimensions (Standard 320x50 dp)
    const val BANNER_WIDTH = 320
    const val BANNER_HEIGHT = 50

    // SharedPreferences Persistence Keys
    const val PREFS_NAME = "gfont_ads_prefs"
    const val KEY_LAST_INTERSTITIAL_TIME = "last_interstitial_show_time"
    const val KEY_ACTION_COUNTER = "interstitial_action_counter"
    const val KEY_TOTAL_REWARDS_EARNED = "total_rewards_earned"

    /**
     * Resolves the effective Game ID, falling back to [DEFAULT_TEST_GAME_ID] if blank.
     */
    fun getEffectiveGameId(configuredGameId: String?): String {
        return if (!configuredGameId.isNullOrBlank()) configuredGameId else DEFAULT_TEST_GAME_ID
    }
}
```

---

### 4.3 Exact Specification: `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsManager.kt`

```kotlin
package app.gfont.andriod.core.ads

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.util.Log
import app.gfont.andriod.BuildConfig
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsLoadOptions
import com.unity3d.ads.UnityAdsShowOptions
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Central singleton manager for Unity Ads across the G-Font application.
 *
 * Responsibilities:
 * - Thread-safe, idempotent initialization during application startup.
 * - Automatic preloading and cached pool management for Interstitial and Rewarded ads.
 * - Smart frequency capping (cooldown + action threshold) for Interstitials to protect UX.
 * - Completion state validation for Rewarded ads (granting rewards only on COMPLETED).
 * - Safe banner creation helper with lifecycle management.
 * - Non-blocking fail-safes guaranteeing client callbacks always execute on the Main thread.
 */
object UnityAdsManager {

    private const val TAG = "UnityAdsManager"

    // Thread-safe state flags
    private val isInitialized = AtomicBoolean(false)
    private val isInitializing = AtomicBoolean(false)

    private val isInterstitialLoaded = AtomicBoolean(false)
    private val isInterstitialLoading = AtomicBoolean(false)

    private val isRewardedLoaded = AtomicBoolean(false)
    private val isRewardedLoading = AtomicBoolean(false)

    // Frequency capping counters
    private val actionCounter = AtomicInteger(0)
    private val lastInterstitialShowTime = AtomicLong(0L)

    private val mainHandler = Handler(Looper.getMainLooper())
    private var appContext: Context? = null
    private var sharedPrefs: SharedPreferences? = null

    // Public state accessors
    val initialized: Boolean get() = isInitialized.get()
    val interstitialReady: Boolean get() = isInterstitialLoaded.get()
    val rewardedReady: Boolean get() = isRewardedLoaded.get()
    val currentActionCount: Int get() = actionCounter.get()

    /**
     * Time in milliseconds remaining before the next interstitial ad is eligible to show.
     */
    val cooldownRemainingMs: Long
        get() {
            val elapsed = System.currentTimeMillis() - lastInterstitialShowTime.get()
            val remaining = UnityAdsConfig.INTERSTITIAL_COOLDOWN_MS - elapsed
            return if (remaining > 0L) remaining else 0L
        }

    /**
     * Initializes the Unity Ads SDK.
     * Safe to call from [android.app.Application.onCreate] or an Activity.
     * Idempotent: subsequent calls return immediately.
     */
    fun initialize(
        context: Context,
        gameId: String = BuildConfig.UNITY_GAME_ID,
        testMode: Boolean = BuildConfig.UNITY_ADS_TEST_MODE,
        onComplete: (() -> Unit)? = null,
        onFailed: ((error: UnityAds.UnityAdsInitializationError, message: String) -> Unit)? = null
    ) {
        if (isInitialized.get()) {
            Log.d(TAG, "Unity Ads already initialized.")
            onComplete?.let { runOnMainThread(it) }
            return
        }

        if (!isInitializing.compareAndSet(false, true)) {
            Log.d(TAG, "Unity Ads initialization already in progress.")
            return
        }

        val app = context.applicationContext
        appContext = app

        // Restore persisted frequency capping state
        try {
            val prefs = app.getSharedPreferences(UnityAdsConfig.PREFS_NAME, Context.MODE_PRIVATE)
            sharedPrefs = prefs
            actionCounter.set(prefs.getInt(UnityAdsConfig.KEY_ACTION_COUNTER, 0))
            lastInterstitialShowTime.set(prefs.getLong(UnityAdsConfig.KEY_LAST_INTERSTITIAL_TIME, 0L))
        } catch (e: Throwable) {
            Log.w(TAG, "Failed to load ads preferences: ${e.message}")
        }

        val effectiveGameId = UnityAdsConfig.getEffectiveGameId(gameId)
        Log.i(TAG, "Initializing Unity Ads SDK: gameId=$effectiveGameId, testMode=$testMode")

        try {
            UnityAds.initialize(
                app,
                effectiveGameId,
                testMode,
                object : IUnityAdsInitializationListener {
                    override fun onInitializationComplete() {
                        isInitialized.set(true)
                        isInitializing.set(false)
                        Log.i(TAG, "Unity Ads SDK initialized successfully. Preloading ads...")

                        // Immediately preload interstitial and rewarded placements
                        preloadAll()

                        onComplete?.let { runOnMainThread(it) }
                    }

                    override fun onInitializationFailed(
                        error: UnityAds.UnityAdsInitializationError,
                        message: String
                    ) {
                        isInitialized.set(false)
                        isInitializing.set(false)
                        Log.e(TAG, "Unity Ads SDK initialization failed: [$error] $message")
                        onFailed?.let { cb -> runOnMainThread { cb(error, message) } }
                    }
                }
            )
        } catch (e: Throwable) {
            isInitialized.set(false)
            isInitializing.set(false)
            Log.e(TAG, "Exception during UnityAds.initialize", e)
            onFailed?.let { cb ->
                runOnMainThread {
                    cb(UnityAds.UnityAdsInitializationError.INTERNAL_ERROR, e.message ?: "Exception")
                }
            }
        }
    }

    /**
     * Preloads both Interstitial and Rewarded ads concurrently in the background.
     */
    fun preloadAll() {
        loadInterstitial()
        loadRewarded()
    }

    /**
     * Preloads the Interstitial ad placement if not already cached or loading.
     */
    fun loadInterstitial() {
        if (!isInitialized.get()) {
            Log.w(TAG, "Cannot load Interstitial: SDK not yet initialized.")
            return
        }
        if (isInterstitialLoaded.get()) {
            Log.d(TAG, "Interstitial ad already cached and ready.")
            return
        }
        if (!isInterstitialLoading.compareAndSet(false, true)) {
            Log.d(TAG, "Interstitial ad is already loading.")
            return
        }

        Log.d(TAG, "Loading Interstitial ad: ${UnityAdsConfig.INTERSTITIAL_PLACEMENT_ID}")
        try {
            UnityAds.load(
                UnityAdsConfig.INTERSTITIAL_PLACEMENT_ID,
                UnityAdsLoadOptions(),
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        isInterstitialLoaded.set(true)
                        isInterstitialLoading.set(false)
                        Log.i(TAG, "Interstitial ad loaded successfully: $placementId")
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        isInterstitialLoaded.set(false)
                        isInterstitialLoading.set(false)
                        Log.w(TAG, "Interstitial ad failed to load: $placementId - [$error] $message")
                    }
                }
            )
        } catch (e: Throwable) {
            isInterstitialLoaded.set(false)
            isInterstitialLoading.set(false)
            Log.e(TAG, "Exception loading Interstitial ad", e)
        }
    }

    /**
     * Preloads the Rewarded ad placement if not already cached or loading.
     */
    fun loadRewarded() {
        if (!isInitialized.get()) {
            Log.w(TAG, "Cannot load Rewarded: SDK not yet initialized.")
            return
        }
        if (isRewardedLoaded.get()) {
            Log.d(TAG, "Rewarded ad already cached and ready.")
            return
        }
        if (!isRewardedLoading.compareAndSet(false, true)) {
            Log.d(TAG, "Rewarded ad is already loading.")
            return
        }

        Log.d(TAG, "Loading Rewarded ad: ${UnityAdsConfig.REWARDED_PLACEMENT_ID}")
        try {
            UnityAds.load(
                UnityAdsConfig.REWARDED_PLACEMENT_ID,
                UnityAdsLoadOptions(),
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        isRewardedLoaded.set(true)
                        isRewardedLoading.set(false)
                        Log.i(TAG, "Rewarded ad loaded successfully: $placementId")
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        isRewardedLoaded.set(false)
                        isRewardedLoading.set(false)
                        Log.w(TAG, "Rewarded ad failed to load: $placementId - [$error] $message")
                    }
                }
            )
        } catch (e: Throwable) {
            isRewardedLoaded.set(false)
            isRewardedLoading.set(false)
            Log.e(TAG, "Exception loading Rewarded ad", e)
        }
    }

    /**
     * Increments the user action counter towards the interstitial frequency cap.
     * Persists updated counter to [SharedPreferences].
     * @return The updated action counter value.
     */
    fun recordAction(): Int {
        val count = actionCounter.incrementAndGet()
        persistPref { it.putInt(UnityAdsConfig.KEY_ACTION_COUNTER, count) }
        Log.d(TAG, "Recorded user action: currentCount=$count / threshold=${UnityAdsConfig.MIN_ACTIONS_BETWEEN_INTERSTITIALS}")

        // Opportunistic reload if cache was consumed
        if (!isInterstitialLoaded.get() && !isInterstitialLoading.get()) {
            loadInterstitial()
        }
        return count
    }

    /**
     * Evaluates whether an interstitial ad can be displayed based on:
     * 1. SDK initialization status
     * 2. Ad cache readiness
     * 3. Action count threshold ([UnityAdsConfig.MIN_ACTIONS_BETWEEN_INTERSTITIALS])
     * 4. Time cooldown ([UnityAdsConfig.INTERSTITIAL_COOLDOWN_MS])
     */
    fun canShowInterstitial(): Boolean {
        if (!isInitialized.get() || !isInterstitialLoaded.get()) {
            return false
        }
        val actionsMet = actionCounter.get() >= UnityAdsConfig.MIN_ACTIONS_BETWEEN_INTERSTITIALS
        val cooldownPassed = (System.currentTimeMillis() - lastInterstitialShowTime.get()) >= UnityAdsConfig.INTERSTITIAL_COOLDOWN_MS
        return actionsMet && cooldownPassed
    }

    /**
     * Displays an Interstitial ad if frequency capping conditions are satisfied.
     * If capping is active or ad is not ready, immediately invokes [onAdDismissed] so user flow is uninterrupted.
     * Automatically triggers background reload upon ad completion.
     */
    fun showInterstitial(
        activity: Activity,
        onAdDismissed: () -> Unit
    ) {
        if (!canShowInterstitial()) {
            Log.d(TAG, "Interstitial skipped (actions=${actionCounter.get()}, cooldownRemaining=${cooldownRemainingMs}ms, ready=${isInterstitialLoaded.get()})")
            runOnMainThread(onAdDismissed)
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            Log.w(TAG, "Activity is finishing or destroyed; aborting showInterstitial.")
            runOnMainThread(onAdDismissed)
            return
        }

        try {
            UnityAds.show(
                activity,
                UnityAdsConfig.INTERSTITIAL_PLACEMENT_ID,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowStart(placementId: String) {
                        Log.i(TAG, "Interstitial ad started: $placementId")
                        // Reset action count and record show timestamp
                        actionCounter.set(0)
                        val now = System.currentTimeMillis()
                        lastInterstitialShowTime.set(now)
                        persistPref {
                            it.putInt(UnityAdsConfig.KEY_ACTION_COUNTER, 0)
                            it.putLong(UnityAdsConfig.KEY_LAST_INTERSTITIAL_TIME, now)
                        }
                    }

                    override fun onUnityAdsShowClick(placementId: String) {
                        Log.d(TAG, "Interstitial ad clicked: $placementId")
                    }

                    override fun onUnityAdsShowComplete(
                        placementId: String,
                        state: UnityAds.UnityAdsShowCompletionState
                    ) {
                        Log.i(TAG, "Interstitial ad completed: $placementId (state=$state)")
                        isInterstitialLoaded.set(false)
                        loadInterstitial() // Auto-preload next ad
                        runOnMainThread(onAdDismissed)
                    }

                    override fun onUnityAdsShowFailure(
                        placementId: String,
                        error: UnityAds.UnityAdsShowError,
                        message: String
                    ) {
                        Log.e(TAG, "Interstitial ad show failed: $placementId - [$error] $message")
                        isInterstitialLoaded.set(false)
                        loadInterstitial() // Recover cache
                        runOnMainThread(onAdDismissed)
                    }
                }
            )
        } catch (e: Throwable) {
            Log.e(TAG, "Exception showing Interstitial ad", e)
            isInterstitialLoaded.set(false)
            loadInterstitial()
            runOnMainThread(onAdDismissed)
        }
    }

    /**
     * Displays a Rewarded ad.
     * [onRewardGranted] is invoked strictly if the user watches the entire ad ([UnityAds.UnityAdsShowCompletionState.COMPLETED]).
     * [onAdDismissed] is always invoked upon finish, skip, failure, or if ad is not ready.
     * Automatically triggers background reload upon ad completion.
     */
    fun showRewarded(
        activity: Activity,
        onRewardGranted: () -> Unit,
        onAdDismissed: () -> Unit = {}
    ) {
        if (!isInitialized.get() || !isRewardedLoaded.get()) {
            Log.w(TAG, "Rewarded ad requested but not ready (init=${isInitialized.get()}, loaded=${isRewardedLoaded.get()})")
            loadRewarded() // Ensure reload is triggered
            runOnMainThread(onAdDismissed)
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            Log.w(TAG, "Activity is finishing or destroyed; aborting showRewarded.")
            runOnMainThread(onAdDismissed)
            return
        }

        try {
            UnityAds.show(
                activity,
                UnityAdsConfig.REWARDED_PLACEMENT_ID,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowStart(placementId: String) {
                        Log.i(TAG, "Rewarded ad started: $placementId")
                    }

                    override fun onUnityAdsShowClick(placementId: String) {
                        Log.d(TAG, "Rewarded ad clicked: $placementId")
                    }

                    override fun onUnityAdsShowComplete(
                        placementId: String,
                        state: UnityAds.UnityAdsShowCompletionState
                    ) {
                        Log.i(TAG, "Rewarded ad completed: $placementId with state: $state")
                        isRewardedLoaded.set(false)
                        loadRewarded() // Auto-preload next rewarded ad

                        if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                            Log.i(TAG, "User completed rewarded ad. Granting reward!")
                            persistPref {
                                val current = sharedPrefs?.getInt(UnityAdsConfig.KEY_TOTAL_REWARDS_EARNED, 0) ?: 0
                                it.putInt(UnityAdsConfig.KEY_TOTAL_REWARDS_EARNED, current + 1)
                            }
                            runOnMainThread(onRewardGranted)
                        } else {
                            Log.d(TAG, "Rewarded ad was skipped or incomplete ($state); no reward granted.")
                        }

                        runOnMainThread(onAdDismissed)
                    }

                    override fun onUnityAdsShowFailure(
                        placementId: String,
                        error: UnityAds.UnityAdsShowError,
                        message: String
                    ) {
                        Log.e(TAG, "Rewarded ad show failed: $placementId - [$error] $message")
                        isRewardedLoaded.set(false)
                        loadRewarded()
                        runOnMainThread(onAdDismissed)
                    }
                }
            )
        } catch (e: Throwable) {
            Log.e(TAG, "Exception showing Rewarded ad", e)
            isRewardedLoaded.set(false)
            loadRewarded()
            runOnMainThread(onAdDismissed)
        }
    }

    /**
     * Factory helper to instantiate and configure a [BannerView].
     * @param activity The host activity context.
     * @param listener Optional listener for banner events.
     * @return Configured [BannerView] or null if activity is destroyed.
     */
    fun createBannerView(
        activity: Activity,
        listener: BannerView.IListener? = null
    ): BannerView? {
        if (activity.isFinishing || activity.isDestroyed) return null

        val bannerSize = UnityBannerSize(UnityAdsConfig.BANNER_WIDTH, UnityAdsConfig.BANNER_HEIGHT)
        val bannerView = BannerView(activity, UnityAdsConfig.BANNER_PLACEMENT_ID, bannerSize)
        listener?.let { bannerView.listener = it }
        return bannerView
    }

    /**
     * Resets frequency capping counters (useful for testing or debug menus).
     */
    fun resetFrequencyCap() {
        actionCounter.set(0)
        lastInterstitialShowTime.set(0L)
        persistPref {
            it.putInt(UnityAdsConfig.KEY_ACTION_COUNTER, 0)
            it.putLong(UnityAdsConfig.KEY_LAST_INTERSTITIAL_TIME, 0L)
        }
    }

    private inline fun persistPref(crossinline block: (SharedPreferences.Editor) -> Unit) {
        sharedPrefs?.let { prefs ->
            try {
                val editor = prefs.edit()
                block(editor)
                editor.apply()
            } catch (e: Throwable) {
                Log.w(TAG, "Failed to persist ad preferences", e)
            }
        }
    }

    private fun runOnMainThread(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action()
        } else {
            mainHandler.post(action)
        }
    }
}
```

---

## 5. Verification Method

1. **Compilation Check**:
   Once dependencies and files are applied in the implementation phase:
   ```powershell
   .\gradlew assembleDebug
   ```
   Must compile with zero errors and resolve all `com.unity3d.ads.*` and `com.unity3d.services.*` symbols.

2. **File Inspection**:
   - Verify `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsConfig.kt` exists and contains correct constants.
   - Verify `app/src/main/java/app/gfont/andriod/core/ads/UnityAdsManager.kt` exists and implements thread-safe methods.
   - Verify `app/src/main/java/app/gfont/andriod/GFontApplication.kt` calls `UnityAdsManager.initialize(this, ...)`.

3. **Runtime & Functional Verification**:
   - Check `Logcat` with filter `tag:UnityAdsManager`:
     - Cold launch:
       ```
       Initializing Unity Ads SDK: gameId=5732145, testMode=true
       Unity Ads SDK initialized successfully. Preloading ads...
       Loading Interstitial ad: Interstitial_Android
       Loading Rewarded ad: Rewarded_Android
       Interstitial ad loaded successfully: Interstitial_Android
       Rewarded ad loaded successfully: Rewarded_Android
       ```
     - User actions:
       - Every font click / download / favorite records an action (`Recorded user action: currentCount=...`).
       - If action count reaches `3` and `45s` cooldown elapsed: `showInterstitial` displays test interstitial ad.
       - If conditions not met: `Interstitial skipped (...)` and flow proceeds immediately with zero lag.
       - Rewarded ad: If completed, reward block executes; if skipped, reward block is bypassed and dismiss callback executes.
