package app.gfont.andriod.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import app.gfont.andriod.core.ads.UnityAdsConfig
import app.gfont.andriod.core.ads.UnityAdsManager
import app.gfont.andriod.core.billing.RevenueCatManager
import app.gfont.andriod.core.theme.LocalThemeState
import app.gfont.andriod.core.theme.ShadcnTheme
import com.unity3d.ads.UnityAds
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize

private const val TAG = "UnityBannerAd"

/**
 * Stable, non-flickering Jetpack Compose wrapper for Unity Ads [BannerView].
 * Loads ONCE when initialized and preserves the banner without rapid refreshing.
 */
@Composable
fun UnityBannerAd(
    modifier: Modifier = Modifier,
    placementId: String = UnityAdsConfig.BANNER_PLACEMENT_ID
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() } ?: return
    val isAdFree by RevenueCatManager.isAdFree.collectAsState()
    val isInitialized by UnityAdsManager.isInitialized.collectAsState()

    if (isAdFree || activity.isFinishing || activity.isDestroyed) {
        return
    }

    var isLoaded by remember { mutableStateOf(false) }
    var bannerViewRef by remember { mutableStateOf<BannerView?>(null) }
    var hasCalledLoad by remember { mutableStateOf(false) }

    // Trigger load ONCE when Unity Ads SDK becomes initialized
    LaunchedEffect(isInitialized, bannerViewRef) {
        val banner = bannerViewRef
        if ((isInitialized || UnityAds.isInitialized) && banner != null && !hasCalledLoad) {
            hasCalledLoad = true
            try {
                banner.load()
            } catch (t: Throwable) {
                Log.w(TAG, "Banner load exception ($placementId): ${t.message}")
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier
                .width(320.dp)
                .height(50.dp),
            factory = { ctx ->
                try {
                    val banner = BannerView(activity, placementId, UnityBannerSize(320, 50)).apply {
                        listener = object : BannerView.IListener {
                            override fun onBannerLoaded(bannerAdView: BannerView) {
                                Log.d(TAG, "Banner successfully loaded ($placementId)")
                                UnityAdsManager.setBannerLoaded(true)
                                isLoaded = true
                            }

                            override fun onBannerFailedToLoad(
                                bannerAdView: BannerView,
                                errorInfo: BannerErrorInfo
                            ) {
                                Log.w(
                                    TAG,
                                    "Banner failed to load ($placementId): ${errorInfo.errorCode} - ${errorInfo.errorMessage}"
                                )
                                UnityAdsManager.setBannerLoaded(false)
                                isLoaded = false
                            }

                            override fun onBannerClick(bannerAdView: BannerView) {}
                            override fun onBannerShown(bannerAdView: BannerView) {
                                isLoaded = true
                            }
                            override fun onBannerLeftApplication(bannerAdView: BannerView) {}
                        }
                    }
                    bannerViewRef = banner
                    if ((isInitialized || UnityAds.isInitialized) && !hasCalledLoad) {
                        hasCalledLoad = true
                        banner.load()
                    }
                    banner
                } catch (t: Throwable) {
                    Log.e(TAG, "Exception creating BannerView ($placementId)", t)
                    UnityAdsManager.setBannerLoaded(false)
                    android.view.View(ctx)
                }
            },
            update = {
                // Intentionally left empty to completely prevent rapid refresh loops on recomposition!
            },
            onRelease = { view ->
                try {
                    if (view is BannerView) {
                        view.listener = null
                        view.destroy()
                    }
                } catch (_: Throwable) {}
                bannerViewRef = null
                hasCalledLoad = false
                isLoaded = false
            }
        )
    }
}

/**
 * Native card-styled ad component that seamlessly blends between font cards on Home, Noto and Detail screens.
 * Uses the exact same [LiquidGlassCard] styling, border, and shadows as [FontCard].
 * Holds a stable card height (~132.dp) and loads ONCE to completely eliminate rapid refreshing and layout jumps.
 */
