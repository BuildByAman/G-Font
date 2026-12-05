package app.gfont.andriod.core.billing

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import app.gfont.andriod.BuildConfig
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.PurchasesError
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object RevenueCatManager {
    private const val TAG = "RevenueCatManager"
    private const val PREFS_NAME = "gfont_prefs"
    private const val KEY_IS_AD_FREE = "is_ad_free"

    private val _isAdFree = MutableStateFlow(false)
    val isAdFree: StateFlow<Boolean> = _isAdFree.asStateFlow()

    private val _isConfigured = MutableStateFlow(false)
    val isConfigured: StateFlow<Boolean> = _isConfigured.asStateFlow()

    private var activeEntitlementId: String = "pro"
    private var prefs: SharedPreferences? = null

    fun initialize(context: Context, apiKey: String, entitlementId: String = "pro") {
        activeEntitlementId = entitlementId.ifBlank { "pro" }
        val appContext = context.applicationContext
        prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Restore cached ad-free state immediately so ads don't flash before network sync
        val cachedAdFree = prefs?.getBoolean(KEY_IS_AD_FREE, false) ?: false
        _isAdFree.value = cachedAdFree

        if (apiKey.isBlank()) {
            Log.w(TAG, "RevenueCat API key is empty. Billing features will remain idle until an API key is provided.")
            return
        }

        try {
            Purchases.logLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.INFO
            Purchases.configure(
                PurchasesConfiguration.Builder(appContext, apiKey)
                    .build()
            )

            _isConfigured.value = true

            Purchases.sharedInstance.updatedCustomerInfoListener = UpdatedCustomerInfoListener { customerInfo ->
                handleCustomerInfo(customerInfo)
            }

            refreshCustomerInfo()
            Log.d(TAG, "RevenueCat initialized (entitlement=$activeEntitlementId, cachedAdFree=$cachedAdFree)")
        } catch (t: Throwable) {
            Log.e(TAG, "Exception initializing RevenueCat", t)
        }
    }

    fun refreshCustomerInfo() {
        if (!_isConfigured.value) return
        try {
            Purchases.sharedInstance.getCustomerInfo(object : ReceiveCustomerInfoCallback {
                override fun onReceived(customerInfo: CustomerInfo) {
                    handleCustomerInfo(customerInfo)
                }

                override fun onError(error: PurchasesError) {
                    Log.w(TAG, "Failed to get CustomerInfo: ${error.message}")
                }
            })
        } catch (t: Throwable) {
            Log.w(TAG, "Exception refreshing CustomerInfo", t)
        }
    }

    fun restorePurchases(onResult: (success: Boolean, message: String) -> Unit) {
        if (!_isConfigured.value) {
            onResult(false, "Store billing is not ready yet. Please try again.")
            return
        }
        try {
            Purchases.sharedInstance.restorePurchases(object : ReceiveCustomerInfoCallback {
                override fun onReceived(customerInfo: CustomerInfo) {
                    handleCustomerInfo(customerInfo)
                    if (_isAdFree.value) {
                        onResult(true, "Subscription restored! All ads removed.")
                    } else {
                        onResult(false, "No active subscription or purchase found.")
                    }
                }

                override fun onError(error: PurchasesError) {
                    Log.w(TAG, "Restore purchases failed: ${error.message}")
                    onResult(false, "Restore failed: ${error.message}")
                }
            })
        } catch (t: Throwable) {
            Log.e(TAG, "Exception restoring purchases", t)
            onResult(false, "Unable to restore purchases right now.")
        }
    }

    fun handleCustomerInfo(customerInfo: CustomerInfo) {
        val hasNamedEntitlement = customerInfo.entitlements[activeEntitlementId]?.isActive == true ||
            customerInfo.entitlements["remove_ads"]?.isActive == true ||
            customerInfo.entitlements["pro"]?.isActive == true ||
            customerInfo.entitlements["premium"]?.isActive == true

        // Fallback: accept ANY active entitlement, ANY active subscription, or ANY non-subscription (lifetime) purchase
        val hasAnyActiveEntitlement = customerInfo.entitlements.active.isNotEmpty()
        val hasActiveSubscription = customerInfo.activeSubscriptions.isNotEmpty()
        val hasLifetimePurchase = customerInfo.nonSubscriptionTransactions.isNotEmpty()

        val adFree = hasNamedEntitlement || hasAnyActiveEntitlement || hasActiveSubscription || hasLifetimePurchase

        Log.d(
            TAG,
            "RevenueCat customer info updated: isAdFree=$adFree " +
                "(activeEntitlements=${customerInfo.entitlements.active.keys}, " +
                "activeSubs=${customerInfo.activeSubscriptions}, " +
                "nonSubTx=${customerInfo.nonSubscriptionTransactions.size})"
        )
        _isAdFree.value = adFree
        prefs?.edit()?.putBoolean(KEY_IS_AD_FREE, adFree)?.apply()
    }

    /**
     * Returns true if ads should be displayed (i.e. user does not have Ad-Free entitlement).
     */
    fun canShowAds(): Boolean {
        return !_isAdFree.value
    }
}
