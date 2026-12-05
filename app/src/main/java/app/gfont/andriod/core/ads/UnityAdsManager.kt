package app.gfont.andriod.core.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import app.gfont.andriod.core.billing.RevenueCatManager
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsLoadOptions
import com.unity3d.ads.UnityAdsShowOptions
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Singleton manager orchestrating Pure Unity Ads SDK lifecycle (Initialization,
 * Banner visibility state, Interstitial frequency-capped display, and Rewarded Ads).
 */
object UnityAdsManager {
    private const val TAG = "UnityAdsManager"

    private val mainHandler = Handler(Looper.getMainLooper())
    private val isInitializing = AtomicBoolean(false)
    private val isLoadingInterstitial = AtomicBoolean(false)
    private val isLoadingRewarded = AtomicBoolean(false)

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _isInterstitialLoaded = MutableStateFlow(false)
    val isInterstitialLoaded: StateFlow<Boolean> = _isInterstitialLoaded.asStateFlow()

    private val _isRewardedLoaded = MutableStateFlow(false)
    val isRewardedLoaded: StateFlow<Boolean> = _isRewardedLoaded.asStateFlow()

    private val _isBannerLoaded = MutableStateFlow(false)
    val isBannerLoaded: StateFlow<Boolean> = _isBannerLoaded.asStateFlow()

    private val actionCount = AtomicInteger(0)

    @Volatile
    private var lastInterstitialShownAtMs = 0L

    @Volatile
    private var lastRewardedCompletedAtMs = 0L

    @Volatile
    private var configuredGameId: String = ""

    @Volatile
    private var configuredTestMode: Boolean = true

