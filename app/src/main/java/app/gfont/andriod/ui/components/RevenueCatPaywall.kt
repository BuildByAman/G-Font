package app.gfont.andriod.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.gfont.andriod.core.billing.RevenueCatManager
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.models.StoreTransaction
import com.revenuecat.purchases.ui.revenuecatui.ExperimentalPreviewRevenueCatUIPurchasesAPI
import com.revenuecat.purchases.ui.revenuecatui.PaywallDialog
import com.revenuecat.purchases.ui.revenuecatui.PaywallDialogOptions
import com.revenuecat.purchases.ui.revenuecatui.PaywallListener

@OptIn(ExperimentalPreviewRevenueCatUIPurchasesAPI::class)
@Composable
fun RevenueCatPaywall(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onPurchaseSuccess: () -> Unit = {}
) {
    val isConfigured by RevenueCatManager.isConfigured.collectAsState()
    val isAdFree by RevenueCatManager.isAdFree.collectAsState()

    if (isOpen && isConfigured && !isAdFree) {
        PaywallDialog(
            PaywallDialogOptions.Builder()
                .setDismissRequest {
                    RevenueCatManager.refreshCustomerInfo()
                    onDismiss()
                }
                .setListener(object : PaywallListener {
                    override fun onPurchaseCompleted(
                        customerInfo: CustomerInfo,
                        storeTransaction: StoreTransaction
                    ) {
                        RevenueCatManager.handleCustomerInfo(customerInfo)
                        onPurchaseSuccess()
                        onDismiss()
                    }

                    override fun onRestoreCompleted(customerInfo: CustomerInfo) {
                        RevenueCatManager.handleCustomerInfo(customerInfo)
                        if (RevenueCatManager.isAdFree.value) {
                            onPurchaseSuccess()
                        }
                        onDismiss()
                    }
                })
                .build()
        )
    }
}