@Composable
fun NativeAdCard(
    modifier: Modifier = Modifier,
    adIndex: Int = 0,
    placementId: String = UnityAdsConfig.BANNER_PLACEMENT_ID
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() } ?: return
    val isAdFree by RevenueCatManager.isAdFree.collectAsState()
    val isInitialized by UnityAdsManager.isInitialized.collectAsState()

    if (isAdFree || activity.isFinishing || activity.isDestroyed) {
        return
    }

    val isDark = LocalThemeState.current.isDark.value
    var isLoaded by remember { mutableStateOf(false) }
    var bannerViewRef by remember { mutableStateOf<BannerView?>(null) }
    var hasCalledLoad by remember { mutableStateOf(false) }

    // Trigger load ONCE when Unity Ads SDK becomes initialized
    LaunchedEffect(isInitialized, bannerViewRef) {
        val banner = bannerViewRef
        if ((isInitialized || UnityAds.isInitialized) && banner != null && !hasCalledLoad) {
            hasCalledLoad = true
            try {
                banner.load()
            } catch (t: Throwable) {
                Log.w(TAG, "NativeAdCard load exception ($adIndex): ${t.message}")
            }
        }
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // ─── Header: [AD] Sponsored Partner ──────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isDark) Color(0xFF27272A) else Color(0xFFE4E4E7))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "AD",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFE4E4E7) else Color(0xFF27272A)
                        )
                    }
                    Text(
                        text = "Sponsored Typography",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ShadcnTheme.colors.foreground
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "Sponsored Content",
                    tint = ShadcnTheme.colors.mutedForeground,
                    modifier = Modifier.size(16.dp)
                )
            }

            // ─── Ad Display Container: Fixed 50.dp Height ────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    modifier = Modifier
                        .width(320.dp)
                        .height(50.dp),
                    factory = { ctx ->
                        try {
                            val banner = BannerView(activity, placementId, UnityBannerSize(320, 50)).apply {
                                listener = object : BannerView.IListener {
                                    override fun onBannerLoaded(bannerAdView: BannerView) {
                                        Log.d(TAG, "NativeAdCard ($adIndex) successfully loaded")
                                        isLoaded = true
                                    }

                                    override fun onBannerFailedToLoad(
                                        bannerAdView: BannerView,
                                        errorInfo: BannerErrorInfo
                                    ) {
                                        Log.w(
                                            TAG,
                                            "NativeAdCard ($adIndex) failed to load: ${errorInfo.errorCode} - ${errorInfo.errorMessage}"
                                        )
                                        isLoaded = false
                                    }

                                    override fun onBannerClick(bannerAdView: BannerView) {}
                                    override fun onBannerShown(bannerAdView: BannerView) {
                                        isLoaded = true
                                    }
                                    override fun onBannerLeftApplication(bannerAdView: BannerView) {}
                                }
                            }
                            bannerViewRef = banner
                            if ((isInitialized || UnityAds.isInitialized) && !hasCalledLoad) {
                                hasCalledLoad = true
                                banner.load()
                            }
                            banner
                        } catch (t: Throwable) {
                            Log.e(TAG, "Exception in NativeAdCard ($adIndex)", t)
                            android.view.View(ctx)
                        }
                    },
                    update = {
                        // Intentionally left empty to completely prevent rapid refresh loops on recomposition!
                    },
                    onRelease = { view ->
                        try {
                            if (view is BannerView) {
                                view.listener = null
                                view.destroy()
                            }
                        } catch (_: Throwable) {}
                        bannerViewRef = null
                        hasCalledLoad = false
                        isLoaded = false
                    }
                )
            }

            // ─── Footer: Sponsor Note ────────────────────────────────────
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Supports open-source fonts",
                    fontSize = 11.sp,
                    color = ShadcnTheme.colors.mutedForeground
                )
                Text(
                    text = "Verified Partner",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = ShadcnTheme.colors.mutedForeground
                )
            }
        }
    }
}

/**
 * Backward compatibility alias for [NativeAdCard] in catalog grids.
 */
@Composable
fun InlineBannerAd(
    adIndex: Int,
    modifier: Modifier = Modifier,
    placementId: String = UnityAdsConfig.BANNER_PLACEMENT_ID
) {
    NativeAdCard(
        modifier = modifier,
        adIndex = adIndex,
        placementId = placementId
    )
}

/**
 * Traverses ContextWrapper hierarchy to resolve the host Activity.
 */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