    fun initialize(context: Context, gameId: String, testMode: Boolean) {
        if (gameId.isBlank()) {
            Log.w(TAG, "Unity Ads Game ID is blank; skipping initialization")
            return
        }
        if (_isInitialized.value || UnityAds.isInitialized) {
            _isInitialized.value = true
            preloadAll()
            return
        }
        if (!isInitializing.compareAndSet(false, true)) {
            return
        }

        configuredGameId = gameId
        configuredTestMode = testMode

        try {
            UnityAds.initialize(
                context.applicationContext,
                gameId,
                testMode,
                object : IUnityAdsInitializationListener {
                    override fun onInitializationComplete() {
                        Log.d(TAG, "Unity Ads initialized (testMode=$testMode)")
                        isInitializing.set(false)
                        _isInitialized.value = true
                        preloadAll()
                    }

                    override fun onInitializationFailed(
                        error: UnityAds.UnityAdsInitializationError?,
                        message: String?
                    ) {
                        Log.e(TAG, "Unity Ads init failed: $error - $message")
                        isInitializing.set(false)
                        _isInitialized.value = false
                    }
                }
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Exception initializing Unity Ads", t)
            isInitializing.set(false)
        }
    }

    /**
     * Retries initialization if a previous attempt failed (e.g. device started offline).
     */
    fun ensureInitialized(context: Context) {
        if (!_isInitialized.value && configuredGameId.isNotBlank()) {
            initialize(context, configuredGameId, configuredTestMode)
        } else if (_isInitialized.value) {
            preloadAll()
        }
    }

    fun preloadAll() {
        loadInterstitial()
        loadRewarded()
    }

    fun setBannerLoaded(loaded: Boolean) {
        _isBannerLoaded.value = loaded
    }

    fun loadInterstitial(placementId: String = UnityAdsConfig.INTERSTITIAL_PLACEMENT_ID) {
        if (!_isInitialized.value || _isInterstitialLoaded.value) return
        if (!isLoadingInterstitial.compareAndSet(false, true)) return

        try {
            UnityAds.load(
                placementId,
                UnityAdsLoadOptions(),
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(loadedPlacementId: String?) {
                        Log.d(TAG, "Interstitial loaded: $loadedPlacementId")
                        isLoadingInterstitial.set(false)
                        _isInterstitialLoaded.value = true
                    }

                    override fun onUnityAdsFailedToLoad(
                        failedPlacementId: String?,
                        error: UnityAds.UnityAdsLoadError?,
                        message: String?
                    ) {
                        Log.w(TAG, "Interstitial failed to load ($failedPlacementId): $error - $message")
                        isLoadingInterstitial.set(false)
                        _isInterstitialLoaded.value = false
                    }
                }
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Exception loading interstitial", t)
            isLoadingInterstitial.set(false)
        }
    }

    /**
     * Records a navigation/interaction action and displays a frequency-capped interstitial ad
     * if thresholds are met and an ad is ready. Guarantees [onProceed] executes once.
     */
    fun recordActionAndMaybeShowInterstitial(
        activity: Activity,
        placementId: String = UnityAdsConfig.INTERSTITIAL_PLACEMENT_ID,
        onProceed: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            runOnMainThread(onProceed)
            return
        }

        if (!RevenueCatManager.canShowAds()) {
            runOnMainThread(onProceed)
            return
        }

        val currentCount = actionCount.incrementAndGet()
        val now = System.currentTimeMillis()
        val cooldownElapsed = (now - lastInterstitialShownAtMs) >= UnityAdsConfig.INTERSTITIAL_COOLDOWN_MS
        val rewardGraceElapsed = (now - lastRewardedCompletedAtMs) >= UnityAdsConfig.POST_REWARD_INTERSTITIAL_GRACE_MS
        val countReached = currentCount >= UnityAdsConfig.MIN_ACTIONS_BETWEEN_INTERSTITIALS

        if (!_isInitialized.value || !_isInterstitialLoaded.value || !countReached || !cooldownElapsed || !rewardGraceElapsed) {
            if (_isInitialized.value && !_isInterstitialLoaded.value) {
                loadInterstitial(placementId)
            }
            runOnMainThread(onProceed)
            return
        }

        actionCount.set(0)
        _isInterstitialLoaded.value = false
        lastInterstitialShownAtMs = now

        val proceeded = AtomicBoolean(false)
        fun proceedOnce() {
            if (proceeded.compareAndSet(false, true)) {
                runOnMainThread(onProceed)
            }
        }

        try {
            UnityAds.show(
                activity,
                placementId,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowFailure(
                        failedId: String?,
                        error: UnityAds.UnityAdsShowError?,
                        message: String?
                    ) {
                        Log.w(TAG, "Interstitial show failure ($failedId): $error - $message")
                        loadInterstitial(placementId)
                        proceedOnce()
                    }

                    override fun onUnityAdsShowStart(startedId: String?) {
                        Log.d(TAG, "Interstitial show started: $startedId")
                    }

                    override fun onUnityAdsShowClick(clickedId: String?) {
                        Log.d(TAG, "Interstitial clicked: $clickedId")
                    }

                    override fun onUnityAdsShowComplete(
                        completedId: String?,
                        state: UnityAds.UnityAdsShowCompletionState?
                    ) {
                        Log.d(TAG, "Interstitial completed ($completedId): $state")
                        loadInterstitial(placementId)
                        proceedOnce()
                    }
                }
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Exception showing interstitial", t)
            loadInterstitial(placementId)
            proceedOnce()
        }
    }

    fun loadRewarded(placementId: String = UnityAdsConfig.REWARDED_PLACEMENT_ID) {
        if (!_isInitialized.value || _isRewardedLoaded.value) return
        if (!isLoadingRewarded.compareAndSet(false, true)) return

        try {
            UnityAds.load(
                placementId,
                UnityAdsLoadOptions(),
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(loadedPlacementId: String?) {
                        Log.d(TAG, "Rewarded ad loaded: $loadedPlacementId")
                        isLoadingRewarded.set(false)
                        _isRewardedLoaded.value = true
                    }

                    override fun onUnityAdsFailedToLoad(
                        failedPlacementId: String?,
                        error: UnityAds.UnityAdsLoadError?,
                        message: String?
                    ) {
                        Log.w(TAG, "Rewarded ad failed to load ($failedPlacementId): $error - $message")
                        isLoadingRewarded.set(false)
                        _isRewardedLoaded.value = false
                    }
                }
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Exception loading rewarded ad", t)
            isLoadingRewarded.set(false)
        }
    }

