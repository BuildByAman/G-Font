package app.gfont.andriod

import android.app.Application
import app.gfont.andriod.core.ads.UnityAdsManager
import app.gfont.andriod.core.billing.RevenueCatManager
import app.gfont.andriod.core.crash.CrashHandler

class GFontApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this)

        // Initialize Unity Ads SDK globally using BuildConfig values
        UnityAdsManager.initialize(
            context = this,
            gameId = BuildConfig.UNITY_GAME_ID,
            testMode = BuildConfig.UNITY_ADS_TEST_MODE
        )

        // Initialize RevenueCat In-App Purchases SDK
        RevenueCatManager.initialize(
            context = this,
            apiKey = BuildConfig.REVENUECAT_GOOGLE_API_KEY,
            entitlementId = BuildConfig.REVENUECAT_ENTITLEMENT_ID
        )
    }
}
