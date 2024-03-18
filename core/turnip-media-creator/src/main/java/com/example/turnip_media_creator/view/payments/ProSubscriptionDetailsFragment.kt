package com.example.turnip_media_creator.view.payments

import android.os.Bundle
import android.text.format.DateUtils.formatDateTime
import android.util.Log
import android.view.View
import androidx.lifecycle.lifecycleScope
import by.kirich1409.viewbindingdelegate.viewBinding
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.ProductType
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetailsResult
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.databinding.FragmentProSubscriptionsBinding
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.utils.RandomUtils.launchURLinChrome
import kotlinx.coroutines.launch
import ly.img.android.pesdk.utils.runOnMainThread

class ProSubscriptionDetailsFragment : BaseNavFragment(R.layout.fragment_pro_subscriptions) {

    val mBinding : FragmentProSubscriptionsBinding by viewBinding(FragmentProSubscriptionsBinding::bind)

    private var billingClient = lazy {
        BillingClient.newBuilder(requireActivity().baseContext)
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases()
            .build()
    }


    private val purchasesUpdatedListener =
        PurchasesUpdatedListener { billingResult, purchases ->
            if (isAdded && isRemoving.not()) {

                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {

                } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED
                    || billingResult.responseCode == BillingClient.BillingResponseCode.BILLING_UNAVAILABLE
                    || billingResult.responseCode == BillingClient.BillingResponseCode.NETWORK_ERROR){
                    //PaymentStatusDialogFragment(data,true).show(requireActivity().supportFragmentManager,"PaymentStatusDialogFragment")
                }
            }
            Log.d("Mukesh", "response code: ${billingResult.responseCode} ")
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mBinding.backButton.setOnClickListener {
            onBackPressed()
        }
        initBilling()

    }

    private fun initBilling() {
        billingClient.value.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode ==  BillingClient.BillingResponseCode.OK) {
                    lifecycleScope.launch {
                        fetchInAppProducts()
                        fetchSubscriptions()
                    }
                }
            }
            override fun onBillingServiceDisconnected() {
                // Try to restart the connection on the next request to
                // Google Play by calling the startConnection() method.
            }
        })
    }

    suspend fun fetchSubscriptions() {
        val result = billingClient.value.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(ProductType.SUBS).build())
        result.purchasesList.firstOrNull()?.let {record ->
            Log.d("mukesh", "record: $record")

            val product = billingClient.value.queryProductDetails(QueryProductDetailsParams.newBuilder().setProductList(
                listOf(QueryProductDetailsParams.Product.newBuilder().setProductId(record.products.first()).setProductType(ProductType.SUBS).build())
            ).build())
            runOnMainThread {
                showSubscription(product,record,true)
            }
        }
    }

    suspend fun fetchInAppProducts() {
        val result = billingClient.value.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(ProductType.INAPP).build())
        result.purchasesList.firstOrNull()?.let {record ->
            Log.d("mukesh", "record: $record")

            val product = billingClient.value.queryProductDetails(QueryProductDetailsParams.newBuilder().setProductList(
                listOf(QueryProductDetailsParams.Product.newBuilder().setProductId(record.products.first()).setProductType(ProductType.INAPP).build())
            ).build())
            runOnMainThread {
                showSubscription(product, record, false)
            }
        }

    }

    private fun showSubscription(
        result: ProductDetailsResult,
        record: Purchase,
        isSubscription: Boolean
    ) {
        result.productDetailsList?.first()?.let {
            mBinding.manage.visibility = if (isSubscription) View.VISIBLE else View.GONE
            mBinding.manage.setOnClickListener {view ->
                launchURLinChrome("https://play.google.com/store/account/subscriptions?sku=${it.productId}&package=gg.turnip.android",requireContext())
            }
            mBinding.currentPlanValue.text = it.name
            mBinding.nextBillingDate.text = formatDateTime(requireContext(),record.purchaseTime,0)
        }

    }
}