    /**
     * Shows a Rewarded Video Ad.
     * - [onRewardEarned]: invoked only when the user completes watching the ad.
     * - [onSkipped]: invoked if the user closes/skips the ad early.
     * - [onUnavailable]: invoked if no ad was loaded or showing failed so caller can fall back gracefully.
     */
    fun showRewarded(
        activity: Activity,
        placementId: String = UnityAdsConfig.REWARDED_PLACEMENT_ID,
        onRewardEarned: () -> Unit,
        onSkipped: () -> Unit = {},
        onUnavailable: () -> Unit = {}
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            runOnMainThread(onUnavailable)
            return
        }

        if (!RevenueCatManager.canShowAds()) {
            runOnMainThread(onRewardEarned)
            return
        }

        if (!_isInitialized.value || !_isRewardedLoaded.value) {
            if (_isInitialized.value) {
                loadRewarded(placementId)
            }
            runOnMainThread(onUnavailable)
            return
        }

        _isRewardedLoaded.value = false
        val handled = AtomicBoolean(false)

        fun dispatchOnce(callback: () -> Unit) {
            if (handled.compareAndSet(false, true)) {
                runOnMainThread(callback)
            }
        }

        try {
            UnityAds.show(
                activity,
                placementId,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowFailure(
                        failedId: String?,
                        error: UnityAds.UnityAdsShowError?,
                        message: String?
                    ) {
                        Log.w(TAG, "Rewarded show failure ($failedId): $error - $message")
                        loadRewarded(placementId)
                        dispatchOnce(onUnavailable)
                    }

                    override fun onUnityAdsShowStart(startedId: String?) {
                        Log.d(TAG, "Rewarded ad started: $startedId")
                    }

                    override fun onUnityAdsShowClick(clickedId: String?) {
                        Log.d(TAG, "Rewarded ad clicked: $clickedId")
                    }

                    override fun onUnityAdsShowComplete(
                        completedId: String?,
                        state: UnityAds.UnityAdsShowCompletionState?
                    ) {
                        Log.d(TAG, "Rewarded ad completed ($completedId): $state")
                        loadRewarded(placementId)
                        if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                            lastRewardedCompletedAtMs = System.currentTimeMillis()
                            dispatchOnce(onRewardEarned)
                        } else {
                            dispatchOnce(onSkipped)
                        }
                    }
                }
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Exception showing rewarded ad", t)
            loadRewarded(placementId)
            dispatchOnce(onUnavailable)
        }
    }

    /**
     * Shows an interstitial ad if frequency capping conditions are met, otherwise proceeds directly.
     * Convenience method delegating to [recordActionAndMaybeShowInterstitial].
     */
    fun showInterstitial(
        activity: Activity,
        onAdDismissed: () -> Unit
    ) {
        recordActionAndMaybeShowInterstitial(
            activity = activity,
            placementId = UnityAdsConfig.INTERSTITIAL_PLACEMENT_ID,
            onProceed = onAdDismissed
        )
    }

    /**
     * Shows a rewarded ad. Convenience overload with [onRewardGranted] and [onAdDismissed].
     */
    fun showRewarded(
        activity: Activity,
        onRewardGranted: () -> Unit,
        onAdDismissed: () -> Unit
    ) {
        showRewarded(
            activity = activity,
            placementId = UnityAdsConfig.REWARDED_PLACEMENT_ID,
            onRewardEarned = {
                onRewardGranted()
                onAdDismissed()
            },
            onSkipped = onAdDismissed,
            onUnavailable = onAdDismissed
        )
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

        val bannerSize = UnityBannerSize(
            UnityAdsConfig.BANNER_WIDTH,
            UnityAdsConfig.BANNER_HEIGHT
        )
        val bannerView = BannerView(
            activity,
            UnityAdsConfig.BANNER_PLACEMENT_ID,
            bannerSize
        )
        listener?.let { bannerView.listener = it }
        return bannerView
    }

    private fun runOnMainThread(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }
}

